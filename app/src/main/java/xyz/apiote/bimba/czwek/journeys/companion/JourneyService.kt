// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import android.annotation.SuppressLint
import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CountDownTimer
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeech.QUEUE_ADD
import android.speech.tts.TextToSpeech.QUEUE_FLUSH
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.SpannedString
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.VISIBILITY_PUBLIC
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.location.LocationListenerCompat
import androidx.core.text.toSpannable
import androidx.preference.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.apiote.bimba.czwek.R
import xyz.apiote.bimba.czwek.applyArgsToSpan
import xyz.apiote.bimba.czwek.applyOrdinal
import xyz.apiote.bimba.czwek.data.exceptions.BimbaException
import xyz.apiote.bimba.czwek.data.sources.Transitous
import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.formatDateTime
import xyz.apiote.bimba.czwek.formatTimeHM
import xyz.apiote.bimba.czwek.journeys.companion.CompanionActivity.Companion.JOURNEY
import xyz.apiote.bimba.czwek.repo.Journey
import xyz.apiote.bimba.czwek.repo.Leg
import xyz.apiote.bimba.czwek.repo.Position
import xyz.apiote.bimba.czwek.repo.Stop
import xyz.apiote.bimba.czwek.units.Metre
import xyz.apiote.bimba.czwek.units.Second
import xyz.apiote.bimba.czwek.units.UnitSystem
import java.io.File
import java.math.BigDecimal
import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class JourneyService : Service(), LocationListenerCompat, TextToSpeech.OnInitListener {
	companion object {
		const val NOTIFICATION_ID = 53
		const val ACTIVITY_REQUEST_CODE = 64
		const val CHANNEL_ID = "xyz.apiote.bimba.czwek.journeys.companion.progress_notification"

		const val SERVICE_REQUEST_CODE = 91
		const val ACTION_STOP = "STOP"

		const val ANNOUNCE_STEPS_KEY = "announce_steps"
		const val ANNOUNCE_STEPS_EVERY = "every"
		const val ANNOUNCE_STEPS_MAJOR = "major"
		const val ANNOUNCE_STEPS_NONE = "none"
		const val DEFAULT_ANNOUNCE_STEPS = ANNOUNCE_STEPS_EVERY
		const val ANNOUNCE_STOPS_KEY = "announce_stops"
		const val ANNOUNCE_STOPS_EVERY = "every"
		const val ANNOUNCE_STOPS_LAST_TWO = "last_two"
		const val ANNOUNCE_STOPS_LAST_ONE = "last_one"
		const val ANNOUNCE_STOPS_NONE = "none"
		const val DEFAULT_ANNOUNCE_STOPS = ANNOUNCE_STOPS_LAST_TWO

		const val POSITION_CROWDSOURCING_KEY = "crowdsource_position"

		val updates = Channel<CompanionMessage>(onBufferOverflow = BufferOverflow.DROP_OLDEST)
		val snapPositions = Channel<SnapPositionMessage>(onBufferOverflow = BufferOverflow.DROP_OLDEST)
		val crowdsourcingEnabledMessages =
			Channel<Boolean>(onBufferOverflow = BufferOverflow.DROP_OLDEST)
		val requests = Channel<Int>()

		fun getIntent(context: Context, journey: Journey): Intent {
			return Intent(context, JourneyService::class.java).apply {
				putExtra(JOURNEY, journey)
			}
		}

		fun getStopIntent(context: Context): Intent {
			return Intent(context, JourneyService::class.java).apply {
				action = ACTION_STOP
			}
		}
	}

	private lateinit var tts: TextToSpeech
	private var ttsInit = false
	private var announcements: List<Spannable> = emptyList()
	private var importance: Int = 0

	private var currentStepIndex: Int? = null
	private var currentLegIndex = 0
	private lateinit var journey: Journey

	private var startAnnounced = false

	private lateinit var notificationManager: NotificationManager

	private val transitous = Transitous()

	private var logFile: File? = null

	private val countdown =
		object : CountDownTimer(Second(30).milliseconds(), Second(15).milliseconds()) {
			override fun onTick(millisUntilFinished: Long) {
				logFile?.appendText(
					"${
						ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
					}; Journey Service; countdown tick\n"
				)
				journey.legs.getOrNull(currentLegIndex)?.let { leg ->
					if (leg.isTransit()) {
						selectCurrentStop()
					} else {
						MainScope().launch {
							sendStep()
						}
					}
				}

				if (currentLegIndex > journey.legs.lastIndex) {
					stopSelf()
					MainScope().launch {
						updates.send(ExitMessage())
					}
					return
				}

				requestSingleLocation()
				updateNotification()
			}

			override fun onFinish() {
				logFile?.appendText(
					"${
						ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
					}; Journey Service; countdown finish\n"
				)
				updateLeg {
					journey.legs.getOrNull(currentLegIndex)?.let { leg ->
						if (leg.isTransit()) {
							selectCurrentStop()
						} else {
							MainScope().launch {
								sendStep()
							}
						}
					}
				}

				requestSingleLocation()
				updateNotification()
				restartCountdown()
			}
		}

	override fun onBind(intent: Intent?) = null

	override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
		super.onStartCommand(intent, flags, startId)

		if (intent == null) {
			return START_REDELIVER_INTENT
		}

		logFile = File(application.filesDir, ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd_HH:mm:ss.SSSS_Z")))
		application.filesDir.mkdirs()
		logFile?.createNewFile()

		if (intent.action == ACTION_STOP) {
			logFile?.appendText(
				"${
					ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
				}; Journey Service; STOP\n"
			)
			stopSelf()
			MainScope().launch {
				updates.send(ExitMessage())
			}
			return START_NOT_STICKY
		}

		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Journey Service; START\n"
		)
		journey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			intent.extras!!.getParcelable(JOURNEY, Journey::class.java)!!
		} else {
			@Suppress("DEPRECATION")
			intent.extras!!.getParcelable(JOURNEY)!!
		}

		currentLegIndex = journey.selectCurrentLeg()
		currentStepIndex = 0
		if (journey.legs[currentLegIndex].isTransit()) {
			journey.legs[currentLegIndex].selectCurrentStop()
		}
		listenForLocation()
		MainScope().launch {
			sendNextLeg()
		}
		updateLeg {
			if (journey.legs[currentLegIndex].isTransit()) {
				selectCurrentStop()
			} else {
				MainScope().launch {
					sendStep()
				}
			}
		}

		try {
			ServiceCompat.startForeground(
				this, NOTIFICATION_ID, createNotification(),
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
					ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
				} else {
					0
				},
			)
		} catch (e: Exception) {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && e is ForegroundServiceStartNotAllowedException) {
				Toast.makeText(application, R.string.foreground_service_not_allowed, Toast.LENGTH_LONG)
					.show()
			} else {
				throw e
			}
		}

		val now = ZonedDateTime.now()
		if (journey.legs[currentLegIndex].isTransit() && now.isBefore(journey.legs[currentLegIndex].start.departureTime!!)) {
			announceWait()
		} else {
			announceStart()
		}

		updateNotification()

		return START_REDELIVER_INTENT
	}

	override fun onCreate() {
		super.onCreate()

		countdown.start()

		tts = TextToSpeech(application, this)
		notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

		MainScope().launch {
			while (true) {
				try {
					when (requests.receive()) {
						-1 -> {
							currentStepIndex = max(0, (currentStepIndex ?: 0) - 1)
							if (journey.legs[currentLegIndex].isTransit()) {
								sendStop()
							} else {
								sendStep()
							}
						}

						+1 -> {
							moveToNextStepOrStop()
						}

						+2 -> {
							moveToNextLeg()
						}
					}
					updateNotification()

				} catch (_: ClosedReceiveChannelException) {
					break
				}
			}
		}
	}

	override fun onDestroy() {
		super.onDestroy()

		countdown.cancel()
		removeNotification()
	}

	private fun requestSingleLocation() {
		@SuppressLint("MissingPermission")
		(getSystemService(LOCATION_SERVICE) as LocationManager).let { locationManager ->
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
				logFile?.appendText(
					"${
						ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
					}; Journey Service; requesting current position (>=R)\n"
				)
				locationManager.getCurrentLocation(
					LocationManager.GPS_PROVIDER, null,
					ContextCompat.getMainExecutor(application)
				) {
					onLocationChanged(it)
				}
			} else {
				logFile?.appendText(
					"${
						ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
					}; Journey Service; requesting current position (<R)\n"
				)
				@Suppress("DEPRECATION")
				locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, this, null)
			}
		}
	}

	private fun createNotification(): Notification {
		// TODO back stack https://developer.android.com/develop/ui/views/notifications/navigation

		if (journey.legs.getOrNull(currentLegIndex) == null) {
			throw IllegalStateException("$currentLegIndex > ${journey.legs.size}")
		}

		val now = ZonedDateTime.now()
		val newLeg = journey.legs[currentLegIndex].let { leg ->
			if (leg.isTransit() && now.isBefore(leg.start.departureTime!!)) {
				leg.copy(
					steps = listOf(
						Step(
							Step.Direction.WAIT, Metre(0.0),
							BigDecimal(0), BigDecimal(0),
							"", emptyList()
						)
					)
				)
			} else {
				leg
			}
		}
		val legs = journey.legs.toMutableList().apply {
			set(currentLegIndex, newLeg)
		}
		val activityPendingIntent = PendingIntent.getActivity(
			application,
			ACTIVITY_REQUEST_CODE,
			CompanionActivity.getIntent(
				application,
				journey.copy(legs = legs),
				currentLegIndex,
				currentStepIndex ?: 0
			)
				.apply {
					flags = flags or FLAG_ACTIVITY_NEW_TASK
					putExtra(CompanionActivity.SOURCE, CompanionActivity.SOURCE_NOTIFICATION)
				},
			FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE
		)

		createNotificationChannel()


		val action = NotificationCompat.Action.Builder(
			IconCompat.createWithResource(application, R.drawable.cancel),
			getString(R.string.stop_journey),
			PendingIntent.getService(
				application,
				SERVICE_REQUEST_CODE,
				getStopIntent(application),
				FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE
			)
		).build()


		val style = NotificationCompat.ProgressStyle()
			.setStyledByProgress(false)
			.setProgress(Duration.between(journey.startTime, ZonedDateTime.now()).seconds.toInt())
			.setProgressTrackerIcon(
				IconCompat.createWithBitmap(
					journey.legs[currentLegIndex].start.vehicle.Line.bitmapIcon(application)
				)
			)
		journey.legs.forEach {
			style.addProgressSegment(
				NotificationCompat.ProgressStyle.Segment((it.duration.milliseconds() / 1000).toInt())
					.setColor(it.start.vehicle.Line.colour.toInt())
			)
		}

		val (notificationContentTitle, notificationContentText) = selectNotificationContent()
		return NotificationCompat.Builder(application, CHANNEL_ID)
			.setSmallIcon(R.drawable.no_companion)
			.setColor(ContextCompat.getColor(application, R.color.bimba_grey))
			.setColorized(true)
			.setOnlyAlertOnce(true)
			.setContentIntent(activityPendingIntent)
			.setVisibility(VISIBILITY_PUBLIC)
			.setContentTitle(notificationContentTitle)
			.setContentText(notificationContentText)
			.addAction(action)
			.setStyle(style)
			.build()
	}

	private fun selectNotificationContent(): Pair<String, String> {
		val leg = journey.legs[currentLegIndex]
		val nextLeg = journey.legs.getOrNull(currentLegIndex + 1)
		val now = ZonedDateTime.now()
		return if (leg.isTransit()) {
			val stop = leg.getStopAt(currentStepIndex!!)!!
			val stopsLeft = leg.intermediateStops.size - currentStepIndex!! + 1
			when (currentStepIndex) {
				0 if now.isBefore(stop.event.arrivalTime ?: stop.event.departureTime!!) -> {
					val timeToArrival = UnitSystem.getSelected(application).toString(
						application, Second(
							Duration.between(
								now,
								stop.event.arrivalTime ?: stop.event.departureTime!!
							).seconds.toDouble()
						), relative = false, safeFont = true
					)
					Pair(
						getString(
							R.string.board_towards,
							leg.start.vehicle.Line.name,
							leg.start.vehicle.Headsign
						),
						getString(R.string.arriving_in, timeToArrival)
					)
				}

				leg.intermediateStops.lastIndex + 2 -> {
					Pair(
						getString(R.string.alight_at_this_stop),
						getString(R.string.approaching_final_stop, stop.place.getName())
					)
				}

				leg.intermediateStops.lastIndex + 1 -> {
					Pair(
						getString(R.string.alight_at_next_stop),
						getString(R.string.approaching_penultimate_stop, stop.place.getName())
					)
				}

				else -> {
					Pair(
						getString(R.string.alight_at_stop, leg.destination.getName()),
						getString(R.string.approaching_stop_then_stops, stop.place.getName(), stopsLeft)
					)
				}
			}
		} else {
			Pair(
				if (nextLeg != null) {
					if (nextLeg.start.platform != null) {
						getString(
							R.string.board_towards_at_stop_at,
							nextLeg.start.vehicle.Line.name,
							nextLeg.start.vehicle.Headsign,
							nextLeg.origin.getName(),
							nextLeg.start.platform,
							nextLeg.start.departureTime!!.formatTimeHM()
						)
					} else {
						getString(
							R.string.board_towards_at_stop_at_no_platform,
							nextLeg.start.vehicle.Line.name,
							nextLeg.start.vehicle.Headsign,
							nextLeg.origin.getName(),
							nextLeg.start.departureTime!!.formatTimeHM()
						)
					}
				} else {
					getString(R.string.arrive_at_your_destination_at, leg.end.arrivalTime!!.formatTimeHM())
				},
				leg.steps[currentStepIndex!!].getStepText(
					application,
					leg.steps.getOrNull(currentStepIndex!! + 1),
					true
				)[0].toString()
			)
		}
	}

	private fun createNotificationChannel() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			val name = getString(R.string.journey_companion_channel)
			val importance = NotificationManager.IMPORTANCE_DEFAULT
			val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
				lockscreenVisibility = VISIBILITY_PUBLIC
				description = getString(R.string.journey_companion_channel_description)
				setSound(null, null)
				enableVibration(false)
			}
			notificationManager.createNotificationChannel(channel)
		}
	}

	private fun updateNotification() {
		try {
			notificationManager.notify(NOTIFICATION_ID, createNotification())
		} catch (e: IllegalStateException) {
			Log.e("JourneyService", "$e")
		}
	}

	private fun removeNotification() {
		notificationManager.cancel(NOTIFICATION_ID)
	}

	private fun updateLeg(then: () -> Unit) {
		val (leg, legIndex) = if (journey.legs[currentLegIndex].isTransit()) {
			Pair(journey.legs[currentLegIndex], currentLegIndex)
		} else {
			Pair(journey.legs.getOrNull(currentLegIndex + 1), currentLegIndex + 1)
		}

		if (leg == null) {
			return
		}

		MainScope().launch(Dispatchers.IO) {
			val flowResult =
				transitous.getTrip(application, leg.start.id).firstOrNull()
					?: return@launch

			if (flowResult is BimbaException) {
				Log.e("JourneyService", "updateLeg: ${flowResult.message}")
				return@launch
			}

			val origin = leg.origin as Stop
			val destination = leg.destination as Stop
			journey =
				journey.updateLeg((flowResult as Leg).between(origin.id(), destination.id()), legIndex)

			then()
		}
	}

	private fun restartCountdown() {
		countdown.start()
	}

	@OptIn(ExperimentalUuidApi::class)
	override fun onLocationChanged(location: Location) {
		val u = Uuid.random().toString()
		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Journey Service; $u :: location changed\n"
		)
		val here = Position(location)
		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Journey Service; $u :: here=$here\n"
		)
		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Journey Service; $u :: currentLeg $currentLegIndex / ${journey.legs.size}\n"
		)
		val currentLeg = journey.legs.getOrNull(currentLegIndex) ?: return
		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Journey Service; $u :: currentLeg is transit: ${currentLeg.isTransit()}\n"
		)
		if (currentLeg.isTransit()) {
			uploadPosition(here, currentLeg, u)
		} else {
			val (shapePosition, isLast) = currentLeg.steps[currentStepIndex!!].snapPosition(here)
			if (shapePosition == null) {
				MainScope().launch {
					snapPositions.send(SnapPositionMessage(null))
				}
				return
			}
			if (isLast) {
				if (currentStepIndex == currentLeg.steps.lastIndex) {
					moveToNextLeg()
				} else {
					MainScope().launch {
						moveToNextStepOrStop()
					}
				}
			} else {
				MainScope().launch {
					snapPositions.send(SnapPositionMessage(shapePosition))
				}
			}

			updateNotification()
		}
	}

	private fun uploadPosition(here: Position, currentLeg: Leg, u: String) {
		val now = ZonedDateTime.now()
		val (snapPosition, _) = currentLeg.snapPosition(here)
		val distance = snapPosition?.distanceTo(here)
		val enabled = PreferenceManager.getDefaultSharedPreferences(this).getBoolean(
			POSITION_CROWDSOURCING_KEY, false
		)
		val sensibleShape = currentLeg.shape.size <= currentLeg.intermediateStops.size + 2
		val timeInTrip = now.isAfter(currentLeg.start.departureTime)
		val distanceFromStart = here.distanceTo(currentLeg.origin.getPosition()) > Metre(100.0).m
		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Journey Service; $u :: location: ${here.positionLatitude}x${here.positionLongitude}; snap: ${snapPosition?.positionLatitude}x${snapPosition?.positionLongitude}; distance: $distance\n"
		)
		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Journey Service; $u :: enabled: $enabled; nonsensibleShape: $sensibleShape; timeInTrip: $timeInTrip, distanceFromStart: $distanceFromStart\n"
		)
		if (
			PreferenceManager.getDefaultSharedPreferences(this).getBoolean(
				POSITION_CROWDSOURCING_KEY, false
			) &&
			(currentLeg.shape.size <= currentLeg.intermediateStops.size + 2 || snapPosition != null) &&
			now.isAfter(currentLeg.start.departureTime) &&
			here.distanceTo(currentLeg.origin.getPosition()) > Metre(100.0).m
		) {
			logFile?.appendText(
				"${
					ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
				}; Journey Service; $u :: would send to crowdsourcing\n"
			)

			MainScope().launch {
				crowdsourcingEnabledMessages.send(true)
				withContext(Dispatchers.IO) {
					transitous.sendPositionUpdate(application, here, currentLeg.start.id, logFile)
				}
			}
		} else {
			logFile?.appendText(
				"${
					ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
				}; Journey Service; $u :: would NOT send to crowdsourcing\n"
			)

			MainScope().launch {
				crowdsourcingEnabledMessages.send(false)
			}
		}
	}

	fun selectCurrentStop() {
		val now = ZonedDateTime.now()
		val currentLeg = journey.legs[currentLegIndex]
		val newCurrentStopIndex = currentLeg.selectCurrentStop()
		logFile?.appendText(
			"${
				ZonedDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS Z"))
			}; Journey Service; selected stop: $newCurrentStopIndex\n"
		)
		if (currentStepIndex == newCurrentStopIndex) {
			val withWait = (currentStepIndex == 0 && now.isBefore(currentLeg.start.departureTime!!))
			MainScope().launch {
				sendStop(withWait)
			}
			if (currentStepIndex == 0 && currentLeg.start.departureTime!!.isBefore(now) && !startAnnounced) {
				announceStart()
			}
			return
		}

		currentStepIndex = newCurrentStopIndex
		when (currentStepIndex) {
			null -> {
				moveToNextLeg()
			}

			else -> {
				announceStop()
				MainScope().launch {
					sendStop()
				}
			}
		}
	}

	private suspend fun moveToNextStepOrStop() {
		val lastStep = if (journey.legs[currentLegIndex].isTransit()) {
			journey.legs[currentLegIndex].intermediateStops.lastIndex + 2
		} else {
			journey.legs[currentLegIndex].steps.lastIndex
		}
		currentStepIndex = (currentStepIndex ?: 0) + 1
		if (currentStepIndex!! > lastStep) {
			moveToNextLeg()
		} else {
			if (journey.legs[currentLegIndex].isTransit()) {
				announceStop()
				sendStop()
			} else {
				announceStep()
				sendStep()
			}
		}
	}

	private fun moveToNextLeg() {
		startAnnounced = false
		currentLegIndex += 1
		currentStepIndex = 0
		if (currentLegIndex > journey.legs.lastIndex) {
			stopSelf()
			MainScope().launch {
				updates.send(ExitMessage())
			}
		} else {
			val leg = journey.legs[currentLegIndex]
			val now = ZonedDateTime.now()
			// TODO to leg method
			if (leg.isTransit() && now.isBefore(journey.legs[currentLegIndex].start.departureTime!!)) {
				announceWait()
			} else {
				announceStart()
			}
			MainScope().launch {
				sendNextLeg()
			}
		}
	}

	private fun listenForLocation() {
		(getSystemService(LOCATION_SERVICE) as LocationManager).let { locationManager ->
			@SuppressLint("MissingPermission")  // NOTE checked in JourneysActivity
			locationManager.requestLocationUpdates(
				LocationManager.GPS_PROVIDER, Second(1).milliseconds(), Metre(2.5).m.toFloat(), this
			)
		}
	}

	private suspend fun sendNextLeg() {
		updates.send(
			if (journey.legs[currentLegIndex].isTransit()) {
				LegMessage(
					journey.legs[currentLegIndex].copy(
						steps = listOf(
							Step(
								Step.Direction.WAIT, Metre(0.0),
								BigDecimal(0), BigDecimal(0),
								"", emptyList()
							)
						)
					),
					currentStepIndex!!,
					journey.legs.getOrNull(currentLegIndex + 1)
				)
			} else {
				StepMessage(
					journey.legs[currentLegIndex].steps[currentStepIndex!!],
					journey.legs[currentLegIndex].steps.getOrNull(currentStepIndex!! + 1),
					journey.legs.getOrNull(currentLegIndex + 1),
					currentStepIndex!!
				)
			}
		)
	}

	private suspend fun sendStep() {
		updates.send(
			StepMessage(
				journey.legs[currentLegIndex].steps[currentStepIndex!!],
				journey.legs[currentLegIndex].steps.getOrNull(currentStepIndex!! + 1),
				journey.legs.getOrNull(currentLegIndex + 1),
				currentStepIndex!!
			)
		)
	}

	private suspend fun sendStop(withWait: Boolean = false) {
		val leg = if (withWait) {
			journey.legs[currentLegIndex].copy(
				steps = listOf(
					Step(
						Step.Direction.WAIT, Metre(0.0),
						BigDecimal(0), BigDecimal(0),
						"", emptyList()
					)
				)
			)
		} else {
			journey.legs[currentLegIndex]
		}
		updates.send(
			LegMessage(
				leg,
				currentStepIndex!!,
				journey.legs.getOrNull(currentLegIndex + 1)
			)
		)
	}

	override fun onInit(status: Int) {
		if (status == TextToSpeech.ERROR) {
			Log.e("JourneyService", "Could not init TTS")
			return
		}

		// TODO unlock more languages
		val result = tts.setLanguage(Locale.ENGLISH)
		if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
			Log.e("JourneyService", "Language not supported")
			return
		}

		ttsInit = true
		announce()
	}

	private fun announce() {
		if (announcements.isNotEmpty()) {
			announce(announcements, importance)
		}
	}

	// TODO multiple languages
	private fun announce(texts: List<Spannable>, importance: Int) {
		if (!ttsInit) {
			announcements = texts
			this.importance = importance
			return
		}

		val id = ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
		when (importance) {
			0 -> {
				// TODO no jingle, default params
			}

			1 -> {
				// TODO short jingle, default params
			}

			2 -> {
				// TODO long jingle, default params
			}

			3 -> {
				// TODO long jingle over alarm stream
			}
		}
		texts.forEachIndexed { i, text ->
			val queueMode = if (i == 0) {
				QUEUE_FLUSH
			} else {
				QUEUE_ADD
			}

			tts.speak(text, queueMode, null, "${i}_$id")
		}
		announcements = emptyList()
	}

	private fun announceStop() {
		val leg = journey.legs[currentLegIndex]
		val stop = leg.getStopAt(currentStepIndex!!)!!
		val announceStops = PreferenceManager.getDefaultSharedPreferences(application)
			.getString(ANNOUNCE_STOPS_KEY, DEFAULT_ANNOUNCE_STOPS) ?: DEFAULT_ANNOUNCE_STOPS
		if (
			announceStops == ANNOUNCE_STOPS_EVERY ||
			(announceStops == ANNOUNCE_STOPS_LAST_TWO
					&& (leg.isPenultimate(currentStepIndex!!) || leg.isLast(currentStepIndex!!))) ||
			(announceStops == ANNOUNCE_STOPS_LAST_ONE && leg.isLast(currentStepIndex!!))
		) {
			val texts = mutableListOf(
				SpannableStringBuilder(getText(R.string.approaching_stop) as SpannedString).applyArgsToSpan(
					stop.place.getName()
				).toSpannable()
			)
			val importance = when (currentStepIndex) {
				leg.intermediateStops.lastIndex + 1 -> {
					texts.add(SpannableString(getString(R.string.this_will_be_penultimate_stop)))
					1
				}

				leg.intermediateStops.lastIndex + 2 -> {
					texts.add(SpannableString(getString(R.string.alight_at_this_stop)))
					2
				}

				else -> 0
			}
			announce(texts, importance)
		}
	}

	private fun announceStep() {
		when (val v = PreferenceManager.getDefaultSharedPreferences(application)
			.getString(ANNOUNCE_STEPS_KEY, DEFAULT_ANNOUNCE_STEPS) ?: DEFAULT_ANNOUNCE_STEPS) {
			ANNOUNCE_STEPS_EVERY -> {
				val texts = journey.legs[currentLegIndex].steps[currentStepIndex!!].getStepTextDescription(
					application,
					journey.legs[currentLegIndex].steps.getOrNull(currentStepIndex!! + 1)
				)
				announce(texts, 0)
			}

			ANNOUNCE_STEPS_MAJOR -> {}
			ANNOUNCE_STEPS_NONE -> {}
			else -> IllegalArgumentException("announce_steps got $v")
		}
	}

	private fun announceWait() {
		val v = PreferenceManager.getDefaultSharedPreferences(application)
			.getString(ANNOUNCE_STEPS_KEY, DEFAULT_ANNOUNCE_STEPS) ?: DEFAULT_ANNOUNCE_STEPS
		if (v == ANNOUNCE_STEPS_NONE) {
			return
		}

		val now = ZonedDateTime.now()
		val leg = journey.legs[currentLegIndex]
		// TODO friendlyUnit + 'in %s'; TEST
		val t = UnitSystem.getSelected(application).contentDescription(
			application,
			Second(Duration.between(now, leg.start.departureTime).seconds.toDouble()),
			true
		)
		val texts = listOf(
			(SpannableStringBuilder(getText(R.string.companion_wait) as SpannedString).applyArgsToSpan(
				leg.start.vehicle.Line.name,
				leg.start.vehicle.Headsign,
				t
			))
		)
		announce(texts, 0)
	}

	private fun announceStart() {
		startAnnounced = true
		val leg = journey.legs[currentLegIndex]
		val texts = if (leg.isTransit()) {
			val announceStop = PreferenceManager.getDefaultSharedPreferences(application)
				.getString(ANNOUNCE_STOPS_KEY, DEFAULT_ANNOUNCE_STOPS) ?: DEFAULT_ANNOUNCE_STOPS
			if (announceStop == ANNOUNCE_STOPS_NONE) {
				emptyList()
			} else {
				listOf(
					(SpannableStringBuilder(getText(R.string.companion_transit_start) as SpannedString).applyArgsToSpan(
						leg.start.vehicle.Line.name,
						leg.origin.getName(),
						leg.start.vehicle.Headsign,
						"${leg.intermediateStops.size + 1}",
						leg.destination.getName()
					).applyOrdinal(leg.intermediateStops.size + 1, application))
				) + if (!leg.end.isRealtime) {
					listOf(SpannableStringBuilder(getText(R.string.leg_is_not_rt)))
				} else {
					emptyList()
				}
			}
		} else {
			val announceStep = PreferenceManager.getDefaultSharedPreferences(application)
				.getString(ANNOUNCE_STEPS_KEY, DEFAULT_ANNOUNCE_STEPS) ?: DEFAULT_ANNOUNCE_STEPS
			if (announceStep == ANNOUNCE_STEPS_NONE) {
				emptyList()
			} else {
				listOf(journey.legs.getOrNull(currentLegIndex + 1)?.let { nextLeg ->
					if (nextLeg.start.platform != null) {
						SpannableStringBuilder(getText(R.string.companion_next_leg_platform) as SpannedString).applyArgsToSpan(
							nextLeg.origin.getName(),
							nextLeg.start.platform,
							nextLeg.start.vehicle.Line.name,
							nextLeg.start.vehicle.Headsign
						)
					} else {
						SpannableStringBuilder(getText(R.string.companion_next_leg_no_platform) as SpannedString).applyArgsToSpan(
							nextLeg.origin.getName(),
							nextLeg.start.vehicle.Line.name,
							nextLeg.start.vehicle.Headsign
						)
					}
				}).mapNotNull { it } + when (announceStep) {
					ANNOUNCE_STEPS_EVERY -> leg.steps[currentStepIndex!!].getStepTextDescription(
						application,
						leg.steps.getOrNull(currentStepIndex!! + 1)
					)

					ANNOUNCE_STEPS_MAJOR -> emptyList()
					else -> throw IllegalArgumentException("announce_steps got $announceStep")
				}
			}
		}

		announce(texts, 0)
	}
}
