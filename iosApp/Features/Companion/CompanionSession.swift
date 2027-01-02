// SPDX-FileCopyrightText: Marcin Drzewiecki
//
// SPDX-License-Identifier: GPL-3.0-or-later

import Foundation
import Observation
import sharedKit

/// The live companion: guides the user through one journey, also in the background.
///
/// `CompanionReducer` of the shared module makes all decisions. This class feeds it with events,
/// carries out its effects and keeps its state for the next launch.
@MainActor @Observable
final class CompanionSession {
    /// What the companion knows, nil when it is not running.
    private(set) var state: CompanionState?
    /// Where the user is, for the map.
    private(set) var position: GeoPoint?
    /// The whole trip of the vehicle that matters now, with the way before the user's stop.
    private(set) var trip: Leg?
    /// Why the times could not be refreshed lately, nil when they are up to date.
    private(set) var refreshError: ErrorKind?
    /// Whether the last journey ended by reaching its destination.
    private(set) var hasArrived = false
    /// Grows when the user asks for the companion's screen from outside the app.
    private(set) var screenRequests = 0
    @ObservationIgnored private unowned let container: AppContainer
    @ObservationIgnored private let services: CompanionServices
    @ObservationIgnored private var ticker: Task<Void, Never>?
    @ObservationIgnored private var requests: [Task<Void, Never>] = []
    @ObservationIgnored private var ending: Task<Void, Never>?

    private static let tickInterval = Duration.seconds(15)
    /// A journey left running ends by itself this long after its planned end.
    private static let maximumDelay: TimeInterval = 2 * 3600

    init(container: AppContainer, services: CompanionServices? = nil) {
        self.container = container
        self.services = services ?? .live(container: container)
        self.services.location.onPosition = { [weak self] in self?.moved(to: $0) }
        self.services.reminders.onOpen = { [weak self] in self?.requestScreen() }
        CompanionControl.stop = { [weak self] in
            self?.trace("intent")
            self?.stop()
            await self?.ending?.value
            self?.trace("intent-done")
        }
    }

    /// The journey in progress, nil when the companion is not running.
    var journey: Journey? { state?.journey }

    /// Whether the last position was sent for crowdsourcing, or would have been.
    var isSharingPosition: Bool {
        state?.isSharingPosition == true && container.settings.isSharingPosition
    }

    /// Asks for what the companion needs. Returns false if it cannot know the user's position.
    func requestPermissions() async -> Bool {
        guard await container.location.askForPermission() else { return false }
        await services.reminders.requestPermission()
        return true
    }

    /// Starts guiding, in place of any other journey.
    func start(_ journey: Journey) {
        stop()
        hasArrived = false
        state = CompanionState.companion.create(journey: journey, settings: settings)
        startTicking()
        send(CompanionEvent.Started.shared)
    }

    /// Ends the journey and everything that runs for it, also when only its saved state is left.
    func stop() {
        if state == nil { finish() } else { send(CompanionEvent.StopRequested.shared) }
    }

    /// Called at launch and whenever the app becomes active, to continue an interrupted journey.
    func resume() {
        if state == nil {
            guard let saved = services.storage.load() else { return }
            guard let old = CompanionState.companion.fromJson(text: saved), !old.isFinished, !isOverdue(old) else {
                return finish()
            }
            state = old
            hasArrived = false
            startTicking()
        }
        send(CompanionEvent.Resumed.shared)
    }

    func previous() { send(CompanionEvent.PreviousRequested.shared) }

    func next() { send(CompanionEvent.NextRequested.shared) }

    func skipLeg() {
        let before = state?.legIndex ?? -1
        send(CompanionEvent.SkipLegRequested.shared)
        trace("skip-\(before)-\(state?.legIndex ?? -1)")
    }

    /// See `CompanionTrace`.
    func trace(_ event: String) {
        CompanionTrace.note(event, server: container.options.mockServer)
    }

    /// Time has passed. Runs by itself about every 15 seconds.
    func tick() {
        guard let state else { return }
        send(isOverdue(state) ? CompanionEvent.StopRequested.shared : CompanionEvent.Tick.shared)
    }

    func requestScreen() {
        screenRequests += 1
    }

    private func moved(to position: GeoPoint) {
        guard state != nil else { return }
        self.position = position
        send(CompanionEvent.LocationChanged(position: position))
    }

    private var settings: CompanionSettings {
        CompanionSettings(
            stepAnnouncements: container.settings.stepAnnouncements,
            stopAnnouncements: container.settings.stopAnnouncements,
            sharesPosition: container.settings.isSharingPosition
        )
    }

    private func isOverdue(_ state: CompanionState) -> Bool {
        services.now().timeIntervalSince1970 > state.journey.end.epochSeconds + Self.maximumDelay
    }

    private func send(_ event: CompanionEvent) {
        if let state, state.settings != settings { reduce(CompanionEvent.SettingsChanged(settings: settings)) }
        reduce(event)
        showActivity()
    }

    private func reduce(_ event: CompanionEvent) {
        guard let old = state else { return }
        let update = CompanionReducer.shared.reduce(
            state: old, event: event, nowMilliseconds: services.now().milliseconds
        )
        let new = update.state
        state = new
        if ![new.currentLeg?.tripId, new.nextLeg?.tripId].contains(trip?.tripId) { trip = nil }
        let isOnlyMovement = event is CompanionEvent.LocationChanged && update.effects.isEmpty
            && new.legIndex == old.legIndex && new.stepIndex == old.stepIndex
        if !isOnlyMovement, !new.isFinished { services.storage.save(new.toJson()) }
        update.effects.forEach(perform)
        if new.isFinished { hasArrived = !(event is CompanionEvent.StopRequested) }
    }

    private func perform(_ effect: CompanionEffect) {
        switch effect {
        case is CompanionEffect.StartLocationUpdates:
            services.location.start()
        case is CompanionEffect.StopLocationUpdates:
            services.location.stop()
        case let refresh as CompanionEffect.RefreshTrip:
            requests.append(Task { await self.refresh(legIndex: refresh.legIndex, tripId: refresh.tripId) })
        case let upload as CompanionEffect.UploadPosition:
            guard container.settings.isSharingPosition else { return }
            requests.append(Task { _ = try? await services.upload(upload.tripId, upload.position) })
        case let announcement as CompanionEffect.Announce:
            let language = (state?.currentLeg?.start.timeZoneId).flatMap(SpeechVoices.language)
            let texts = container.texts
            services.speech.say(announcement.texts.flatMap(texts.segments), stopLanguage: language)
        case is CompanionEffect.RescheduleReminders:
            scheduleReminders()
        case is CompanionEffect.Finish:
            finish()
        default:
            break
        }
    }

    private func refresh(legIndex: Int32, tripId: String) async {
        guard let result = await Loadable.from({ try await services.trip(tripId) }), !Task.isCancelled else { return }
        switch result {
        case let .loaded(trip):
            refreshError = nil
            self.trip = trip
            send(CompanionEvent.TripRefreshed(legIndex: legIndex, trip: trip))
        case let .failed(kind):
            refreshError = kind
        case .loading:
            break
        }
    }

    private var plainTexts: TextResolver {
        var texts = container.texts
        texts.usesPlainDigits = true
        return texts
    }

    private func scheduleReminders() {
        guard let state else { return }
        let texts = plainTexts
        let reminders = CompanionPresenter.shared.reminders(
            state: state, nowMilliseconds: services.now().milliseconds
        )
        services.reminders.schedule(reminders.map {
            CompanionNotice(
                id: $0.id, time: Date(timeIntervalSince1970: $0.time.epochSeconds),
                title: texts.text($0.title), text: texts.text($0.text)
            )
        })
    }

    private func showActivity() {
        guard let state, let content = CompanionAttributes.ContentState(
            state: state, now: services.now(), texts: plainTexts,
            usesSystemFont: container.settings.usesSystemFont
        ) else { return }
        services.activity.show(content)
    }

    private func startTicking() {
        ticker = Task { [weak self] in
            while !Task.isCancelled {
                try? await Task.sleep(for: Self.tickInterval)
                guard !Task.isCancelled else { return }
                self?.tick()
            }
        }
    }

    /// Ends everything, whatever state it is in, so that nothing can go on without a journey.
    private func finish() {
        ticker?.cancel()
        requests.forEach { $0.cancel() }
        requests = []
        services.location.stop()
        services.speech.stop()
        services.reminders.removeAll()
        services.storage.remove()
        state = nil
        position = nil
        trip = nil
        refreshError = nil
        ending = services.activity.end()
    }
}
