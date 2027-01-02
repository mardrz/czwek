#import <Foundation/NSArray.h>
#import <Foundation/NSDictionary.h>
#import <Foundation/NSError.h>
#import <Foundation/NSObject.h>
#import <Foundation/NSSet.h>
#import <Foundation/NSString.h>
#import <Foundation/NSValue.h>

@class NSError, SharedKitAlertCause, SharedKitAlertEffect, SharedKitAnnouncementImportance, SharedKitBimbaErrors, SharedKitBimbaException, SharedKitBoarding, SharedKitCompanionEffect, SharedKitCompanionEffectAnnounce, SharedKitCompanionEffectFinish, SharedKitCompanionEffectRefreshTrip, SharedKitCompanionEffectRescheduleReminders, SharedKitCompanionEffectStartLocationUpdates, SharedKitCompanionEffectStopLocationUpdates, SharedKitCompanionEffectUploadPosition, SharedKitCompanionEvent, SharedKitCompanionEventLocationChanged, SharedKitCompanionEventNextRequested, SharedKitCompanionEventPreviousRequested, SharedKitCompanionEventResumed, SharedKitCompanionEventSettingsChanged, SharedKitCompanionEventSkipLegRequested, SharedKitCompanionEventStarted, SharedKitCompanionEventStopRequested, SharedKitCompanionEventTick, SharedKitCompanionEventTripRefreshed, SharedKitCompanionPhase, SharedKitCompanionPresentation, SharedKitCompanionPresenter, SharedKitCompanionReducer, SharedKitCompanionReminder, SharedKitCompanionSettings, SharedKitCompanionSettingsCompanion, SharedKitCompanionState, SharedKitCompanionStateCompanion, SharedKitCompanionUpdate, SharedKitConventionalUnits, SharedKitDepartArrive, SharedKitDeparture, SharedKitDepartureBoard, SharedKitDepartureFilter, SharedKitDepartureFilterCompanion, SharedKitDeparturesRequest, SharedKitDeparturesRequestCompanion, SharedKitDozenal, SharedKitErrorKind, SharedKitFavourite, SharedKitFavouriteCompanion, SharedKitGeoArea, SharedKitGeoAreaCompanion, SharedKitGeoPoint, SharedKitGeoPointCompanion, SharedKitImperial, SharedKitJourney, SharedKitJourneyCompanion, SharedKitJourneyPage, SharedKitJourneyRequest, SharedKitJourneyRequestCompanion, SharedKitKotlinArray<T>, SharedKitKotlinEnum<E>, SharedKitKotlinEnumCompanion, SharedKitKotlinException, SharedKitKotlinIllegalStateException, SharedKitKotlinNothing, SharedKitKotlinRuntimeException, SharedKitKotlinThrowable, SharedKitKotlinx_serialization_coreSerialKind, SharedKitKotlinx_serialization_coreSerializersModule, SharedKitLeg, SharedKitLegCompanion, SharedKitLegKind, SharedKitLineDirection, SharedKitLineGraph, SharedKitLineGraphNode, SharedKitLineInfo, SharedKitLineInfoCompanion, SharedKitLineType, SharedKitLineTypeCompanion, SharedKitLocalisedText, SharedKitLocalisedTextCompanion, SharedKitMapAppearance, SharedKitMapAppearanceCompanion, SharedKitMetric, SharedKitMileUnits, SharedKitMotisConfiguration, SharedKitMotisConfigurationCompanion, SharedKitNearbyStop, SharedKitPlace, SharedKitPlaceCompanion, SharedKitPlaceKind, SharedKitPolyline, SharedKitProgressSegment, SharedKitQueryParser, SharedKitRegionalMeasurement, SharedKitRgbColour, SharedKitRgbColourCompanion, SharedKitSearchQuery, SharedKitSearchQueryEmpty, SharedKitSearchQueryName, SharedKitSearchQueryPlusCodeInPlace, SharedKitSearchQueryPosition, SharedKitSearchQueryShortPlusCode, SharedKitServiceAlert, SharedKitServiceAlertCompanion, SharedKitSettingsDefaults, SharedKitSettingsKeys, SharedKitSnappedPosition, SharedKitStepAnnouncements, SharedKitStepAnnouncementsCompanion, SharedKitStepDirection, SharedKitStopAnnouncements, SharedKitStopAnnouncementsCompanion, SharedKitStopCall, SharedKitStopCallCompanion, SharedKitStopColours, SharedKitTextArgument, SharedKitTextArgumentDistance, SharedKitTextArgumentDuration, SharedKitTextArgumentNested, SharedKitTextArgumentNumber, SharedKitTextArgumentOrdinal, SharedKitTextArgumentSpokenDozenal, SharedKitTextArgumentText, SharedKitTextArgumentTime, SharedKitTgm, SharedKitTransitLine, SharedKitTransitLineCompanion, SharedKitUnitSetting, SharedKitUnitSettingCompanion, SharedKitUnitSystem, SharedKitUnitSystemCompanion, SharedKitUsCustomary, SharedKitWalkStep, SharedKitWalkStepCompanion, SharedKitZonedTime, SharedKitZonedTimeCompanion;

@protocol SharedKitKotlinAnnotation, SharedKitKotlinComparable, SharedKitKotlinIterator, SharedKitKotlinKAnnotatedElement, SharedKitKotlinKClass, SharedKitKotlinKClassifier, SharedKitKotlinKDeclarationContainer, SharedKitKotlinx_serialization_coreCompositeDecoder, SharedKitKotlinx_serialization_coreCompositeEncoder, SharedKitKotlinx_serialization_coreDecoder, SharedKitKotlinx_serialization_coreDeserializationStrategy, SharedKitKotlinx_serialization_coreEncoder, SharedKitKotlinx_serialization_coreKSerializer, SharedKitKotlinx_serialization_coreSerialDescriptor, SharedKitKotlinx_serialization_coreSerializationStrategy, SharedKitKotlinx_serialization_coreSerializersModuleCollector, SharedKitTextStorage;

NS_ASSUME_NONNULL_BEGIN
#pragma clang diagnostic push
#pragma clang diagnostic ignored "-Wunknown-warning-option"
#pragma clang diagnostic ignored "-Wincompatible-property-type"
#pragma clang diagnostic ignored "-Wnullability"

#pragma push_macro("_Nullable_result")
#if !__has_feature(nullability_nullable_result)
#undef _Nullable_result
#define _Nullable_result _Nullable
#endif

__attribute__((swift_name("KotlinBase")))
@interface SharedKitBase : NSObject
- (instancetype)init __attribute__((unavailable));
+ (instancetype)new __attribute__((unavailable));
+ (void)initialize __attribute__((objc_requires_super));
@end

@interface SharedKitBase (SharedKitBaseCopying) <NSCopying>
@end

__attribute__((swift_name("KotlinMutableSet")))
@interface SharedKitMutableSet<ObjectType> : NSMutableSet<ObjectType>
@end

__attribute__((swift_name("KotlinMutableDictionary")))
@interface SharedKitMutableDictionary<KeyType, ObjectType> : NSMutableDictionary<KeyType, ObjectType>
@end

@interface NSError (NSErrorSharedKitKotlinException)
@property (readonly) id _Nullable kotlinException;
@end

__attribute__((swift_name("KotlinNumber")))
@interface SharedKitNumber : NSNumber
- (instancetype)initWithChar:(char)value __attribute__((unavailable));
- (instancetype)initWithUnsignedChar:(unsigned char)value __attribute__((unavailable));
- (instancetype)initWithShort:(short)value __attribute__((unavailable));
- (instancetype)initWithUnsignedShort:(unsigned short)value __attribute__((unavailable));
- (instancetype)initWithInt:(int)value __attribute__((unavailable));
- (instancetype)initWithUnsignedInt:(unsigned int)value __attribute__((unavailable));
- (instancetype)initWithLong:(long)value __attribute__((unavailable));
- (instancetype)initWithUnsignedLong:(unsigned long)value __attribute__((unavailable));
- (instancetype)initWithLongLong:(long long)value __attribute__((unavailable));
- (instancetype)initWithUnsignedLongLong:(unsigned long long)value __attribute__((unavailable));
- (instancetype)initWithFloat:(float)value __attribute__((unavailable));
- (instancetype)initWithDouble:(double)value __attribute__((unavailable));
- (instancetype)initWithBool:(BOOL)value __attribute__((unavailable));
- (instancetype)initWithInteger:(NSInteger)value __attribute__((unavailable));
- (instancetype)initWithUnsignedInteger:(NSUInteger)value __attribute__((unavailable));
+ (instancetype)numberWithChar:(char)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedChar:(unsigned char)value __attribute__((unavailable));
+ (instancetype)numberWithShort:(short)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedShort:(unsigned short)value __attribute__((unavailable));
+ (instancetype)numberWithInt:(int)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedInt:(unsigned int)value __attribute__((unavailable));
+ (instancetype)numberWithLong:(long)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedLong:(unsigned long)value __attribute__((unavailable));
+ (instancetype)numberWithLongLong:(long long)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedLongLong:(unsigned long long)value __attribute__((unavailable));
+ (instancetype)numberWithFloat:(float)value __attribute__((unavailable));
+ (instancetype)numberWithDouble:(double)value __attribute__((unavailable));
+ (instancetype)numberWithBool:(BOOL)value __attribute__((unavailable));
+ (instancetype)numberWithInteger:(NSInteger)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedInteger:(NSUInteger)value __attribute__((unavailable));
@end

__attribute__((swift_name("KotlinByte")))
@interface SharedKitByte : SharedKitNumber
- (instancetype)initWithChar:(char)value;
+ (instancetype)numberWithChar:(char)value;
@end

__attribute__((swift_name("KotlinUByte")))
@interface SharedKitUByte : SharedKitNumber
- (instancetype)initWithUnsignedChar:(unsigned char)value;
+ (instancetype)numberWithUnsignedChar:(unsigned char)value;
@end

__attribute__((swift_name("KotlinShort")))
@interface SharedKitShort : SharedKitNumber
- (instancetype)initWithShort:(short)value;
+ (instancetype)numberWithShort:(short)value;
@end

__attribute__((swift_name("KotlinUShort")))
@interface SharedKitUShort : SharedKitNumber
- (instancetype)initWithUnsignedShort:(unsigned short)value;
+ (instancetype)numberWithUnsignedShort:(unsigned short)value;
@end

__attribute__((swift_name("KotlinInt")))
@interface SharedKitInt : SharedKitNumber
- (instancetype)initWithInt:(int)value;
+ (instancetype)numberWithInt:(int)value;
@end

__attribute__((swift_name("KotlinUInt")))
@interface SharedKitUInt : SharedKitNumber
- (instancetype)initWithUnsignedInt:(unsigned int)value;
+ (instancetype)numberWithUnsignedInt:(unsigned int)value;
@end

__attribute__((swift_name("KotlinLong")))
@interface SharedKitLong : SharedKitNumber
- (instancetype)initWithLongLong:(long long)value;
+ (instancetype)numberWithLongLong:(long long)value;
@end

__attribute__((swift_name("KotlinULong")))
@interface SharedKitULong : SharedKitNumber
- (instancetype)initWithUnsignedLongLong:(unsigned long long)value;
+ (instancetype)numberWithUnsignedLongLong:(unsigned long long)value;
@end

__attribute__((swift_name("KotlinFloat")))
@interface SharedKitFloat : SharedKitNumber
- (instancetype)initWithFloat:(float)value;
+ (instancetype)numberWithFloat:(float)value;
@end

__attribute__((swift_name("KotlinDouble")))
@interface SharedKitDouble : SharedKitNumber
- (instancetype)initWithDouble:(double)value;
+ (instancetype)numberWithDouble:(double)value;
@end

__attribute__((swift_name("KotlinBoolean")))
@interface SharedKitBoolean : SharedKitNumber
- (instancetype)initWithBool:(BOOL)value;
+ (instancetype)numberWithBool:(BOOL)value;
@end

__attribute__((swift_name("KotlinComparable")))
@protocol SharedKitKotlinComparable
@required
- (int32_t)compareToOther:(id _Nullable)other __attribute__((swift_name("compareTo(other:)")));
@end

__attribute__((swift_name("KotlinEnum")))
@interface SharedKitKotlinEnum<E> : SharedKitBase <SharedKitKotlinComparable>
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitKotlinEnumCompanion *companion __attribute__((swift_name("companion")));
- (int32_t)compareToOther:(E)other __attribute__((swift_name("compareTo(other:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *name __attribute__((swift_name("name")));
@property (readonly) int32_t ordinal __attribute__((swift_name("ordinal")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DepartArrive")))
@interface SharedKitDepartArrive : SharedKitKotlinEnum<SharedKitDepartArrive *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitDepartArrive *depart __attribute__((swift_name("depart")));
@property (class, readonly) SharedKitDepartArrive *arrive __attribute__((swift_name("arrive")));
+ (SharedKitKotlinArray<SharedKitDepartArrive *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitDepartArrive *> *entries __attribute__((swift_name("entries")));
@end


/** How much an announcement should draw attention, for example with a sound before it. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("AnnouncementImportance")))
@interface SharedKitAnnouncementImportance : SharedKitKotlinEnum<SharedKitAnnouncementImportance *>
+ (instancetype)alloc __attribute__((unavailable));

/** How much an announcement should draw attention, for example with a sound before it. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitAnnouncementImportance *normal __attribute__((swift_name("normal")));
@property (class, readonly) SharedKitAnnouncementImportance *important __attribute__((swift_name("important")));
@property (class, readonly) SharedKitAnnouncementImportance *urgent __attribute__((swift_name("urgent")));
+ (SharedKitKotlinArray<SharedKitAnnouncementImportance *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitAnnouncementImportance *> *entries __attribute__((swift_name("entries")));
@end


/** Something to do after [CompanionReducer.reduce]. */
__attribute__((swift_name("CompanionEffect")))
@interface SharedKitCompanionEffect : SharedKitBase
@end


/** Say [texts] one after another, interrupting the previous announcement. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEffect.Announce")))
@interface SharedKitCompanionEffectAnnounce : SharedKitCompanionEffect
- (instancetype)initWithTexts:(NSArray<SharedKitLocalisedText *> *)texts importance:(SharedKitAnnouncementImportance *)importance __attribute__((swift_name("init(texts:importance:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionEffectAnnounce *)doCopyTexts:(NSArray<SharedKitLocalisedText *> *)texts importance:(SharedKitAnnouncementImportance *)importance __attribute__((swift_name("doCopy(texts:importance:)")));

/** Say [texts] one after another, interrupting the previous announcement. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Say [texts] one after another, interrupting the previous announcement. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Say [texts] one after another, interrupting the previous announcement. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitAnnouncementImportance *importance __attribute__((swift_name("importance")));
@property (readonly) NSArray<SharedKitLocalisedText *> *texts __attribute__((swift_name("texts")));
@end


/** Close the companion and remove its saved state, notifications and Live Activity. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEffect.Finish")))
@interface SharedKitCompanionEffectFinish : SharedKitCompanionEffect
+ (instancetype)alloc __attribute__((unavailable));

/** Close the companion and remove its saved state, notifications and Live Activity. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)finish __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEffectFinish *shared __attribute__((swift_name("shared")));

/** Close the companion and remove its saved state, notifications and Live Activity. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Close the companion and remove its saved state, notifications and Live Activity. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Close the companion and remove its saved state, notifications and Live Activity. */
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** Download the trip and send [CompanionEvent.TripRefreshed] with the same [legIndex]. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEffect.RefreshTrip")))
@interface SharedKitCompanionEffectRefreshTrip : SharedKitCompanionEffect
- (instancetype)initWithLegIndex:(int32_t)legIndex tripId:(NSString *)tripId __attribute__((swift_name("init(legIndex:tripId:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionEffectRefreshTrip *)doCopyLegIndex:(int32_t)legIndex tripId:(NSString *)tripId __attribute__((swift_name("doCopy(legIndex:tripId:)")));

/** Download the trip and send [CompanionEvent.TripRefreshed] with the same [legIndex]. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Download the trip and send [CompanionEvent.TripRefreshed] with the same [legIndex]. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Download the trip and send [CompanionEvent.TripRefreshed] with the same [legIndex]. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t legIndex __attribute__((swift_name("legIndex")));
@property (readonly) NSString *tripId __attribute__((swift_name("tripId")));
@end


/** Replace all scheduled notifications with [CompanionPresenter.reminders]. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEffect.RescheduleReminders")))
@interface SharedKitCompanionEffectRescheduleReminders : SharedKitCompanionEffect
+ (instancetype)alloc __attribute__((unavailable));

/** Replace all scheduled notifications with [CompanionPresenter.reminders]. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)rescheduleReminders __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEffectRescheduleReminders *shared __attribute__((swift_name("shared")));

/** Replace all scheduled notifications with [CompanionPresenter.reminders]. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Replace all scheduled notifications with [CompanionPresenter.reminders]. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Replace all scheduled notifications with [CompanionPresenter.reminders]. */
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEffect.StartLocationUpdates")))
@interface SharedKitCompanionEffectStartLocationUpdates : SharedKitCompanionEffect
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)startLocationUpdates __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEffectStartLocationUpdates *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEffect.StopLocationUpdates")))
@interface SharedKitCompanionEffectStopLocationUpdates : SharedKitCompanionEffect
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)stopLocationUpdates __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEffectStopLocationUpdates *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** Upload the position for crowdsourcing. Failures need no retry. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEffect.UploadPosition")))
@interface SharedKitCompanionEffectUploadPosition : SharedKitCompanionEffect
- (instancetype)initWithTripId:(NSString *)tripId position:(SharedKitGeoPoint *)position __attribute__((swift_name("init(tripId:position:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionEffectUploadPosition *)doCopyTripId:(NSString *)tripId position:(SharedKitGeoPoint *)position __attribute__((swift_name("doCopy(tripId:position:)")));

/** Upload the position for crowdsourcing. Failures need no retry. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Upload the position for crowdsourcing. Failures need no retry. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Upload the position for crowdsourcing. Failures need no retry. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitGeoPoint *position __attribute__((swift_name("position")));
@property (readonly) NSString *tripId __attribute__((swift_name("tripId")));
@end


/** Something that happened and may change a [CompanionState]. */
__attribute__((swift_name("CompanionEvent")))
@interface SharedKitCompanionEvent : SharedKitBase
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.LocationChanged")))
@interface SharedKitCompanionEventLocationChanged : SharedKitCompanionEvent
- (instancetype)initWithPosition:(SharedKitGeoPoint *)position __attribute__((swift_name("init(position:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionEventLocationChanged *)doCopyPosition:(SharedKitGeoPoint *)position __attribute__((swift_name("doCopy(position:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitGeoPoint *position __attribute__((swift_name("position")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.NextRequested")))
@interface SharedKitCompanionEventNextRequested : SharedKitCompanionEvent
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)nextRequested __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEventNextRequested *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.PreviousRequested")))
@interface SharedKitCompanionEventPreviousRequested : SharedKitCompanionEvent
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)previousRequested __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEventPreviousRequested *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** The app was launched again with a saved state, or returned to the foreground. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.Resumed")))
@interface SharedKitCompanionEventResumed : SharedKitCompanionEvent
+ (instancetype)alloc __attribute__((unavailable));

/** The app was launched again with a saved state, or returned to the foreground. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)resumed __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEventResumed *shared __attribute__((swift_name("shared")));

/** The app was launched again with a saved state, or returned to the foreground. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** The app was launched again with a saved state, or returned to the foreground. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** The app was launched again with a saved state, or returned to the foreground. */
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.SettingsChanged")))
@interface SharedKitCompanionEventSettingsChanged : SharedKitCompanionEvent
- (instancetype)initWithSettings:(SharedKitCompanionSettings *)settings __attribute__((swift_name("init(settings:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionEventSettingsChanged *)doCopySettings:(SharedKitCompanionSettings *)settings __attribute__((swift_name("doCopy(settings:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitCompanionSettings *settings __attribute__((swift_name("settings")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.SkipLegRequested")))
@interface SharedKitCompanionEventSkipLegRequested : SharedKitCompanionEvent
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)skipLegRequested __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEventSkipLegRequested *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** The user has started the companion. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.Started")))
@interface SharedKitCompanionEventStarted : SharedKitCompanionEvent
+ (instancetype)alloc __attribute__((unavailable));

/** The user has started the companion. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)started __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEventStarted *shared __attribute__((swift_name("shared")));

/** The user has started the companion. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** The user has started the companion. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** The user has started the companion. */
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.StopRequested")))
@interface SharedKitCompanionEventStopRequested : SharedKitCompanionEvent
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)stopRequested __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEventStopRequested *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** Time has passed. Send it about every 15 seconds when possible; gaps do no harm. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.Tick")))
@interface SharedKitCompanionEventTick : SharedKitCompanionEvent
+ (instancetype)alloc __attribute__((unavailable));

/** Time has passed. Send it about every 15 seconds when possible; gaps do no harm. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)tick __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionEventTick *shared __attribute__((swift_name("shared")));

/** Time has passed. Send it about every 15 seconds when possible; gaps do no harm. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Time has passed. Send it about every 15 seconds when possible; gaps do no harm. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Time has passed. Send it about every 15 seconds when possible; gaps do no harm. */
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** The full trip asked for by [CompanionEffect.RefreshTrip]. Do not send failures. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionEvent.TripRefreshed")))
@interface SharedKitCompanionEventTripRefreshed : SharedKitCompanionEvent
- (instancetype)initWithLegIndex:(int32_t)legIndex trip:(SharedKitLeg *)trip __attribute__((swift_name("init(legIndex:trip:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionEventTripRefreshed *)doCopyLegIndex:(int32_t)legIndex trip:(SharedKitLeg *)trip __attribute__((swift_name("doCopy(legIndex:trip:)")));

/** The full trip asked for by [CompanionEffect.RefreshTrip]. Do not send failures. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** The full trip asked for by [CompanionEffect.RefreshTrip]. Do not send failures. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** The full trip asked for by [CompanionEffect.RefreshTrip]. Do not send failures. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t legIndex __attribute__((swift_name("legIndex")));
@property (readonly) SharedKitLeg *trip __attribute__((swift_name("trip")));
@end


/** What the traveller is doing. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionPhase")))
@interface SharedKitCompanionPhase : SharedKitKotlinEnum<SharedKitCompanionPhase *>
+ (instancetype)alloc __attribute__((unavailable));

/** What the traveller is doing. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitCompanionPhase *waiting __attribute__((swift_name("waiting")));
@property (class, readonly) SharedKitCompanionPhase *riding __attribute__((swift_name("riding")));
@property (class, readonly) SharedKitCompanionPhase *walking __attribute__((swift_name("walking")));
@property (class, readonly) SharedKitCompanionPhase *finished __attribute__((swift_name("finished")));
+ (SharedKitKotlinArray<SharedKitCompanionPhase *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitCompanionPhase *> *entries __attribute__((swift_name("entries")));
@end


/**
 * What a Live Activity or a notification shows.
 *
 * @property text null when there is nothing to add to [title]
 * @property progress share of the journey's time that has passed, from 0 to 1
 * @property countdownTo departure while waiting, arrival during a leg
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionPresentation")))
@interface SharedKitCompanionPresentation : SharedKitBase
- (instancetype)initWithPhase:(SharedKitCompanionPhase *)phase title:(SharedKitLocalisedText *)title text:(SharedKitLocalisedText * _Nullable)text line:(SharedKitLineInfo * _Nullable)line progress:(double)progress segments:(NSArray<SharedKitProgressSegment *> *)segments countdownTo:(SharedKitZonedTime * _Nullable)countdownTo __attribute__((swift_name("init(phase:title:text:line:progress:segments:countdownTo:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionPresentation *)doCopyPhase:(SharedKitCompanionPhase *)phase title:(SharedKitLocalisedText *)title text:(SharedKitLocalisedText * _Nullable)text line:(SharedKitLineInfo * _Nullable)line progress:(double)progress segments:(NSArray<SharedKitProgressSegment *> *)segments countdownTo:(SharedKitZonedTime * _Nullable)countdownTo __attribute__((swift_name("doCopy(phase:title:text:line:progress:segments:countdownTo:)")));

/**
 * What a Live Activity or a notification shows.
 *
 * @property text null when there is nothing to add to [title]
 * @property progress share of the journey's time that has passed, from 0 to 1
 * @property countdownTo departure while waiting, arrival during a leg
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * What a Live Activity or a notification shows.
 *
 * @property text null when there is nothing to add to [title]
 * @property progress share of the journey's time that has passed, from 0 to 1
 * @property countdownTo departure while waiting, arrival during a leg
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * What a Live Activity or a notification shows.
 *
 * @property text null when there is nothing to add to [title]
 * @property progress share of the journey's time that has passed, from 0 to 1
 * @property countdownTo departure while waiting, arrival during a leg
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitZonedTime * _Nullable countdownTo __attribute__((swift_name("countdownTo")));
@property (readonly) SharedKitLineInfo * _Nullable line __attribute__((swift_name("line")));
@property (readonly) SharedKitCompanionPhase *phase __attribute__((swift_name("phase")));
@property (readonly) double progress __attribute__((swift_name("progress")));
@property (readonly) NSArray<SharedKitProgressSegment *> *segments __attribute__((swift_name("segments")));
@property (readonly) SharedKitLocalisedText * _Nullable text __attribute__((swift_name("text")));
@property (readonly) SharedKitLocalisedText *title __attribute__((swift_name("title")));
@end


/** Turns a [CompanionState] into content for the system's surfaces. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionPresenter")))
@interface SharedKitCompanionPresenter : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** Turns a [CompanionState] into content for the system's surfaces. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companionPresenter __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionPresenter *shared __attribute__((swift_name("shared")));

/** Null once the journey is finished. */
- (SharedKitCompanionPresentation * _Nullable)presentState:(SharedKitCompanionState *)state nowMilliseconds:(int64_t)nowMilliseconds __attribute__((swift_name("present(state:nowMilliseconds:)")));

/** Notifications for boarding and alighting during the rest of the journey. */
- (NSArray<SharedKitCompanionReminder *> *)remindersState:(SharedKitCompanionState *)state nowMilliseconds:(int64_t)nowMilliseconds __attribute__((swift_name("reminders(state:nowMilliseconds:)")));
@end


/** The logic of the live companion, without side effects or its own clock. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionReducer")))
@interface SharedKitCompanionReducer : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** The logic of the live companion, without side effects or its own clock. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companionReducer __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionReducer *shared __attribute__((swift_name("shared")));

/** What follows from [event] happening at [nowMilliseconds]. A finished state never changes. */
- (SharedKitCompanionUpdate *)reduceState:(SharedKitCompanionState *)state event:(SharedKitCompanionEvent *)event nowMilliseconds:(int64_t)nowMilliseconds __attribute__((swift_name("reduce(state:event:nowMilliseconds:)")));
@end


/** A notification to show at [time] even if the app is not running then. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionReminder")))
@interface SharedKitCompanionReminder : SharedKitBase
- (instancetype)initWithId:(NSString *)id time:(SharedKitZonedTime *)time title:(SharedKitLocalisedText *)title text:(SharedKitLocalisedText *)text __attribute__((swift_name("init(id:time:title:text:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionReminder *)doCopyId:(NSString *)id time:(SharedKitZonedTime *)time title:(SharedKitLocalisedText *)title text:(SharedKitLocalisedText *)text __attribute__((swift_name("doCopy(id:time:title:text:)")));

/** A notification to show at [time] even if the app is not running then. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A notification to show at [time] even if the app is not running then. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A notification to show at [time] even if the app is not running then. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *id __attribute__((swift_name("id")));
@property (readonly) SharedKitLocalisedText *text __attribute__((swift_name("text")));
@property (readonly) SharedKitZonedTime *time __attribute__((swift_name("time")));
@property (readonly) SharedKitLocalisedText *title __attribute__((swift_name("title")));
@end


/** The user's settings that the companion depends on. [sharesPosition] requires explicit consent.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionSettings")))
@interface SharedKitCompanionSettings : SharedKitBase
- (instancetype)initWithStepAnnouncements:(SharedKitStepAnnouncements *)stepAnnouncements stopAnnouncements:(SharedKitStopAnnouncements *)stopAnnouncements sharesPosition:(BOOL)sharesPosition __attribute__((swift_name("init(stepAnnouncements:stopAnnouncements:sharesPosition:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitCompanionSettingsCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitCompanionSettings *)doCopyStepAnnouncements:(SharedKitStepAnnouncements *)stepAnnouncements stopAnnouncements:(SharedKitStopAnnouncements *)stopAnnouncements sharesPosition:(BOOL)sharesPosition __attribute__((swift_name("doCopy(stepAnnouncements:stopAnnouncements:sharesPosition:)")));

/** The user's settings that the companion depends on. [sharesPosition] requires explicit consent. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** The user's settings that the companion depends on. [sharesPosition] requires explicit consent. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** The user's settings that the companion depends on. [sharesPosition] requires explicit consent. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) BOOL sharesPosition __attribute__((swift_name("sharesPosition")));
@property (readonly) SharedKitStepAnnouncements *stepAnnouncements __attribute__((swift_name("stepAnnouncements")));
@property (readonly) SharedKitStopAnnouncements *stopAnnouncements __attribute__((swift_name("stopAnnouncements")));
@end


/** The user's settings that the companion depends on. [sharesPosition] requires explicit consent. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionSettings.Companion")))
@interface SharedKitCompanionSettingsCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** The user's settings that the companion depends on. [sharesPosition] requires explicit consent. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionSettingsCompanion *shared __attribute__((swift_name("shared")));

/** The user's settings that the companion depends on. [sharesPosition] requires explicit consent. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/**
 * Everything the live companion knows. Only [CompanionReducer] makes new states.
 *
 * @property stepIndex a walking step, or an index in [Leg.stops] on public transport
 * @property snappedPosition the user's position moved onto the walking route, if close to it
 * @property isSharingPosition whether the last position qualified for crowdsourcing
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionState")))
@interface SharedKitCompanionState : SharedKitBase
- (instancetype)initWithJourney:(SharedKitJourney *)journey settings:(SharedKitCompanionSettings *)settings legIndex:(int32_t)legIndex stepIndex:(int32_t)stepIndex isFinished:(BOOL)isFinished snappedPosition:(SharedKitGeoPoint * _Nullable)snappedPosition isSharingPosition:(BOOL)isSharingPosition isStartAnnounced:(BOOL)isStartAnnounced lastUploadMilliseconds:(SharedKitLong * _Nullable)lastUploadMilliseconds lastRefreshMilliseconds:(SharedKitLong * _Nullable)lastRefreshMilliseconds __attribute__((swift_name("init(journey:settings:legIndex:stepIndex:isFinished:snappedPosition:isSharingPosition:isStartAnnounced:lastUploadMilliseconds:lastRefreshMilliseconds:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitCompanionStateCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitCompanionState *)doCopyJourney:(SharedKitJourney *)journey settings:(SharedKitCompanionSettings *)settings legIndex:(int32_t)legIndex stepIndex:(int32_t)stepIndex isFinished:(BOOL)isFinished snappedPosition:(SharedKitGeoPoint * _Nullable)snappedPosition isSharingPosition:(BOOL)isSharingPosition isStartAnnounced:(BOOL)isStartAnnounced lastUploadMilliseconds:(SharedKitLong * _Nullable)lastUploadMilliseconds lastRefreshMilliseconds:(SharedKitLong * _Nullable)lastRefreshMilliseconds __attribute__((swift_name("doCopy(journey:settings:legIndex:stepIndex:isFinished:snappedPosition:isSharingPosition:isStartAnnounced:lastUploadMilliseconds:lastRefreshMilliseconds:)")));

/**
 * Everything the live companion knows. Only [CompanionReducer] makes new states.
 *
 * @property stepIndex a walking step, or an index in [Leg.stops] on public transport
 * @property snappedPosition the user's position moved onto the walking route, if close to it
 * @property isSharingPosition whether the last position qualified for crowdsourcing
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * Everything the live companion knows. Only [CompanionReducer] makes new states.
 *
 * @property stepIndex a walking step, or an index in [Leg.stops] on public transport
 * @property snappedPosition the user's position moved onto the walking route, if close to it
 * @property isSharingPosition whether the last position qualified for crowdsourcing
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (SharedKitCompanionPhase *)phaseAtNowMilliseconds:(int64_t)nowMilliseconds __attribute__((swift_name("phaseAt(nowMilliseconds:)")));

/** This state as text, for resuming after the app was closed. */
- (NSString *)toJson __attribute__((swift_name("toJson()")));

/**
 * Everything the live companion knows. Only [CompanionReducer] makes new states.
 *
 * @property stepIndex a walking step, or an index in [Leg.stops] on public transport
 * @property snappedPosition the user's position moved onto the walking route, if close to it
 * @property isSharingPosition whether the last position qualified for crowdsourcing
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitLeg * _Nullable currentLeg __attribute__((swift_name("currentLeg")));

/** The walking step to follow; null on public transport and on walks without instructions. */
@property (readonly) SharedKitWalkStep * _Nullable currentStep __attribute__((swift_name("currentStep")));

/** The stop being approached or stood at; null outside public transport. */
@property (readonly) SharedKitStopCall * _Nullable currentStop __attribute__((swift_name("currentStop")));
@property (readonly) BOOL isFinished __attribute__((swift_name("isFinished")));
@property (readonly) BOOL isSharingPosition __attribute__((swift_name("isSharingPosition")));
@property (readonly) SharedKitJourney *journey __attribute__((swift_name("journey")));
@property (readonly) int32_t legIndex __attribute__((swift_name("legIndex")));
@property (readonly) SharedKitLeg * _Nullable nextLeg __attribute__((swift_name("nextLeg")));
@property (readonly) SharedKitWalkStep * _Nullable nextStep __attribute__((swift_name("nextStep")));
@property (readonly) SharedKitCompanionSettings *settings __attribute__((swift_name("settings")));
@property (readonly) SharedKitGeoPoint * _Nullable snappedPosition __attribute__((swift_name("snappedPosition")));
@property (readonly) int32_t stepIndex __attribute__((swift_name("stepIndex")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionState.Companion")))
@interface SharedKitCompanionStateCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitCompanionStateCompanion *shared __attribute__((swift_name("shared")));

/** The state before [CompanionEvent.Started]. */
- (SharedKitCompanionState *)createJourney:(SharedKitJourney *)journey settings:(SharedKitCompanionSettings *)settings __attribute__((swift_name("create(journey:settings:)")));

/** Reads what [toJson] wrote; null when it is damaged or comes from an incompatible version. */
- (SharedKitCompanionState * _Nullable)fromJsonText:(NSString *)text __attribute__((swift_name("fromJson(text:)")));
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/** A new state with what should be done about it, in order. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CompanionUpdate")))
@interface SharedKitCompanionUpdate : SharedKitBase
- (instancetype)initWithState:(SharedKitCompanionState *)state effects:(NSArray<SharedKitCompanionEffect *> *)effects __attribute__((swift_name("init(state:effects:)"))) __attribute__((objc_designated_initializer));
- (SharedKitCompanionUpdate *)doCopyState:(SharedKitCompanionState *)state effects:(NSArray<SharedKitCompanionEffect *> *)effects __attribute__((swift_name("doCopy(state:effects:)")));

/** A new state with what should be done about it, in order. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A new state with what should be done about it, in order. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A new state with what should be done about it, in order. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<SharedKitCompanionEffect *> *effects __attribute__((swift_name("effects")));
@property (readonly) SharedKitCompanionState *state __attribute__((swift_name("state")));
@end


/** One leg on the progress bar; [line] is null for walking. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ProgressSegment")))
@interface SharedKitProgressSegment : SharedKitBase
- (instancetype)initWithDurationSeconds:(int64_t)durationSeconds line:(SharedKitLineInfo * _Nullable)line __attribute__((swift_name("init(durationSeconds:line:)"))) __attribute__((objc_designated_initializer));
- (SharedKitProgressSegment *)doCopyDurationSeconds:(int64_t)durationSeconds line:(SharedKitLineInfo * _Nullable)line __attribute__((swift_name("doCopy(durationSeconds:line:)")));

/** One leg on the progress bar; [line] is null for walking. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** One leg on the progress bar; [line] is null for walking. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** One leg on the progress bar; [line] is null for walking. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int64_t durationSeconds __attribute__((swift_name("durationSeconds")));
@property (readonly) SharedKitLineInfo * _Nullable line __attribute__((swift_name("line")));
@end


/** A saved stop. Empty [lineNames] or [platforms] mean all of them.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Favourite")))
@interface SharedKitFavourite : SharedKitBase
- (instancetype)initWithStopId:(NSString *)stopId stopName:(NSString *)stopName lineNames:(NSArray<NSString *> *)lineNames platforms:(NSArray<NSString *> *)platforms isExactStop:(BOOL)isExactStop __attribute__((swift_name("init(stopId:stopName:lineNames:platforms:isExactStop:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitFavouriteCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitFavourite *)doCopyStopId:(NSString *)stopId stopName:(NSString *)stopName lineNames:(NSArray<NSString *> *)lineNames platforms:(NSArray<NSString *> *)platforms isExactStop:(BOOL)isExactStop __attribute__((swift_name("doCopy(stopId:stopName:lineNames:platforms:isExactStop:)")));

/** A saved stop. Empty [lineNames] or [platforms] mean all of them. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A saved stop. Empty [lineNames] or [platforms] mean all of them. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** The departure for this favourite's card: the first that matches, runs and can be boarded. */
- (SharedKitDeparture * _Nullable)nextDepartureDepartures:(NSArray<SharedKitDeparture *> *)departures nowMilliseconds:(int64_t)nowMilliseconds __attribute__((swift_name("nextDeparture(departures:nowMilliseconds:)")));

/** A saved stop. Empty [lineNames] or [platforms] mean all of them. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitDepartureFilter *filter __attribute__((swift_name("filter")));
@property (readonly) BOOL isExactStop __attribute__((swift_name("isExactStop")));
@property (readonly) NSArray<NSString *> *lineNames __attribute__((swift_name("lineNames")));
@property (readonly) NSArray<NSString *> *platforms __attribute__((swift_name("platforms")));
@property (readonly) NSString *stopId __attribute__((swift_name("stopId")));
@property (readonly) NSString *stopName __attribute__((swift_name("stopName")));
@end


/** A saved stop. Empty [lineNames] or [platforms] mean all of them. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Favourite.Companion")))
@interface SharedKitFavouriteCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** A saved stop. Empty [lineNames] or [platforms] mean all of them. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitFavouriteCompanion *shared __attribute__((swift_name("shared")));

/** A saved stop. Empty [lineNames] or [platforms] mean all of them. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/**
 * The ordered list of favourites. Every change is saved at once; when that fails, the change is
 * undone and the function returns false. Use it from one thread only.
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("FavouritesStore")))
@interface SharedKitFavouritesStore : SharedKitBase
- (instancetype)initWithStorage:(id<SharedKitTextStorage>)storage __attribute__((swift_name("init(storage:)"))) __attribute__((objc_designated_initializer));

/** Gives up on unreadable data and starts with an empty list. */
- (BOOL)discardDamagedData __attribute__((swift_name("discardDamagedData()")));
- (SharedKitFavourite * _Nullable)favouriteStopId:(NSString *)stopId __attribute__((swift_name("favourite(stopId:)")));

/** Moves the favourite at [fromIndex] so that it ends up at [toIndex]. */
- (BOOL)moveFromIndex:(int32_t)fromIndex toIndex:(int32_t)toIndex __attribute__((swift_name("move(fromIndex:toIndex:)")));
- (BOOL)removeStopId:(NSString *)stopId __attribute__((swift_name("remove(stopId:)")));

/** Puts a removed favourite back at its old [index]. */
- (BOOL)restoreFavourite:(SharedKitFavourite *)favourite index:(int32_t)index __attribute__((swift_name("restore(favourite:index:)")));

/** Adds [favourite] at the end, or updates the one for the same stop in its place. */
- (BOOL)saveFavourite:(SharedKitFavourite *)favourite __attribute__((swift_name("save(favourite:)")));

/** Favourites in the user's order. */
@property (readonly) NSArray<SharedKitFavourite *> *favourites __attribute__((swift_name("favourites")));

/**
 * Whether the saved data could not be read. All changes are refused then, so that it does not get
 * overwritten, until [discardDamagedData].
 */
@property (readonly) BOOL isDamaged __attribute__((swift_name("isDamaged")));
@end


/** Keeps one text between launches, for example in a file. Implementations must not throw. */
__attribute__((swift_name("TextStorage")))
@protocol SharedKitTextStorage
@required

/** The saved text, or null when nothing was saved yet. */
- (NSString * _Nullable)read __attribute__((swift_name("read()")));

/** Replaces the saved text at once, never partially, and returns whether that worked. */
- (BOOL)writeText:(NSString *)text __attribute__((swift_name("write(text:)")));
@end


/** A journey found by the planner. It always has at least one leg.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Journey")))
@interface SharedKitJourney : SharedKitBase
- (instancetype)initWithId:(NSString *)id start:(SharedKitZonedTime *)start end:(SharedKitZonedTime *)end durationSeconds:(int64_t)durationSeconds transfers:(int32_t)transfers legs:(NSArray<SharedKitLeg *> *)legs __attribute__((swift_name("init(id:start:end:durationSeconds:transfers:legs:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitJourneyCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitJourney *)doCopyId:(NSString *)id start:(SharedKitZonedTime *)start end:(SharedKitZonedTime *)end durationSeconds:(int64_t)durationSeconds transfers:(int32_t)transfers legs:(NSArray<SharedKitLeg *> *)legs __attribute__((swift_name("doCopy(id:start:end:durationSeconds:transfers:legs:)")));

/** A journey found by the planner. It always has at least one leg. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A journey found by the planner. It always has at least one leg. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** The leg in progress, or the next one between two legs. After the end, the last one. */
- (int32_t)legIndexAtNowMilliseconds:(int64_t)nowMilliseconds __attribute__((swift_name("legIndexAt(nowMilliseconds:)")));

/** A journey found by the planner. It always has at least one leg. */
- (NSString *)description __attribute__((swift_name("description()")));

/** A copy with the leg at [index] replaced; the same journey when there is no such leg. */
- (SharedKitJourney *)withLegIndex:(int32_t)index leg:(SharedKitLeg *)leg __attribute__((swift_name("withLeg(index:leg:)")));
@property (readonly) int64_t durationSeconds __attribute__((swift_name("durationSeconds")));
@property (readonly) SharedKitZonedTime *end __attribute__((swift_name("end")));
@property (readonly) NSString *id __attribute__((swift_name("id")));
@property (readonly) NSArray<SharedKitLeg *> *legs __attribute__((swift_name("legs")));
@property (readonly) SharedKitZonedTime *start __attribute__((swift_name("start")));
@property (readonly) int32_t transfers __attribute__((swift_name("transfers")));
@property (readonly) NSArray<SharedKitLeg *> *transitLegs __attribute__((swift_name("transitLegs")));
@end


/** A journey found by the planner. It always has at least one leg. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Journey.Companion")))
@interface SharedKitJourneyCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** A journey found by the planner. It always has at least one leg. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitJourneyCompanion *shared __attribute__((swift_name("shared")));

/** A journey found by the planner. It always has at least one leg. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/** Result of planning. [directJourneys] use no public transport, usually a single walk. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("JourneyPage")))
@interface SharedKitJourneyPage : SharedKitBase
- (instancetype)initWithJourneys:(NSArray<SharedKitJourney *> *)journeys directJourneys:(NSArray<SharedKitJourney *> *)directJourneys previousPageCursor:(NSString * _Nullable)previousPageCursor nextPageCursor:(NSString * _Nullable)nextPageCursor __attribute__((swift_name("init(journeys:directJourneys:previousPageCursor:nextPageCursor:)"))) __attribute__((objc_designated_initializer));
- (SharedKitJourneyPage *)doCopyJourneys:(NSArray<SharedKitJourney *> *)journeys directJourneys:(NSArray<SharedKitJourney *> *)directJourneys previousPageCursor:(NSString * _Nullable)previousPageCursor nextPageCursor:(NSString * _Nullable)nextPageCursor __attribute__((swift_name("doCopy(journeys:directJourneys:previousPageCursor:nextPageCursor:)")));

/** Result of planning. [directJourneys] use no public transport, usually a single walk. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Result of planning. [directJourneys] use no public transport, usually a single walk. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Result of planning. [directJourneys] use no public transport, usually a single walk. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<SharedKitJourney *> *directJourneys __attribute__((swift_name("directJourneys")));
@property (readonly) NSArray<SharedKitJourney *> *journeys __attribute__((swift_name("journeys")));
@property (readonly) NSString * _Nullable nextPageCursor __attribute__((swift_name("nextPageCursor")));
@property (readonly) NSString * _Nullable previousPageCursor __attribute__((swift_name("previousPageCursor")));
@end


/** One part of a journey, without a change of vehicle. A full trip is also represented as a leg.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Leg")))
@interface SharedKitLeg : SharedKitBase
- (instancetype)initWithKind:(SharedKitLegKind *)kind tripId:(NSString * _Nullable)tripId line:(SharedKitLineInfo * _Nullable)line headsign:(NSString * _Nullable)headsign agencyName:(NSString * _Nullable)agencyName origin:(SharedKitStopCall *)origin intermediateStops:(NSArray<SharedKitStopCall *> *)intermediateStops destination:(SharedKitStopCall *)destination start:(SharedKitZonedTime *)start scheduledStart:(SharedKitZonedTime *)scheduledStart end:(SharedKitZonedTime *)end scheduledEnd:(SharedKitZonedTime *)scheduledEnd durationSeconds:(int64_t)durationSeconds distanceMetres:(SharedKitDouble * _Nullable)distanceMetres shape:(NSArray<SharedKitGeoPoint *> *)shape steps:(NSArray<SharedKitWalkStep *> *)steps alerts:(NSArray<SharedKitServiceAlert *> *)alerts isRealtime:(BOOL)isRealtime isAdditionalService:(BOOL)isAdditionalService isCancelled:(BOOL)isCancelled __attribute__((swift_name("init(kind:tripId:line:headsign:agencyName:origin:intermediateStops:destination:start:scheduledStart:end:scheduledEnd:durationSeconds:distanceMetres:shape:steps:alerts:isRealtime:isAdditionalService:isCancelled:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitLegCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitLeg *)doCopyKind:(SharedKitLegKind *)kind tripId:(NSString * _Nullable)tripId line:(SharedKitLineInfo * _Nullable)line headsign:(NSString * _Nullable)headsign agencyName:(NSString * _Nullable)agencyName origin:(SharedKitStopCall *)origin intermediateStops:(NSArray<SharedKitStopCall *> *)intermediateStops destination:(SharedKitStopCall *)destination start:(SharedKitZonedTime *)start scheduledStart:(SharedKitZonedTime *)scheduledStart end:(SharedKitZonedTime *)end scheduledEnd:(SharedKitZonedTime *)scheduledEnd durationSeconds:(int64_t)durationSeconds distanceMetres:(SharedKitDouble * _Nullable)distanceMetres shape:(NSArray<SharedKitGeoPoint *> *)shape steps:(NSArray<SharedKitWalkStep *> *)steps alerts:(NSArray<SharedKitServiceAlert *> *)alerts isRealtime:(BOOL)isRealtime isAdditionalService:(BOOL)isAdditionalService isCancelled:(BOOL)isCancelled __attribute__((swift_name("doCopy(kind:tripId:line:headsign:agencyName:origin:intermediateStops:destination:start:scheduledStart:end:scheduledEnd:durationSeconds:distanceMetres:shape:steps:alerts:isRealtime:isAdditionalService:isCancelled:)")));

/**
 * Index of the stop to present as current, or null once the leg is over. It moves on to the next
 * stop when more than half of the running time has passed, and stays while the vehicle waits.
 */
- (SharedKitInt * _Nullable)currentStopIndexAtNowMilliseconds:(int64_t)nowMilliseconds __attribute__((swift_name("currentStopIndexAt(nowMilliseconds:)")));

/** One part of a journey, without a change of vehicle. A full trip is also represented as a leg. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** One part of a journey, without a change of vehicle. A full trip is also represented as a leg. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (BOOL)isLastStopIndex:(int32_t)index __attribute__((swift_name("isLastStop(index:)")));
- (BOOL)isPenultimateStopIndex:(int32_t)index __attribute__((swift_name("isPenultimateStop(index:)")));

/** Snaps a position to this leg's shape. */
- (SharedKitSnappedPosition *)snapPosition:(SharedKitGeoPoint *)position __attribute__((swift_name("snap(position:)")));

/** The call at [index], or null when there is none. */
- (SharedKitStopCall * _Nullable)stopAtIndex:(int32_t)index __attribute__((swift_name("stopAt(index:)")));

/** One part of a journey, without a change of vehicle. A full trip is also represented as a leg. */
- (NSString *)description __attribute__((swift_name("description()")));

/**
 * Cuts this full trip to the part that [section] covers, for refreshing a journey's leg.
 * Platforms may have changed. Null when the trip no longer calls at one of the two stops.
 */
- (SharedKitLeg * _Nullable)trimmedToSection:(SharedKitLeg *)section __attribute__((swift_name("trimmedTo(section:)")));

/** Where the vehicle should be according to the times, or null when there is no shape. */
- (SharedKitGeoPoint * _Nullable)vehiclePositionAtNowMilliseconds:(int64_t)nowMilliseconds __attribute__((swift_name("vehiclePositionAt(nowMilliseconds:)")));
@property (readonly) NSString * _Nullable agencyName __attribute__((swift_name("agencyName")));
@property (readonly) NSArray<SharedKitServiceAlert *> *alerts __attribute__((swift_name("alerts")));
@property (readonly) SharedKitStopCall *destination __attribute__((swift_name("destination")));
@property (readonly) SharedKitDouble * _Nullable distanceMetres __attribute__((swift_name("distanceMetres")));
@property (readonly) int64_t durationSeconds __attribute__((swift_name("durationSeconds")));
@property (readonly) SharedKitZonedTime *end __attribute__((swift_name("end")));
@property (readonly) NSString * _Nullable headsign __attribute__((swift_name("headsign")));
@property (readonly) NSArray<SharedKitStopCall *> *intermediateStops __attribute__((swift_name("intermediateStops")));
@property (readonly) BOOL isAdditionalService __attribute__((swift_name("isAdditionalService")));
@property (readonly) BOOL isCancelled __attribute__((swift_name("isCancelled")));
@property (readonly) BOOL isRealtime __attribute__((swift_name("isRealtime")));
@property (readonly) BOOL isTransit __attribute__((swift_name("isTransit")));
@property (readonly) SharedKitLegKind *kind __attribute__((swift_name("kind")));
@property (readonly) int32_t lastStopIndex __attribute__((swift_name("lastStopIndex")));
@property (readonly) SharedKitLineInfo * _Nullable line __attribute__((swift_name("line")));
@property (readonly) SharedKitStopCall *origin __attribute__((swift_name("origin")));
@property (readonly) SharedKitZonedTime *scheduledEnd __attribute__((swift_name("scheduledEnd")));
@property (readonly) SharedKitZonedTime *scheduledStart __attribute__((swift_name("scheduledStart")));
@property (readonly) NSArray<SharedKitGeoPoint *> *shape __attribute__((swift_name("shape")));
@property (readonly) SharedKitZonedTime *start __attribute__((swift_name("start")));
@property (readonly) NSArray<SharedKitWalkStep *> *steps __attribute__((swift_name("steps")));

/** All calls in order, from the origin to the destination. Stop indices refer to this list. */
@property (readonly) NSArray<SharedKitStopCall *> *stops __attribute__((swift_name("stops")));
@property (readonly) NSString * _Nullable tripId __attribute__((swift_name("tripId")));
@end


/** One part of a journey, without a change of vehicle. A full trip is also represented as a leg. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Leg.Companion")))
@interface SharedKitLegCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** One part of a journey, without a change of vehicle. A full trip is also represented as a leg. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitLegCompanion *shared __attribute__((swift_name("shared")));

/** One part of a journey, without a change of vehicle. A full trip is also represented as a leg. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/** How a leg is travelled. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LegKind")))
@interface SharedKitLegKind : SharedKitKotlinEnum<SharedKitLegKind *>
+ (instancetype)alloc __attribute__((unavailable));

/** How a leg is travelled. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitLegKind *walk __attribute__((swift_name("walk")));
@property (class, readonly) SharedKitLegKind *bicycle __attribute__((swift_name("bicycle")));
@property (class, readonly) SharedKitLegKind *car __attribute__((swift_name("car")));
@property (class, readonly) SharedKitLegKind *transit __attribute__((swift_name("transit")));
+ (SharedKitKotlinArray<SharedKitLegKind *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitLegKind *> *entries __attribute__((swift_name("entries")));
@end


/**
 * Where a position falls on a path. [position] is null when it is too far away.
 * [isAtEnd] means that the path has been walked or ridden to its last point.
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SnappedPosition")))
@interface SharedKitSnappedPosition : SharedKitBase
- (instancetype)initWithPosition:(SharedKitGeoPoint * _Nullable)position isAtEnd:(BOOL)isAtEnd __attribute__((swift_name("init(position:isAtEnd:)"))) __attribute__((objc_designated_initializer));
- (SharedKitSnappedPosition *)doCopyPosition:(SharedKitGeoPoint * _Nullable)position isAtEnd:(BOOL)isAtEnd __attribute__((swift_name("doCopy(position:isAtEnd:)")));

/**
 * Where a position falls on a path. [position] is null when it is too far away.
 * [isAtEnd] means that the path has been walked or ridden to its last point.
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * Where a position falls on a path. [position] is null when it is too far away.
 * [isAtEnd] means that the path has been walked or ridden to its last point.
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * Where a position falls on a path. [position] is null when it is too far away.
 * [isAtEnd] means that the path has been walked or ridden to its last point.
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) BOOL isAtEnd __attribute__((swift_name("isAtEnd")));
@property (readonly) SharedKitGeoPoint * _Nullable position __attribute__((swift_name("position")));
@end


/** What to do in a walking step. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("StepDirection")))
@interface SharedKitStepDirection : SharedKitKotlinEnum<SharedKitStepDirection *>
+ (instancetype)alloc __attribute__((unavailable));

/** What to do in a walking step. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitStepDirection *depart __attribute__((swift_name("depart")));
@property (class, readonly) SharedKitStepDirection *hardLeft __attribute__((swift_name("hardLeft")));
@property (class, readonly) SharedKitStepDirection *left __attribute__((swift_name("left")));
@property (class, readonly) SharedKitStepDirection *slightlyLeft __attribute__((swift_name("slightlyLeft")));
@property (class, readonly) SharedKitStepDirection *continue_ __attribute__((swift_name("continue_")));
@property (class, readonly) SharedKitStepDirection *slightlyRight __attribute__((swift_name("slightlyRight")));
@property (class, readonly) SharedKitStepDirection *right __attribute__((swift_name("right")));
@property (class, readonly) SharedKitStepDirection *hardRight __attribute__((swift_name("hardRight")));
@property (class, readonly) SharedKitStepDirection *circleClockwise __attribute__((swift_name("circleClockwise")));
@property (class, readonly) SharedKitStepDirection *circleCounterclockwise __attribute__((swift_name("circleCounterclockwise")));
@property (class, readonly) SharedKitStepDirection *stairs __attribute__((swift_name("stairs")));
@property (class, readonly) SharedKitStepDirection *elevator __attribute__((swift_name("elevator")));
@property (class, readonly) SharedKitStepDirection *uturnLeft __attribute__((swift_name("uturnLeft")));
@property (class, readonly) SharedKitStepDirection *uturnRight __attribute__((swift_name("uturnRight")));
+ (SharedKitKotlinArray<SharedKitStepDirection *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitStepDirection *> *entries __attribute__((swift_name("entries")));
@end


/** One instruction of a walk. Levels can be fractional, such as 0.5 for a mezzanine.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("WalkStep")))
@interface SharedKitWalkStep : SharedKitBase
- (instancetype)initWithDirection:(SharedKitStepDirection *)direction distanceMetres:(double)distanceMetres streetName:(NSString *)streetName fromLevel:(double)fromLevel toLevel:(double)toLevel shape:(NSArray<SharedKitGeoPoint *> *)shape __attribute__((swift_name("init(direction:distanceMetres:streetName:fromLevel:toLevel:shape:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitWalkStepCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitWalkStep *)doCopyDirection:(SharedKitStepDirection *)direction distanceMetres:(double)distanceMetres streetName:(NSString *)streetName fromLevel:(double)fromLevel toLevel:(double)toLevel shape:(NSArray<SharedKitGeoPoint *> *)shape __attribute__((swift_name("doCopy(direction:distanceMetres:streetName:fromLevel:toLevel:shape:)")));

/** One instruction of a walk. Levels can be fractional, such as 0.5 for a mezzanine. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** One instruction of a walk. Levels can be fractional, such as 0.5 for a mezzanine. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * The instruction, naming the street of [nextStep] when it differs from this one's.
 * Arguments: distance, name of the next street, number of levels.
 */
- (SharedKitLocalisedText *)instructionNextStep:(SharedKitWalkStep * _Nullable)nextStep __attribute__((swift_name("instruction(nextStep:)")));

/** Snaps a position to this step's shape. */
- (SharedKitSnappedPosition *)snapPosition:(SharedKitGeoPoint *)position __attribute__((swift_name("snap(position:)")));

/** One instruction of a walk. Levels can be fractional, such as 0.5 for a mezzanine. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitStepDirection *direction __attribute__((swift_name("direction")));
@property (readonly) double distanceMetres __attribute__((swift_name("distanceMetres")));
@property (readonly) double fromLevel __attribute__((swift_name("fromLevel")));
@property (readonly) double levelChange __attribute__((swift_name("levelChange")));
@property (readonly) NSArray<SharedKitGeoPoint *> *shape __attribute__((swift_name("shape")));
@property (readonly) NSString *streetName __attribute__((swift_name("streetName")));
@property (readonly) double toLevel __attribute__((swift_name("toLevel")));
@end


/** One instruction of a walk. Levels can be fractional, such as 0.5 for a mezzanine. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("WalkStep.Companion")))
@interface SharedKitWalkStepCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** One instruction of a walk. Levels can be fractional, such as 0.5 for a mezzanine. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitWalkStepCompanion *shared __attribute__((swift_name("shared")));

/** One instruction of a walk. Levels can be fractional, such as 0.5 for a mezzanine. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/**
 * One direction of a line. The names are the ends of its longest variant.
 * [shapes] are pieces of the route for drawing on a map, in no particular order.
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LineDirection")))
@interface SharedKitLineDirection : SharedKitBase
- (instancetype)initWithOriginName:(NSString *)originName destinationName:(NSString *)destinationName graph:(SharedKitLineGraph *)graph shapes:(NSArray<NSArray<SharedKitGeoPoint *> *> *)shapes __attribute__((swift_name("init(originName:destinationName:graph:shapes:)"))) __attribute__((objc_designated_initializer));
- (SharedKitLineDirection *)doCopyOriginName:(NSString *)originName destinationName:(NSString *)destinationName graph:(SharedKitLineGraph *)graph shapes:(NSArray<NSArray<SharedKitGeoPoint *> *> *)shapes __attribute__((swift_name("doCopy(originName:destinationName:graph:shapes:)")));

/**
 * One direction of a line. The names are the ends of its longest variant.
 * [shapes] are pieces of the route for drawing on a map, in no particular order.
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * One direction of a line. The names are the ends of its longest variant.
 * [shapes] are pieces of the route for drawing on a map, in no particular order.
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * One direction of a line. The names are the ends of its longest variant.
 * [shapes] are pieces of the route for drawing on a map, in no particular order.
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *destinationName __attribute__((swift_name("destinationName")));
@property (readonly) SharedKitLineGraph *graph __attribute__((swift_name("graph")));
@property (readonly) NSString *originName __attribute__((swift_name("originName")));
@property (readonly) NSArray<NSArray<SharedKitGeoPoint *> *> *shapes __attribute__((swift_name("shapes")));
@end


/** Stops of a line joined where vehicles go from one to another. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LineGraph")))
@interface SharedKitLineGraph : SharedKitBase
- (instancetype)initWithNodes:(NSArray<SharedKitLineGraphNode *> *)nodes __attribute__((swift_name("init(nodes:)"))) __attribute__((objc_designated_initializer));
- (SharedKitLineGraph *)doCopyNodes:(NSArray<SharedKitLineGraphNode *> *)nodes __attribute__((swift_name("doCopy(nodes:)")));

/** Stops of a line joined where vehicles go from one to another. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Stops of a line joined where vehicles go from one to another. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Stops of a line joined where vehicles go from one to another. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t layerCount __attribute__((swift_name("layerCount")));
@property (readonly) NSArray<SharedKitLineGraphNode *> *nodes __attribute__((swift_name("nodes")));
@end


/**
 * A stop in a [LineGraph].
 *
 * @property next indices of the following stops in [LineGraph.nodes]
 * @property layer row in a layered drawing; every stop is below all stops that lead to it, except
 * where the line runs in a circle
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LineGraphNode")))
@interface SharedKitLineGraphNode : SharedKitBase
- (instancetype)initWithPlace:(SharedKitPlace *)place next:(NSArray<SharedKitInt *> *)next layer:(int32_t)layer __attribute__((swift_name("init(place:next:layer:)"))) __attribute__((objc_designated_initializer));
- (SharedKitLineGraphNode *)doCopyPlace:(SharedKitPlace *)place next:(NSArray<SharedKitInt *> *)next layer:(int32_t)layer __attribute__((swift_name("doCopy(place:next:layer:)")));

/**
 * A stop in a [LineGraph].
 *
 * @property next indices of the following stops in [LineGraph.nodes]
 * @property layer row in a layered drawing; every stop is below all stops that lead to it, except
 * where the line runs in a circle
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * A stop in a [LineGraph].
 *
 * @property next indices of the following stops in [LineGraph.nodes]
 * @property layer row in a layered drawing; every stop is below all stops that lead to it, except
 * where the line runs in a circle
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * A stop in a [LineGraph].
 *
 * @property next indices of the following stops in [LineGraph.nodes]
 * @property layer row in a layered drawing; every stop is below all stops that lead to it, except
 * where the line runs in a circle
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t layer __attribute__((swift_name("layer")));
@property (readonly) NSArray<SharedKitInt *> *next __attribute__((swift_name("next")));
@property (readonly) SharedKitPlace *place __attribute__((swift_name("place")));
@end


/** A line with one graph per direction, the longest first. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TransitLine")))
@interface SharedKitTransitLine : SharedKitBase
- (instancetype)initWithLine:(SharedKitLineInfo *)line directions:(NSArray<SharedKitLineDirection *> *)directions __attribute__((swift_name("init(line:directions:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitTransitLineCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitTransitLine *)doCopyLine:(SharedKitLineInfo *)line directions:(NSArray<SharedKitLineDirection *> *)directions __attribute__((swift_name("doCopy(line:directions:)")));

/** A line with one graph per direction, the longest first. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A line with one graph per direction, the longest first. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A line with one graph per direction, the longest first. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<SharedKitLineDirection *> *directions __attribute__((swift_name("directions")));
@property (readonly) SharedKitLineInfo *line __attribute__((swift_name("line")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TransitLine.Companion")))
@interface SharedKitTransitLineCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitTransitLineCompanion *shared __attribute__((swift_name("shared")));

/** A line known only from one trip. Needs no extra request but shows a single variant. */
- (SharedKitTransitLine * _Nullable)fromTripTrip:(SharedKitLeg *)trip __attribute__((swift_name("fromTrip(trip:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("AlertCause")))
@interface SharedKitAlertCause : SharedKitKotlinEnum<SharedKitAlertCause *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitAlertCause *unknown __attribute__((swift_name("unknown")));
@property (class, readonly) SharedKitAlertCause *other __attribute__((swift_name("other")));
@property (class, readonly) SharedKitAlertCause *technicalProblem __attribute__((swift_name("technicalProblem")));
@property (class, readonly) SharedKitAlertCause *strike __attribute__((swift_name("strike")));
@property (class, readonly) SharedKitAlertCause *demonstration __attribute__((swift_name("demonstration")));
@property (class, readonly) SharedKitAlertCause *accident __attribute__((swift_name("accident")));
@property (class, readonly) SharedKitAlertCause *holiday __attribute__((swift_name("holiday")));
@property (class, readonly) SharedKitAlertCause *weather __attribute__((swift_name("weather")));
@property (class, readonly) SharedKitAlertCause *maintenance __attribute__((swift_name("maintenance")));
@property (class, readonly) SharedKitAlertCause *construction __attribute__((swift_name("construction")));
@property (class, readonly) SharedKitAlertCause *policeActivity __attribute__((swift_name("policeActivity")));
@property (class, readonly) SharedKitAlertCause *medicalEmergency __attribute__((swift_name("medicalEmergency")));
@property (class, readonly) SharedKitAlertCause *specialEvent __attribute__((swift_name("specialEvent")));
+ (SharedKitKotlinArray<SharedKitAlertCause *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitAlertCause *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("AlertEffect")))
@interface SharedKitAlertEffect : SharedKitKotlinEnum<SharedKitAlertEffect *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitAlertEffect *unknown __attribute__((swift_name("unknown")));
@property (class, readonly) SharedKitAlertEffect *other __attribute__((swift_name("other")));
@property (class, readonly) SharedKitAlertEffect *noService __attribute__((swift_name("noService")));
@property (class, readonly) SharedKitAlertEffect *reducedService __attribute__((swift_name("reducedService")));
@property (class, readonly) SharedKitAlertEffect *significantDelays __attribute__((swift_name("significantDelays")));
@property (class, readonly) SharedKitAlertEffect *detour __attribute__((swift_name("detour")));
@property (class, readonly) SharedKitAlertEffect *additionalService __attribute__((swift_name("additionalService")));
@property (class, readonly) SharedKitAlertEffect *modifiedService __attribute__((swift_name("modifiedService")));
@property (class, readonly) SharedKitAlertEffect *stopMoved __attribute__((swift_name("stopMoved")));
@property (class, readonly) SharedKitAlertEffect *none __attribute__((swift_name("none")));
@property (class, readonly) SharedKitAlertEffect *accessibilityIssue __attribute__((swift_name("accessibilityIssue")));
+ (SharedKitKotlinArray<SharedKitAlertEffect *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitAlertEffect *> *entries __attribute__((swift_name("entries")));
@end


/** Whether passengers may get on or off. [textKey] is null when there is nothing to say. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Boarding")))
@interface SharedKitBoarding : SharedKitKotlinEnum<SharedKitBoarding *>
+ (instancetype)alloc __attribute__((unavailable));

/** Whether passengers may get on or off. [textKey] is null when there is nothing to say. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitBoarding *unknown __attribute__((swift_name("unknown")));
@property (class, readonly) SharedKitBoarding *notPossible __attribute__((swift_name("notPossible")));
@property (class, readonly) SharedKitBoarding *boardingOnly __attribute__((swift_name("boardingOnly")));
@property (class, readonly) SharedKitBoarding *alightingOnly __attribute__((swift_name("alightingOnly")));
@property (class, readonly) SharedKitBoarding *possible __attribute__((swift_name("possible")));
+ (SharedKitKotlinArray<SharedKitBoarding *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitBoarding *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString * _Nullable textKey __attribute__((swift_name("textKey")));
@end


/** One row of a departure board. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Departure")))
@interface SharedKitDeparture : SharedKitBase
- (instancetype)initWithId:(NSString *)id tripId:(NSString *)tripId call:(SharedKitStopCall *)call line:(SharedKitLineInfo *)line headsign:(NSString *)headsign agencyName:(NSString *)agencyName destination:(SharedKitPlace *)destination isCancelled:(BOOL)isCancelled areBikesAllowed:(BOOL)areBikesAllowed isWheelchairAccessible:(BOOL)isWheelchairAccessible __attribute__((swift_name("init(id:tripId:call:line:headsign:agencyName:destination:isCancelled:areBikesAllowed:isWheelchairAccessible:)"))) __attribute__((objc_designated_initializer));
- (SharedKitDeparture *)doCopyId:(NSString *)id tripId:(NSString *)tripId call:(SharedKitStopCall *)call line:(SharedKitLineInfo *)line headsign:(NSString *)headsign agencyName:(NSString *)agencyName destination:(SharedKitPlace *)destination isCancelled:(BOOL)isCancelled areBikesAllowed:(BOOL)areBikesAllowed isWheelchairAccessible:(BOOL)isWheelchairAccessible __attribute__((swift_name("doCopy(id:tripId:call:line:headsign:agencyName:destination:isCancelled:areBikesAllowed:isWheelchairAccessible:)")));

/** One row of a departure board. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** One row of a departure board. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** One row of a departure board. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *agencyName __attribute__((swift_name("agencyName")));
@property (readonly) BOOL areBikesAllowed __attribute__((swift_name("areBikesAllowed")));
@property (readonly) SharedKitStopCall *call __attribute__((swift_name("call")));
@property (readonly) SharedKitPlace *destination __attribute__((swift_name("destination")));
@property (readonly) NSString *headsign __attribute__((swift_name("headsign")));
@property (readonly) NSString *id __attribute__((swift_name("id")));
@property (readonly) BOOL isCancelled __attribute__((swift_name("isCancelled")));

/** Whether the trip ends here, so nobody can board. */
@property (readonly) BOOL isTerminusArrival __attribute__((swift_name("isTerminusArrival")));
@property (readonly) BOOL isWheelchairAccessible __attribute__((swift_name("isWheelchairAccessible")));
@property (readonly) SharedKitLineInfo *line __attribute__((swift_name("line")));

/**
 * What platform filters compare: the number of the platform, or the ID of the stop when the
 * timetable has no numbers, as each side of a street is a stop of its own.
 */
@property (readonly) NSString *platformKey __attribute__((swift_name("platformKey")));
@property (readonly) SharedKitZonedTime *scheduledTime __attribute__((swift_name("scheduledTime")));

/** Departure, or arrival for a vehicle that ends its trip here. */
@property (readonly) SharedKitZonedTime *time __attribute__((swift_name("time")));
@property (readonly) NSString *tripId __attribute__((swift_name("tripId")));
@end


/** Departures from [stop], with cursors for fetching the neighbouring pages. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DepartureBoard")))
@interface SharedKitDepartureBoard : SharedKitBase
- (instancetype)initWithStop:(SharedKitPlace * _Nullable)stop departures:(NSArray<SharedKitDeparture *> *)departures previousPageCursor:(NSString * _Nullable)previousPageCursor nextPageCursor:(NSString * _Nullable)nextPageCursor __attribute__((swift_name("init(stop:departures:previousPageCursor:nextPageCursor:)"))) __attribute__((objc_designated_initializer));
- (SharedKitDepartureBoard *)doCopyStop:(SharedKitPlace * _Nullable)stop departures:(NSArray<SharedKitDeparture *> *)departures previousPageCursor:(NSString * _Nullable)previousPageCursor nextPageCursor:(NSString * _Nullable)nextPageCursor __attribute__((swift_name("doCopy(stop:departures:previousPageCursor:nextPageCursor:)")));

/** Departures from [stop], with cursors for fetching the neighbouring pages. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Departures from [stop], with cursors for fetching the neighbouring pages. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Departures from [stop], with cursors for fetching the neighbouring pages. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<SharedKitDeparture *> *departures __attribute__((swift_name("departures")));
@property (readonly) NSString * _Nullable nextPageCursor __attribute__((swift_name("nextPageCursor")));
@property (readonly) NSString * _Nullable previousPageCursor __attribute__((swift_name("previousPageCursor")));
@property (readonly) SharedKitPlace * _Nullable stop __attribute__((swift_name("stop")));
@end


/** A box on the map; [west] is greater than [east] when it crosses the 180th meridian. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GeoArea")))
@interface SharedKitGeoArea : SharedKitBase
- (instancetype)initWithSouth:(double)south west:(double)west north:(double)north east:(double)east __attribute__((swift_name("init(south:west:north:east:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitGeoAreaCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitGeoArea *)doCopySouth:(double)south west:(double)west north:(double)north east:(double)east __attribute__((swift_name("doCopy(south:west:north:east:)")));

/** A box on the map; [west] is greater than [east] when it crosses the 180th meridian. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A box on the map; [west] is greater than [east] when it crosses the 180th meridian. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A copy at most [maximumHeightMetres] high with the same centre and proportions. */
- (SharedKitGeoArea *)limitedToMaximumHeightMetres:(double)maximumHeightMetres __attribute__((swift_name("limitedTo(maximumHeightMetres:)")));

/** A box on the map; [west] is greater than [east] when it crosses the 180th meridian. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) double east __attribute__((swift_name("east")));
@property (readonly) double north __attribute__((swift_name("north")));
@property (readonly) double south __attribute__((swift_name("south")));
@property (readonly) double west __attribute__((swift_name("west")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GeoArea.Companion")))
@interface SharedKitGeoAreaCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitGeoAreaCompanion *shared __attribute__((swift_name("shared")));

/** The smallest box containing the circle of [radiusMetres] around [centre]. */
- (SharedKitGeoArea *)aroundCentre:(SharedKitGeoPoint *)centre radiusMetres:(double)radiusMetres __attribute__((swift_name("around(centre:radiusMetres:)")));
@end


/** A WGS 84 coordinate in degrees.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GeoPoint")))
@interface SharedKitGeoPoint : SharedKitBase
- (instancetype)initWithLatitude:(double)latitude longitude:(double)longitude __attribute__((swift_name("init(latitude:longitude:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitGeoPointCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitGeoPoint *)doCopyLatitude:(double)latitude longitude:(double)longitude __attribute__((swift_name("doCopy(latitude:longitude:)")));

/** Great-circle distance in metres. */
- (double)distanceToOther:(SharedKitGeoPoint *)other __attribute__((swift_name("distanceTo(other:)")));

/** A WGS 84 coordinate in degrees. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A WGS 84 coordinate in degrees. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A WGS 84 coordinate in degrees. */
- (NSString *)description __attribute__((swift_name("description()")));

/** Whether both coordinates are finite and within range. */
@property (readonly) BOOL isValid __attribute__((swift_name("isValid")));
@property (readonly) double latitude __attribute__((swift_name("latitude")));
@property (readonly) double longitude __attribute__((swift_name("longitude")));
@end


/** A WGS 84 coordinate in degrees. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GeoPoint.Companion")))
@interface SharedKitGeoPointCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** A WGS 84 coordinate in degrees. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitGeoPointCompanion *shared __attribute__((swift_name("shared")));

/** A WGS 84 coordinate in degrees. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/** A line as shown on a chip. [name] can carry a trip number, [shortName] never does.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LineInfo")))
@interface SharedKitLineInfo : SharedKitBase
- (instancetype)initWithRouteId:(NSString * _Nullable)routeId name:(NSString *)name shortName:(NSString *)shortName type:(SharedKitLineType *)type colour:(SharedKitRgbColour *)colour __attribute__((swift_name("init(routeId:name:shortName:type:colour:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitLineInfoCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitLineInfo *)doCopyRouteId:(NSString * _Nullable)routeId name:(NSString *)name shortName:(NSString *)shortName type:(SharedKitLineType *)type colour:(SharedKitRgbColour *)colour __attribute__((swift_name("doCopy(routeId:name:shortName:type:colour:)")));

/** A line as shown on a chip. [name] can carry a trip number, [shortName] never does. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A line as shown on a chip. [name] can carry a trip number, [shortName] never does. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A line as shown on a chip. [name] can carry a trip number, [shortName] never does. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitRgbColour *colour __attribute__((swift_name("colour")));
@property (readonly) NSString *name __attribute__((swift_name("name")));
@property (readonly) NSString * _Nullable routeId __attribute__((swift_name("routeId")));
@property (readonly) NSString *shortName __attribute__((swift_name("shortName")));
@property (readonly) SharedKitRgbColour *textColour __attribute__((swift_name("textColour")));
@property (readonly) SharedKitLineType *type __attribute__((swift_name("type")));
@end


/** A line as shown on a chip. [name] can carry a trip number, [shortName] never does. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LineInfo.Companion")))
@interface SharedKitLineInfoCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** A line as shown on a chip. [name] can carry a trip number, [shortName] never does. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitLineInfoCompanion *shared __attribute__((swift_name("shared")));

/** A line as shown on a chip. [name] can carry a trip number, [shortName] never does. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/**
 * The kind of vehicle serving a line, following the extended GTFS route types.
 * [iconName] is the base name of the matching drawable in the Android app.
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LineType")))
@interface SharedKitLineType : SharedKitKotlinEnum<SharedKitLineType *>
+ (instancetype)alloc __attribute__((unavailable));

/**
 * The kind of vehicle serving a line, following the extended GTFS route types.
 * [iconName] is the base name of the matching drawable in the Android app.
 */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly, getter=companion) SharedKitLineTypeCompanion *companion __attribute__((swift_name("companion")));
@property (class, readonly) SharedKitLineType *walk __attribute__((swift_name("walk")));
@property (class, readonly) SharedKitLineType *metroUnderground __attribute__((swift_name("metroUnderground")));
@property (class, readonly) SharedKitLineType *train __attribute__((swift_name("train")));
@property (class, readonly) SharedKitLineType *cableTram __attribute__((swift_name("cableTram")));
@property (class, readonly) SharedKitLineType *cableRail __attribute__((swift_name("cableRail")));
@property (class, readonly) SharedKitLineType *monorail __attribute__((swift_name("monorail")));
@property (class, readonly) SharedKitLineType *trainRapid __attribute__((swift_name("trainRapid")));
@property (class, readonly) SharedKitLineType *trainDistance __attribute__((swift_name("trainDistance")));
@property (class, readonly) SharedKitLineType *trainInterregio __attribute__((swift_name("trainInterregio")));
@property (class, readonly) SharedKitLineType *trainCarTransport __attribute__((swift_name("trainCarTransport")));
@property (class, readonly) SharedKitLineType *trainSleeper __attribute__((swift_name("trainSleeper")));
@property (class, readonly) SharedKitLineType *trainRegio __attribute__((swift_name("trainRegio")));
@property (class, readonly) SharedKitLineType *trainTourist __attribute__((swift_name("trainTourist")));
@property (class, readonly) SharedKitLineType *trainShuttle __attribute__((swift_name("trainShuttle")));
@property (class, readonly) SharedKitLineType *trainSuburban __attribute__((swift_name("trainSuburban")));
@property (class, readonly) SharedKitLineType *trainReplacement __attribute__((swift_name("trainReplacement")));
@property (class, readonly) SharedKitLineType *trainSpecial __attribute__((swift_name("trainSpecial")));
@property (class, readonly) SharedKitLineType *trainLorryTransport __attribute__((swift_name("trainLorryTransport")));
@property (class, readonly) SharedKitLineType *trainAll __attribute__((swift_name("trainAll")));
@property (class, readonly) SharedKitLineType *trainCrossCountry __attribute__((swift_name("trainCrossCountry")));
@property (class, readonly) SharedKitLineType *trainVehicleTransport __attribute__((swift_name("trainVehicleTransport")));
@property (class, readonly) SharedKitLineType *trainRack __attribute__((swift_name("trainRack")));
@property (class, readonly) SharedKitLineType *trainAdditional __attribute__((swift_name("trainAdditional")));
@property (class, readonly) SharedKitLineType *coach __attribute__((swift_name("coach")));
@property (class, readonly) SharedKitLineType *coachCrossCountry __attribute__((swift_name("coachCrossCountry")));
@property (class, readonly) SharedKitLineType *coachInterregio __attribute__((swift_name("coachInterregio")));
@property (class, readonly) SharedKitLineType *coachShuttle __attribute__((swift_name("coachShuttle")));
@property (class, readonly) SharedKitLineType *coachRegio __attribute__((swift_name("coachRegio")));
@property (class, readonly) SharedKitLineType *coachSpecial __attribute__((swift_name("coachSpecial")));
@property (class, readonly) SharedKitLineType *coachSightseeing __attribute__((swift_name("coachSightseeing")));
@property (class, readonly) SharedKitLineType *coachTourist __attribute__((swift_name("coachTourist")));
@property (class, readonly) SharedKitLineType *coachCommuter __attribute__((swift_name("coachCommuter")));
@property (class, readonly) SharedKitLineType *coachAll __attribute__((swift_name("coachAll")));
@property (class, readonly) SharedKitLineType *urban __attribute__((swift_name("urban")));
@property (class, readonly) SharedKitLineType *urbanMetro __attribute__((swift_name("urbanMetro")));
@property (class, readonly) SharedKitLineType *urbanUnderground __attribute__((swift_name("urbanUnderground")));
@property (class, readonly) SharedKitLineType *urbanRail __attribute__((swift_name("urbanRail")));
@property (class, readonly) SharedKitLineType *urbanAll __attribute__((swift_name("urbanAll")));
@property (class, readonly) SharedKitLineType *urbanMonorail __attribute__((swift_name("urbanMonorail")));
@property (class, readonly) SharedKitLineType *bus __attribute__((swift_name("bus")));
@property (class, readonly) SharedKitLineType *busRegio __attribute__((swift_name("busRegio")));
@property (class, readonly) SharedKitLineType *busRapid __attribute__((swift_name("busRapid")));
@property (class, readonly) SharedKitLineType *busStopping __attribute__((swift_name("busStopping")));
@property (class, readonly) SharedKitLineType *busLocal __attribute__((swift_name("busLocal")));
@property (class, readonly) SharedKitLineType *busNight __attribute__((swift_name("busNight")));
@property (class, readonly) SharedKitLineType *busPost __attribute__((swift_name("busPost")));
@property (class, readonly) SharedKitLineType *busSpecialNeeds __attribute__((swift_name("busSpecialNeeds")));
@property (class, readonly) SharedKitLineType *busMobility __attribute__((swift_name("busMobility")));
@property (class, readonly) SharedKitLineType *busMobilityRegistered __attribute__((swift_name("busMobilityRegistered")));
@property (class, readonly) SharedKitLineType *busSightseeing __attribute__((swift_name("busSightseeing")));
@property (class, readonly) SharedKitLineType *busShuttle __attribute__((swift_name("busShuttle")));
@property (class, readonly) SharedKitLineType *busSchool __attribute__((swift_name("busSchool")));
@property (class, readonly) SharedKitLineType *busSchoolPublicService __attribute__((swift_name("busSchoolPublicService")));
@property (class, readonly) SharedKitLineType *busRailReplacement __attribute__((swift_name("busRailReplacement")));
@property (class, readonly) SharedKitLineType *busDemand __attribute__((swift_name("busDemand")));
@property (class, readonly) SharedKitLineType *busAll __attribute__((swift_name("busAll")));
@property (class, readonly) SharedKitLineType *trolleybus __attribute__((swift_name("trolleybus")));
@property (class, readonly) SharedKitLineType *tram __attribute__((swift_name("tram")));
@property (class, readonly) SharedKitLineType *tramCity __attribute__((swift_name("tramCity")));
@property (class, readonly) SharedKitLineType *tramLocal __attribute__((swift_name("tramLocal")));
@property (class, readonly) SharedKitLineType *tramRegio __attribute__((swift_name("tramRegio")));
@property (class, readonly) SharedKitLineType *tramSightseeing __attribute__((swift_name("tramSightseeing")));
@property (class, readonly) SharedKitLineType *tramShuttle __attribute__((swift_name("tramShuttle")));
@property (class, readonly) SharedKitLineType *tramAll __attribute__((swift_name("tramAll")));
@property (class, readonly) SharedKitLineType *water __attribute__((swift_name("water")));
@property (class, readonly) SharedKitLineType *air __attribute__((swift_name("air")));
@property (class, readonly) SharedKitLineType *ferry __attribute__((swift_name("ferry")));
@property (class, readonly) SharedKitLineType *aerialLift __attribute__((swift_name("aerialLift")));
@property (class, readonly) SharedKitLineType *telecabin __attribute__((swift_name("telecabin")));
@property (class, readonly) SharedKitLineType *cableCar __attribute__((swift_name("cableCar")));
@property (class, readonly) SharedKitLineType *elevator __attribute__((swift_name("elevator")));
@property (class, readonly) SharedKitLineType *chairLift __attribute__((swift_name("chairLift")));
@property (class, readonly) SharedKitLineType *dragLift __attribute__((swift_name("dragLift")));
@property (class, readonly) SharedKitLineType *telecabinSmall __attribute__((swift_name("telecabinSmall")));
@property (class, readonly) SharedKitLineType *telecabinAll __attribute__((swift_name("telecabinAll")));
@property (class, readonly) SharedKitLineType *funicular __attribute__((swift_name("funicular")));
@property (class, readonly) SharedKitLineType *taxi __attribute__((swift_name("taxi")));
@property (class, readonly) SharedKitLineType *taxiCommunal __attribute__((swift_name("taxiCommunal")));
@property (class, readonly) SharedKitLineType *taxiWater __attribute__((swift_name("taxiWater")));
@property (class, readonly) SharedKitLineType *taxiRail __attribute__((swift_name("taxiRail")));
@property (class, readonly) SharedKitLineType *taxiBike __attribute__((swift_name("taxiBike")));
@property (class, readonly) SharedKitLineType *taxiLicensed __attribute__((swift_name("taxiLicensed")));
@property (class, readonly) SharedKitLineType *taxiPrivateHire __attribute__((swift_name("taxiPrivateHire")));
@property (class, readonly) SharedKitLineType *taxiAll __attribute__((swift_name("taxiAll")));
@property (class, readonly) SharedKitLineType *misc __attribute__((swift_name("misc")));
@property (class, readonly) SharedKitLineType *horseCarriage __attribute__((swift_name("horseCarriage")));
+ (SharedKitKotlinArray<SharedKitLineType *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitLineType *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *iconName __attribute__((swift_name("iconName")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LineType.Companion")))
@interface SharedKitLineTypeCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitLineTypeCompanion *shared __attribute__((swift_name("shared")));
@end


/** A stop with its distance from the user. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("NearbyStop")))
@interface SharedKitNearbyStop : SharedKitBase
- (instancetype)initWithPlace:(SharedKitPlace *)place distanceMetres:(double)distanceMetres __attribute__((swift_name("init(place:distanceMetres:)"))) __attribute__((objc_designated_initializer));
- (SharedKitNearbyStop *)doCopyPlace:(SharedKitPlace *)place distanceMetres:(double)distanceMetres __attribute__((swift_name("doCopy(place:distanceMetres:)")));

/** A stop with its distance from the user. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A stop with its distance from the user. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A stop with its distance from the user. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) double distanceMetres __attribute__((swift_name("distanceMetres")));
@property (readonly) SharedKitPlace *place __attribute__((swift_name("place")));
@end


/**
 * Anywhere a journey can start or end.
 *
 * [name] is empty for [PlaceKind.CURRENT_LOCATION], which the UI should call "here" in its language.
 * [areas] goes from the smallest administrative area to the country. [platform] is
 * known for some stops only. [details] tells places with the same name apart: a description by the
 * operator, or the street or district of a found place.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Place")))
@interface SharedKitPlace : SharedKitBase

/** For Swift, which does not see default arguments. */
- (instancetype)initWithKind:(SharedKitPlaceKind *)kind name:(NSString *)name areas:(NSArray<NSString *> *)areas position:(SharedKitGeoPoint *)position timeZoneId:(NSString *)timeZoneId stopId:(NSString * _Nullable)stopId parentStopId:(NSString * _Nullable)parentStopId stopCode:(NSString * _Nullable)stopCode level:(SharedKitDouble * _Nullable)level lineTypes:(NSArray<SharedKitLineType *> *)lineTypes __attribute__((swift_name("init(kind:name:areas:position:timeZoneId:stopId:parentStopId:stopCode:level:lineTypes:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithKind:(SharedKitPlaceKind *)kind name:(NSString *)name areas:(NSArray<NSString *> *)areas position:(SharedKitGeoPoint *)position timeZoneId:(NSString *)timeZoneId stopId:(NSString * _Nullable)stopId parentStopId:(NSString * _Nullable)parentStopId stopCode:(NSString * _Nullable)stopCode level:(SharedKitDouble * _Nullable)level lineTypes:(NSArray<SharedKitLineType *> *)lineTypes platform:(NSString * _Nullable)platform details:(NSString * _Nullable)details __attribute__((swift_name("init(kind:name:areas:position:timeZoneId:stopId:parentStopId:stopCode:level:lineTypes:platform:details:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitPlaceCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitPlace *)doCopyKind:(SharedKitPlaceKind *)kind name:(NSString *)name areas:(NSArray<NSString *> *)areas position:(SharedKitGeoPoint *)position timeZoneId:(NSString *)timeZoneId stopId:(NSString * _Nullable)stopId parentStopId:(NSString * _Nullable)parentStopId stopCode:(NSString * _Nullable)stopCode level:(SharedKitDouble * _Nullable)level lineTypes:(NSArray<SharedKitLineType *> *)lineTypes platform:(NSString * _Nullable)platform details:(NSString * _Nullable)details __attribute__((swift_name("doCopy(kind:name:areas:position:timeZoneId:stopId:parentStopId:stopCode:level:lineTypes:platform:details:)")));

/**
 * Anywhere a journey can start or end.
 *
 * [name] is empty for [PlaceKind.CURRENT_LOCATION], which the UI should call "here" in its language.
 * [areas] goes from the smallest administrative area to the country. [platform] is
 * known for some stops only. [details] tells places with the same name apart: a description by the
 * operator, or the street or district of a found place.
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * Anywhere a journey can start or end.
 *
 * [name] is empty for [PlaceKind.CURRENT_LOCATION], which the UI should call "here" in its language.
 * [areas] goes from the smallest administrative area to the country. [platform] is
 * known for some stops only. [details] tells places with the same name apart: a description by the
 * operator, or the street or district of a found place.
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * Anywhere a journey can start or end.
 *
 * [name] is empty for [PlaceKind.CURRENT_LOCATION], which the UI should call "here" in its language.
 * [areas] goes from the smallest administrative area to the country. [platform] is
 * known for some stops only. [details] tells places with the same name apart: a description by the
 * operator, or the street or district of a found place.
 */
- (NSString *)description __attribute__((swift_name("description()")));

/** [areas] ready to show under the name. */
@property (readonly) NSString *areaText __attribute__((swift_name("areaText")));
@property (readonly) NSArray<NSString *> *areas __attribute__((swift_name("areas")));
@property (readonly) NSString * _Nullable details __attribute__((swift_name("details")));

/** Stable identity for lists: the stop ID, or the coordinates when it is not a stop. */
@property (readonly) NSString *id __attribute__((swift_name("id")));
@property (readonly) SharedKitPlaceKind *kind __attribute__((swift_name("kind")));
@property (readonly) SharedKitDouble * _Nullable level __attribute__((swift_name("level")));
@property (readonly) NSArray<SharedKitLineType *> *lineTypes __attribute__((swift_name("lineTypes")));
@property (readonly) NSString *name __attribute__((swift_name("name")));
@property (readonly) NSString * _Nullable parentStopId __attribute__((swift_name("parentStopId")));
@property (readonly) NSString * _Nullable platform __attribute__((swift_name("platform")));
@property (readonly) SharedKitGeoPoint *position __attribute__((swift_name("position")));
@property (readonly) NSString * _Nullable stopCode __attribute__((swift_name("stopCode")));
@property (readonly) NSString * _Nullable stopId __attribute__((swift_name("stopId")));
@property (readonly) NSString *timeZoneId __attribute__((swift_name("timeZoneId")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Place.Companion")))
@interface SharedKitPlaceCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitPlaceCompanion *shared __attribute__((swift_name("shared")));

/** A bare point on the map called [name], which can be a plus code. */
- (SharedKitPlace *)coordinateName:(NSString *)name position:(SharedKitGeoPoint *)position timeZoneId:(NSString *)timeZoneId __attribute__((swift_name("coordinate(name:position:timeZoneId:)")));

/** The user's position; [timeZoneId] is the device's zone. */
- (SharedKitPlace *)currentLocationPosition:(SharedKitGeoPoint *)position timeZoneId:(NSString *)timeZoneId __attribute__((swift_name("currentLocation(position:timeZoneId:)")));
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/** What a [Place] stands for. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PlaceKind")))
@interface SharedKitPlaceKind : SharedKitKotlinEnum<SharedKitPlaceKind *>
+ (instancetype)alloc __attribute__((unavailable));

/** What a [Place] stands for. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitPlaceKind *stop __attribute__((swift_name("stop")));
@property (class, readonly) SharedKitPlaceKind *address __attribute__((swift_name("address")));
@property (class, readonly) SharedKitPlaceKind *pointOfInterest __attribute__((swift_name("pointOfInterest")));
@property (class, readonly) SharedKitPlaceKind *coordinate __attribute__((swift_name("coordinate")));
@property (class, readonly) SharedKitPlaceKind *currentLocation __attribute__((swift_name("currentLocation")));
+ (SharedKitKotlinArray<SharedKitPlaceKind *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitPlaceKind *> *entries __attribute__((swift_name("entries")));
@end


/** Reads the encoded polyline format used for route shapes. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Polyline")))
@interface SharedKitPolyline : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** Reads the encoded polyline format used for route shapes. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)polyline __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitPolyline *shared __attribute__((swift_name("shared")));

/**
 * Decodes [encoded], whose numbers are degrees multiplied by 10 to the power of [precision].
 * Malformed input yields the points read before the error.
 */
- (NSArray<SharedKitGeoPoint *> *)decodeEncoded:(NSString *)encoded precision:(int32_t)precision __attribute__((swift_name("decode(encoded:precision:)")));
@end


/** An opaque sRGB colour with components from 0 to 255.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("RgbColour")))
@interface SharedKitRgbColour : SharedKitBase
- (instancetype)initWithRed:(int32_t)red green:(int32_t)green blue:(int32_t)blue __attribute__((swift_name("init(red:green:blue:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitRgbColourCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitRgbColour *)doCopyRed:(int32_t)red green:(int32_t)green blue:(int32_t)blue __attribute__((swift_name("doCopy(red:green:blue:)")));

/** An opaque sRGB colour with components from 0 to 255. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** An opaque sRGB colour with components from 0 to 255. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** An opaque sRGB colour with components from 0 to 255. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t blue __attribute__((swift_name("blue")));

/** White or black, whichever contrasts more with this colour according to WCAG. */
@property (readonly) SharedKitRgbColour *contrastingText __attribute__((swift_name("contrastingText")));
@property (readonly) int32_t green __attribute__((swift_name("green")));
@property (readonly) int32_t red __attribute__((swift_name("red")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("RgbColour.Companion")))
@interface SharedKitRgbColourCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitRgbColourCompanion *shared __attribute__((swift_name("shared")));

/** Reads `RRGGBB` with an optional `#`; null when [hex] is missing or malformed. */
- (SharedKitRgbColour * _Nullable)fromHexHex:(NSString * _Nullable)hex __attribute__((swift_name("fromHex(hex:)")));
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@property (readonly) SharedKitRgbColour *BLACK __attribute__((swift_name("BLACK")));
@property (readonly) SharedKitRgbColour *WHITE __attribute__((swift_name("WHITE")));
@end


/** A notice published by the operator, in the operator's language.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ServiceAlert")))
@interface SharedKitServiceAlert : SharedKitBase
- (instancetype)initWithHeader:(NSString *)header details:(NSString *)details url:(NSString * _Nullable)url cause:(SharedKitAlertCause *)cause effect:(SharedKitAlertEffect *)effect __attribute__((swift_name("init(header:details:url:cause:effect:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitServiceAlertCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitServiceAlert *)doCopyHeader:(NSString *)header details:(NSString *)details url:(NSString * _Nullable)url cause:(SharedKitAlertCause *)cause effect:(SharedKitAlertEffect *)effect __attribute__((swift_name("doCopy(header:details:url:cause:effect:)")));

/** A notice published by the operator, in the operator's language. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A notice published by the operator, in the operator's language. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A notice published by the operator, in the operator's language. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitAlertCause *cause __attribute__((swift_name("cause")));
@property (readonly) NSString *details __attribute__((swift_name("details")));
@property (readonly) SharedKitAlertEffect *effect __attribute__((swift_name("effect")));
@property (readonly) NSString *header __attribute__((swift_name("header")));
@property (readonly) NSString * _Nullable url __attribute__((swift_name("url")));
@end


/** A notice published by the operator, in the operator's language. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ServiceAlert.Companion")))
@interface SharedKitServiceAlertCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** A notice published by the operator, in the operator's language. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitServiceAlertCompanion *shared __attribute__((swift_name("shared")));

/** A notice published by the operator, in the operator's language. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/** A vehicle calling at a stop, or simply being at a place at the ends of a walk.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("StopCall")))
@interface SharedKitStopCall : SharedKitBase
- (instancetype)initWithPlace:(SharedKitPlace *)place arrival:(SharedKitZonedTime * _Nullable)arrival scheduledArrival:(SharedKitZonedTime * _Nullable)scheduledArrival departure:(SharedKitZonedTime * _Nullable)departure scheduledDeparture:(SharedKitZonedTime * _Nullable)scheduledDeparture platform:(NSString * _Nullable)platform scheduledPlatform:(NSString * _Nullable)scheduledPlatform boarding:(SharedKitBoarding *)boarding isRealtime:(BOOL)isRealtime isCancelled:(BOOL)isCancelled alerts:(NSArray<SharedKitServiceAlert *> *)alerts __attribute__((swift_name("init(place:arrival:scheduledArrival:departure:scheduledDeparture:platform:scheduledPlatform:boarding:isRealtime:isCancelled:alerts:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitStopCallCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitStopCall *)doCopyPlace:(SharedKitPlace *)place arrival:(SharedKitZonedTime * _Nullable)arrival scheduledArrival:(SharedKitZonedTime * _Nullable)scheduledArrival departure:(SharedKitZonedTime * _Nullable)departure scheduledDeparture:(SharedKitZonedTime * _Nullable)scheduledDeparture platform:(NSString * _Nullable)platform scheduledPlatform:(NSString * _Nullable)scheduledPlatform boarding:(SharedKitBoarding *)boarding isRealtime:(BOOL)isRealtime isCancelled:(BOOL)isCancelled alerts:(NSArray<SharedKitServiceAlert *> *)alerts __attribute__((swift_name("doCopy(place:arrival:scheduledArrival:departure:scheduledDeparture:platform:scheduledPlatform:boarding:isRealtime:isCancelled:alerts:)")));

/** A vehicle calling at a stop, or simply being at a place at the ends of a walk. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A vehicle calling at a stop, or simply being at a place at the ends of a walk. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A vehicle calling at a stop, or simply being at a place at the ends of a walk. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<SharedKitServiceAlert *> *alerts __attribute__((swift_name("alerts")));
@property (readonly) SharedKitZonedTime * _Nullable arrival __attribute__((swift_name("arrival")));
@property (readonly) SharedKitBoarding *boarding __attribute__((swift_name("boarding")));
@property (readonly) SharedKitZonedTime * _Nullable departure __attribute__((swift_name("departure")));
@property (readonly) BOOL isCancelled __attribute__((swift_name("isCancelled")));
@property (readonly) BOOL isPlatformChanged __attribute__((swift_name("isPlatformChanged")));
@property (readonly) BOOL isRealtime __attribute__((swift_name("isRealtime")));
@property (readonly) SharedKitPlace *place __attribute__((swift_name("place")));
@property (readonly) NSString * _Nullable platform __attribute__((swift_name("platform")));
@property (readonly) SharedKitZonedTime * _Nullable scheduledArrival __attribute__((swift_name("scheduledArrival")));
@property (readonly) SharedKitZonedTime * _Nullable scheduledDeparture __attribute__((swift_name("scheduledDeparture")));
@property (readonly) NSString * _Nullable scheduledPlatform __attribute__((swift_name("scheduledPlatform")));
@end


/** A vehicle calling at a stop, or simply being at a place at the ends of a walk. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("StopCall.Companion")))
@interface SharedKitStopCallCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** A vehicle calling at a stop, or simply being at a place at the ends of a walk. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitStopCallCompanion *shared __attribute__((swift_name("shared")));

/** A vehicle calling at a stop, or simply being at a place at the ends of a walk. */
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/** The colour of a stop's marker, derived from its name so that it is the same on every device. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("StopColours")))
@interface SharedKitStopColours : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** The colour of a stop's marker, derived from its name so that it is the same on every device. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)stopColours __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitStopColours *shared __attribute__((swift_name("shared")));
- (SharedKitRgbColour *)colourStopName:(NSString *)stopName isDark:(BOOL)isDark __attribute__((swift_name("colour(stopName:isDark:)")));
@end


/** A moment together with the time zone in which it should be shown.
 *
 * @note annotations
 *   kotlinx.serialization.Serializable
*/
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ZonedTime")))
@interface SharedKitZonedTime : SharedKitBase
- (instancetype)initWithEpochMilliseconds:(int64_t)epochMilliseconds timeZoneId:(NSString *)timeZoneId __attribute__((swift_name("init(epochMilliseconds:timeZoneId:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitZonedTimeCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitZonedTime *)doCopyEpochMilliseconds:(int64_t)epochMilliseconds timeZoneId:(NSString *)timeZoneId __attribute__((swift_name("doCopy(epochMilliseconds:timeZoneId:)")));

/** Calendar days from [other] to this, both read in this time's zone. Feeds the "+N d" mark. */
- (int32_t)daysSinceOther:(SharedKitZonedTime *)other __attribute__((swift_name("daysSince(other:)")));

/** A moment together with the time zone in which it should be shown. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A moment together with the time zone in which it should be shown. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** The same moment shown in another zone. */
- (SharedKitZonedTime *)inZoneTimeZoneId:(NSString *)timeZoneId __attribute__((swift_name("inZone(timeZoneId:)")));
- (BOOL)isSameDayAsOther:(SharedKitZonedTime *)other __attribute__((swift_name("isSameDayAs(other:)")));

/** Whole seconds until [other], negative when it is earlier. */
- (int64_t)secondsUntilOther:(SharedKitZonedTime *)other __attribute__((swift_name("secondsUntil(other:)")));

/** A moment together with the time zone in which it should be shown. */
- (NSString *)description __attribute__((swift_name("description()")));

/**
 * The same clock reading in another zone. Use it on the value of a date picker, which works in the
 * device's zone, before searching at a stop in a different one.
 */
- (SharedKitZonedTime *)withSameClockInTimeZoneId:(NSString *)timeZoneId __attribute__((swift_name("withSameClockIn(timeZoneId:)")));
@property (readonly) int32_t dayOfMonth __attribute__((swift_name("dayOfMonth")));
@property (readonly) int64_t epochMilliseconds __attribute__((swift_name("epochMilliseconds")));

/** Seconds since 1970, as `Date(timeIntervalSince1970:)` expects. */
@property (readonly) double epochSeconds __attribute__((swift_name("epochSeconds")));
@property (readonly) int32_t hour __attribute__((swift_name("hour")));
@property (readonly) int32_t minute __attribute__((swift_name("minute")));
@property (readonly) int32_t month __attribute__((swift_name("month")));
@property (readonly) int32_t second __attribute__((swift_name("second")));
@property (readonly) NSString *timeZoneId __attribute__((swift_name("timeZoneId")));
@property (readonly) int32_t year __attribute__((swift_name("year")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ZonedTime.Companion")))
@interface SharedKitZonedTimeCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitZonedTimeCompanion *shared __attribute__((swift_name("shared")));

/** A local date and time, or null when the numbers are not a valid date. */
- (SharedKitZonedTime * _Nullable)fromLocalYear:(int32_t)year month:(int32_t)month dayOfMonth:(int32_t)dayOfMonth hour:(int32_t)hour minute:(int32_t)minute timeZoneId:(NSString *)timeZoneId __attribute__((swift_name("fromLocal(year:month:dayOfMonth:hour:minute:timeZoneId:)")));
- (id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("serializer()")));
@end


/** Access to Kotlin exceptions from Swift, where they arrive wrapped in an `NSError`. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("BimbaErrors")))
@interface SharedKitBimbaErrors : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** Access to Kotlin exceptions from Swift, where they arrive wrapped in an `NSError`. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)bimbaErrors __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitBimbaErrors *shared __attribute__((swift_name("shared")));

/** The failure behind [error], or null when it did not come from this module. */
- (SharedKitBimbaException * _Nullable)fromError:(NSError *)error __attribute__((swift_name("from(error:)")));
@end

__attribute__((swift_name("KotlinThrowable")))
@interface SharedKitKotlinThrowable : SharedKitBase
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));

/**
 * @note annotations
 *   kotlin.experimental.ExperimentalNativeApi
*/
- (SharedKitKotlinArray<NSString *> *)getStackTrace __attribute__((swift_name("getStackTrace()")));
- (void)printStackTrace __attribute__((swift_name("printStackTrace()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitKotlinThrowable * _Nullable cause __attribute__((swift_name("cause")));
@property (readonly) NSString * _Nullable message __attribute__((swift_name("message")));
- (NSError *)asError __attribute__((swift_name("asError()")));
@end

__attribute__((swift_name("KotlinException")))
@interface SharedKitKotlinException : SharedKitKotlinThrowable
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));
@end


/**
 * The only failure, besides cancellation, that functions of this module throw.
 *
 * @property statusCode HTTP status, or 0 when there was no response
 * @property technicalMessage details for logs, not for the user
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("BimbaException")))
@interface SharedKitBimbaException : SharedKitKotlinException
- (instancetype)initWithKind:(SharedKitErrorKind *)kind statusCode:(int32_t)statusCode technicalMessage:(NSString *)technicalMessage cause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(kind:statusCode:technicalMessage:cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
+ (instancetype)new __attribute__((unavailable));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
- (instancetype)initWithCause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (readonly) SharedKitErrorKind *kind __attribute__((swift_name("kind")));
@property (readonly) int32_t statusCode __attribute__((swift_name("statusCode")));
@property (readonly) NSString *technicalMessage __attribute__((swift_name("technicalMessage")));
@end


/**
 * A request for a departure board.
 *
 * @property time the earliest departure; null means now
 * @property limit how many departures to ask for; the server may return more
 * @property isExactStop leaves out other platforms and nearby stops with a similar name
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.model.DepartureBoard]
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DeparturesRequest")))
@interface SharedKitDeparturesRequest : SharedKitBase
- (instancetype)initWithStopId:(NSString *)stopId time:(SharedKitZonedTime * _Nullable)time limit:(int32_t)limit isExactStop:(BOOL)isExactStop pageCursor:(NSString * _Nullable)pageCursor __attribute__((swift_name("init(stopId:time:limit:isExactStop:pageCursor:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitDeparturesRequestCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitDeparturesRequest *)doCopyStopId:(NSString *)stopId time:(SharedKitZonedTime * _Nullable)time limit:(int32_t)limit isExactStop:(BOOL)isExactStop pageCursor:(NSString * _Nullable)pageCursor __attribute__((swift_name("doCopy(stopId:time:limit:isExactStop:pageCursor:)")));

/**
 * A request for a departure board.
 *
 * @property time the earliest departure; null means now
 * @property limit how many departures to ask for; the server may return more
 * @property isExactStop leaves out other platforms and nearby stops with a similar name
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.model.DepartureBoard]
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * A request for a departure board.
 *
 * @property time the earliest departure; null means now
 * @property limit how many departures to ask for; the server may return more
 * @property isExactStop leaves out other platforms and nearby stops with a similar name
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.model.DepartureBoard]
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * A request for a departure board.
 *
 * @property time the earliest departure; null means now
 * @property limit how many departures to ask for; the server may return more
 * @property isExactStop leaves out other platforms and nearby stops with a similar name
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.model.DepartureBoard]
 */
- (NSString *)description __attribute__((swift_name("description()")));

/** The same board on another page. */
- (SharedKitDeparturesRequest *)withPageCursor:(NSString *)cursor __attribute__((swift_name("withPage(cursor:)")));
@property (readonly) BOOL isExactStop __attribute__((swift_name("isExactStop")));
@property (readonly) int32_t limit __attribute__((swift_name("limit")));
@property (readonly) NSString * _Nullable pageCursor __attribute__((swift_name("pageCursor")));
@property (readonly) NSString *stopId __attribute__((swift_name("stopId")));
@property (readonly) SharedKitZonedTime * _Nullable time __attribute__((swift_name("time")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DeparturesRequest.Companion")))
@interface SharedKitDeparturesRequestCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitDeparturesRequestCompanion *shared __attribute__((swift_name("shared")));

/** The next departures from the stop and its surroundings. */
- (SharedKitDeparturesRequest *)departingNowStopId:(NSString *)stopId __attribute__((swift_name("departingNow(stopId:)")));
@property (readonly) int32_t DEFAULT_LIMIT __attribute__((swift_name("DEFAULT_LIMIT")));
@end


/**
 * Why an operation failed. [messageKey] is the string to show, [iconName] the Android drawable.
 * [isReportable] marks failures that point to a bug in the app instead of the network or the user.
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ErrorKind")))
@interface SharedKitErrorKind : SharedKitKotlinEnum<SharedKitErrorKind *>
+ (instancetype)alloc __attribute__((unavailable));

/**
 * Why an operation failed. [messageKey] is the string to show, [iconName] the Android drawable.
 * [isReportable] marks failures that point to a bug in the app instead of the network or the user.
 */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitErrorKind *offline __attribute__((swift_name("offline")));
@property (class, readonly) SharedKitErrorKind *timeout __attribute__((swift_name("timeout")));
@property (class, readonly) SharedKitErrorKind *server __attribute__((swift_name("server")));
@property (class, readonly) SharedKitErrorKind *invalidServerAddress __attribute__((swift_name("invalidServerAddress")));
@property (class, readonly) SharedKitErrorKind *badRequest __attribute__((swift_name("badRequest")));
@property (class, readonly) SharedKitErrorKind *unauthorised __attribute__((swift_name("unauthorised")));
@property (class, readonly) SharedKitErrorKind *forbidden __attribute__((swift_name("forbidden")));
@property (class, readonly) SharedKitErrorKind *notFound __attribute__((swift_name("notFound")));
@property (class, readonly) SharedKitErrorKind *notAcceptable __attribute__((swift_name("notAcceptable")));
@property (class, readonly) SharedKitErrorKind *rateLimited __attribute__((swift_name("rateLimited")));
@property (class, readonly) SharedKitErrorKind *invalidResponse __attribute__((swift_name("invalidResponse")));
@property (class, readonly) SharedKitErrorKind *locationNeeded __attribute__((swift_name("locationNeeded")));
@property (class, readonly) SharedKitErrorKind *placeNotRecognised __attribute__((swift_name("placeNotRecognised")));
@property (class, readonly) SharedKitErrorKind *unknown __attribute__((swift_name("unknown")));
+ (SharedKitKotlinArray<SharedKitErrorKind *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitErrorKind *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *iconName __attribute__((swift_name("iconName")));
@property (readonly) BOOL isReportable __attribute__((swift_name("isReportable")));
@property (readonly) NSString *messageKey __attribute__((swift_name("messageKey")));
@end


/**
 * A search for journeys.
 *
 * @property time when to depart or arrive; null means now
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.journey.JourneyPage]
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("JourneyRequest")))
@interface SharedKitJourneyRequest : SharedKitBase
- (instancetype)initWithOrigin:(SharedKitPlace *)origin destination:(SharedKitPlace *)destination time:(SharedKitZonedTime * _Nullable)time departArrive:(SharedKitDepartArrive *)departArrive isWheelchairNeeded:(BOOL)isWheelchairNeeded isBicycleTaken:(BOOL)isBicycleTaken pageCursor:(NSString * _Nullable)pageCursor __attribute__((swift_name("init(origin:destination:time:departArrive:isWheelchairNeeded:isBicycleTaken:pageCursor:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitJourneyRequestCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitJourneyRequest *)doCopyOrigin:(SharedKitPlace *)origin destination:(SharedKitPlace *)destination time:(SharedKitZonedTime * _Nullable)time departArrive:(SharedKitDepartArrive *)departArrive isWheelchairNeeded:(BOOL)isWheelchairNeeded isBicycleTaken:(BOOL)isBicycleTaken pageCursor:(NSString * _Nullable)pageCursor __attribute__((swift_name("doCopy(origin:destination:time:departArrive:isWheelchairNeeded:isBicycleTaken:pageCursor:)")));

/**
 * A search for journeys.
 *
 * @property time when to depart or arrive; null means now
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.journey.JourneyPage]
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * A search for journeys.
 *
 * @property time when to depart or arrive; null means now
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.journey.JourneyPage]
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * A search for journeys.
 *
 * @property time when to depart or arrive; null means now
 * @property pageCursor cursor from an earlier [xyz.apiote.bimba.czwek.shared.journey.JourneyPage]
 */
- (NSString *)description __attribute__((swift_name("description()")));

/** The same search for another page. */
- (SharedKitJourneyRequest *)withPageCursor:(NSString *)cursor __attribute__((swift_name("withPage(cursor:)")));
@property (readonly) SharedKitDepartArrive *departArrive __attribute__((swift_name("departArrive")));
@property (readonly) SharedKitPlace *destination __attribute__((swift_name("destination")));
@property (readonly) BOOL isBicycleTaken __attribute__((swift_name("isBicycleTaken")));
@property (readonly) BOOL isWheelchairNeeded __attribute__((swift_name("isWheelchairNeeded")));
@property (readonly) SharedKitPlace *origin __attribute__((swift_name("origin")));
@property (readonly) NSString * _Nullable pageCursor __attribute__((swift_name("pageCursor")));
@property (readonly) SharedKitZonedTime * _Nullable time __attribute__((swift_name("time")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("JourneyRequest.Companion")))
@interface SharedKitJourneyRequestCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitJourneyRequestCompanion *shared __attribute__((swift_name("shared")));

/** Departing now, without special needs. */
- (SharedKitJourneyRequest *)departingNowOrigin:(SharedKitPlace *)origin destination:(SharedKitPlace *)destination __attribute__((swift_name("departingNow(origin:destination:)")));
@end


/**
 * How to talk to a MOTIS server.
 *
 * @property baseUrl address without a path, such as [DEFAULT_BASE_URL]
 * @property applicationId sent with [appVersion] as the User-Agent
 * @property languages preferred languages of names as BCP 47 tags, may be empty
 * @property timeZoneId zone for places whose zone the server does not know, normally the device's
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("MotisConfiguration")))
@interface SharedKitMotisConfiguration : SharedKitBase
- (instancetype)initWithBaseUrl:(NSString *)baseUrl applicationId:(NSString *)applicationId appVersion:(NSString *)appVersion languages:(NSArray<NSString *> *)languages timeZoneId:(NSString *)timeZoneId __attribute__((swift_name("init(baseUrl:applicationId:appVersion:languages:timeZoneId:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitMotisConfigurationCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitMotisConfiguration *)doCopyBaseUrl:(NSString *)baseUrl applicationId:(NSString *)applicationId appVersion:(NSString *)appVersion languages:(NSArray<NSString *> *)languages timeZoneId:(NSString *)timeZoneId __attribute__((swift_name("doCopy(baseUrl:applicationId:appVersion:languages:timeZoneId:)")));

/**
 * How to talk to a MOTIS server.
 *
 * @property baseUrl address without a path, such as [DEFAULT_BASE_URL]
 * @property applicationId sent with [appVersion] as the User-Agent
 * @property languages preferred languages of names as BCP 47 tags, may be empty
 * @property timeZoneId zone for places whose zone the server does not know, normally the device's
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * How to talk to a MOTIS server.
 *
 * @property baseUrl address without a path, such as [DEFAULT_BASE_URL]
 * @property applicationId sent with [appVersion] as the User-Agent
 * @property languages preferred languages of names as BCP 47 tags, may be empty
 * @property timeZoneId zone for places whose zone the server does not know, normally the device's
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * How to talk to a MOTIS server.
 *
 * @property baseUrl address without a path, such as [DEFAULT_BASE_URL]
 * @property applicationId sent with [appVersion] as the User-Agent
 * @property languages preferred languages of names as BCP 47 tags, may be empty
 * @property timeZoneId zone for places whose zone the server does not know, normally the device's
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *appVersion __attribute__((swift_name("appVersion")));
@property (readonly) NSString *applicationId __attribute__((swift_name("applicationId")));
@property (readonly) NSString *baseUrl __attribute__((swift_name("baseUrl")));
@property (readonly) NSArray<NSString *> *languages __attribute__((swift_name("languages")));
@property (readonly) NSString *timeZoneId __attribute__((swift_name("timeZoneId")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("MotisConfiguration.Companion")))
@interface SharedKitMotisConfigurationCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitMotisConfigurationCompanion *shared __attribute__((swift_name("shared")));
@property (readonly) NSString *DEFAULT_BASE_URL __attribute__((swift_name("DEFAULT_BASE_URL")));
@property (readonly) NSString *DEFAULT_CROWDSOURCING_ADDRESS __attribute__((swift_name("DEFAULT_CROWDSOURCING_ADDRESS")));
@end


/**
 * Timetable data from a MOTIS server. Create one per configuration and [close] it when replacing it.
 *
 * Functions may be called from any thread. They throw only [BimbaException] and, when cancelled,
 * [CancellationException].
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("MotisRepository")))
@interface SharedKitMotisRepository : SharedKitBase
- (instancetype)initWithConfiguration:(SharedKitMotisConfiguration *)configuration __attribute__((swift_name("init(configuration:)"))) __attribute__((objc_designated_initializer));

/** The closest address, or null when there is none, for example at sea.
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)addressAtPosition:(SharedKitGeoPoint *)position completionHandler:(void (^)(SharedKitPlace * _Nullable_result, NSError * _Nullable))completionHandler __attribute__((swift_name("addressAt(position:completionHandler:)")));

/** Releases connections. The repository cannot be used afterwards. */
- (void)close __attribute__((swift_name("close()")));

/**
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)departuresRequest:(SharedKitDeparturesRequest *)request completionHandler:(void (^)(SharedKitDepartureBoard * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("departures(request:completionHandler:)")));

/** Places called [text], best first, preferring those close to [near].
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)findPlacesText:(NSString *)text near:(SharedKitGeoPoint * _Nullable)near stopsOnly:(BOOL)stopsOnly completionHandler:(void (^)(NSArray<SharedKitPlace *> * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("findPlaces(text:near:stopsOnly:completionHandler:)")));

/**
 * All variants of the line [routeId] that serve [stop], for drawing its graph.
 *
 * This uses experimental MOTIS endpoints and downloads 1-3 MB, as the server cannot be asked for
 * a single line. Keep the result while the user looks at the line, but do not store it.
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)lineRouteId:(NSString *)routeId stop:(SharedKitPlace *)stop completionHandler:(void (^)(SharedKitTransitLine * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("line(routeId:stop:completionHandler:)")));

/**
 * A place for a point picked on the map, named with its plus code. The surrounding areas and the
 * time zone come from the closest address; without it, or without a connection, they are missing.
 *
 * @note This method converts instances of CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)placeAtPosition:(SharedKitGeoPoint *)position completionHandler:(void (^)(SharedKitPlace * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("placeAt(position:completionHandler:)")));

/** Finds journeys. Those with a wanted arrival time start with the one arriving the latest.
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)planJourneysRequest:(SharedKitJourneyRequest *)request completionHandler:(void (^)(SharedKitJourneyPage * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("planJourneys(request:completionHandler:)")));

/**
 * Interprets whatever the user typed: a name, coordinates or a plus code.
 * Fails with [ErrorKind.LOCATION_NEEDED] when a short plus code is given without
 * [currentLocation], and with [ErrorKind.PLACE_NOT_RECOGNISED] when its town is unknown.
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)searchText:(NSString *)text currentLocation:(SharedKitGeoPoint * _Nullable)currentLocation stopsOnly:(BOOL)stopsOnly completionHandler:(void (^)(NSArray<SharedKitPlace *> * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("search(text:currentLocation:stopsOnly:completionHandler:)")));

/** Stops in the visible part of the map; very large areas are cut to their centre.
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)stopsInArea:(SharedKitGeoArea *)area completionHandler:(void (^)(NSArray<SharedKitPlace *> * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("stopsIn(area:completionHandler:)")));

/** At most [limit] stops within [radiusMetres], closest first.
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)stopsNearPosition:(SharedKitGeoPoint *)position radiusMetres:(double)radiusMetres limit:(int32_t)limit completionHandler:(void (^)(NSArray<SharedKitNearbyStop *> * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("stopsNear(position:radiusMetres:limit:completionHandler:)")));

/** The whole run of a vehicle, with all its stops. See [Leg.trimmedTo].
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)tripTripId:(NSString *)tripId completionHandler:(void (^)(SharedKitLeg * _Nullable, NSError * _Nullable))completionHandler __attribute__((swift_name("trip(tripId:completionHandler:)")));

/**
 * Shares the vehicle's position with the crowdsourcing server at [address]. Call it only for
 * [xyz.apiote.bimba.czwek.shared.companion.CompanionEffect.UploadPosition], which appears only
 * with the user's consent.
 *
 * @note This method converts instances of BimbaException, CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)uploadPositionAddress:(NSString *)address tripId:(NSString *)tripId position:(SharedKitGeoPoint *)position nowMilliseconds:(int64_t)nowMilliseconds completionHandler:(void (^)(NSError * _Nullable))completionHandler __attribute__((swift_name("uploadPosition(address:tripId:position:nowMilliseconds:completionHandler:)")));
@end


/**
 * Limits a departure board to chosen lines and platforms. An empty list does not limit anything.
 * [platforms] are values of [Departure.platformKey].
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DepartureFilter")))
@interface SharedKitDepartureFilter : SharedKitBase
- (instancetype)initWithLineNames:(NSArray<NSString *> *)lineNames platforms:(NSArray<NSString *> *)platforms __attribute__((swift_name("init(lineNames:platforms:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitDepartureFilterCompanion *companion __attribute__((swift_name("companion")));
- (NSArray<SharedKitDeparture *> *)applyDepartures:(NSArray<SharedKitDeparture *> *)departures __attribute__((swift_name("apply(departures:)")));
- (SharedKitDepartureFilter *)doCopyLineNames:(NSArray<NSString *> *)lineNames platforms:(NSArray<NSString *> *)platforms __attribute__((swift_name("doCopy(lineNames:platforms:)")));

/**
 * Limits a departure board to chosen lines and platforms. An empty list does not limit anything.
 * [platforms] are values of [Departure.platformKey].
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * Limits a departure board to chosen lines and platforms. An empty list does not limit anything.
 * [platforms] are values of [Departure.platformKey].
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (BOOL)matchesDeparture:(SharedKitDeparture *)departure __attribute__((swift_name("matches(departure:)")));

/**
 * Limits a departure board to chosen lines and platforms. An empty list does not limit anything.
 * [platforms] are values of [Departure.platformKey].
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) BOOL isEmpty __attribute__((swift_name("isEmpty")));
@property (readonly) NSArray<NSString *> *lineNames __attribute__((swift_name("lineNames")));
@property (readonly) NSArray<NSString *> *platforms __attribute__((swift_name("platforms")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DepartureFilter.Companion")))
@interface SharedKitDepartureFilterCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitDepartureFilterCompanion *shared __attribute__((swift_name("shared")));

/** Lines to choose from, in natural order. */
- (NSArray<SharedKitLineInfo *> *)linesInDepartures:(NSArray<SharedKitDeparture *> *)departures __attribute__((swift_name("linesIn(departures:)")));

/** Platforms to choose from, in natural order. */
- (NSArray<NSString *> *)platformsInDepartures:(NSArray<SharedKitDeparture *> *)departures __attribute__((swift_name("platformsIn(departures:)")));
@property (readonly) SharedKitDepartureFilter *NONE __attribute__((swift_name("NONE")));
@end


/** Recognises coordinates and plus codes in text. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("QueryParser")))
@interface SharedKitQueryParser : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** Recognises coordinates and plus codes in text. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)queryParser __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitQueryParser *shared __attribute__((swift_name("shared")));
- (SharedKitSearchQuery *)parseText:(NSString *)text __attribute__((swift_name("parse(text:)")));

/** The plus code of [point]. */
- (NSString *)plusCodePoint:(SharedKitGeoPoint *)point __attribute__((swift_name("plusCode(point:)")));

/** The full code for [code] nearest to [reference], decoded; null when it is not a valid code. */
- (SharedKitGeoPoint * _Nullable)resolveCode:(NSString *)code reference:(SharedKitGeoPoint *)reference __attribute__((swift_name("resolve(code:reference:)")));
@end


/** What the user typed into the search field. */
__attribute__((swift_name("SearchQuery")))
@interface SharedKitSearchQuery : SharedKitBase
@end


/** Nothing to search for. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SearchQuery.Empty")))
@interface SharedKitSearchQueryEmpty : SharedKitSearchQuery
+ (instancetype)alloc __attribute__((unavailable));

/** Nothing to search for. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)empty __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitSearchQueryEmpty *shared __attribute__((swift_name("shared")));

/** Nothing to search for. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Nothing to search for. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Nothing to search for. */
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** Anything else. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SearchQuery.Name")))
@interface SharedKitSearchQueryName : SharedKitSearchQuery
- (instancetype)initWithText:(NSString *)text __attribute__((swift_name("init(text:)"))) __attribute__((objc_designated_initializer));
- (SharedKitSearchQueryName *)doCopyText:(NSString *)text __attribute__((swift_name("doCopy(text:)")));

/** Anything else. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Anything else. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Anything else. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *text __attribute__((swift_name("text")));
@end


/** A short plus code followed by the name of a town that it refers to. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SearchQuery.PlusCodeInPlace")))
@interface SharedKitSearchQueryPlusCodeInPlace : SharedKitSearchQuery
- (instancetype)initWithCode:(NSString *)code placeName:(NSString *)placeName __attribute__((swift_name("init(code:placeName:)"))) __attribute__((objc_designated_initializer));
- (SharedKitSearchQueryPlusCodeInPlace *)doCopyCode:(NSString *)code placeName:(NSString *)placeName __attribute__((swift_name("doCopy(code:placeName:)")));

/** A short plus code followed by the name of a town that it refers to. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A short plus code followed by the name of a town that it refers to. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A short plus code followed by the name of a town that it refers to. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *code __attribute__((swift_name("code")));
@property (readonly) NSString *placeName __attribute__((swift_name("placeName")));
@end


/** A point given by coordinates or a full plus code. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SearchQuery.Position")))
@interface SharedKitSearchQueryPosition : SharedKitSearchQuery
- (instancetype)initWithPoint:(SharedKitGeoPoint *)point __attribute__((swift_name("init(point:)"))) __attribute__((objc_designated_initializer));
- (SharedKitSearchQueryPosition *)doCopyPoint:(SharedKitGeoPoint *)point __attribute__((swift_name("doCopy(point:)")));

/** A point given by coordinates or a full plus code. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A point given by coordinates or a full plus code. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A point given by coordinates or a full plus code. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitGeoPoint *point __attribute__((swift_name("point")));
@end


/** A short plus code, which means something only near a known position. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SearchQuery.ShortPlusCode")))
@interface SharedKitSearchQueryShortPlusCode : SharedKitSearchQuery
- (instancetype)initWithCode:(NSString *)code __attribute__((swift_name("init(code:)"))) __attribute__((objc_designated_initializer));
- (SharedKitSearchQueryShortPlusCode *)doCopyCode:(NSString *)code __attribute__((swift_name("doCopy(code:)")));

/** A short plus code, which means something only near a known position. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A short plus code, which means something only near a known position. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A short plus code, which means something only near a known position. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *code __attribute__((swift_name("code")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("MapAppearance")))
@interface SharedKitMapAppearance : SharedKitKotlinEnum<SharedKitMapAppearance *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly, getter=companion) SharedKitMapAppearanceCompanion *companion __attribute__((swift_name("companion")));
@property (class, readonly) SharedKitMapAppearance *device __attribute__((swift_name("device")));
@property (class, readonly) SharedKitMapAppearance *light __attribute__((swift_name("light")));
@property (class, readonly) SharedKitMapAppearance *dark __attribute__((swift_name("dark")));
+ (SharedKitKotlinArray<SharedKitMapAppearance *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitMapAppearance *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *value __attribute__((swift_name("value")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("MapAppearance.Companion")))
@interface SharedKitMapAppearanceCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitMapAppearanceCompanion *shared __attribute__((swift_name("shared")));
- (SharedKitMapAppearance *)ofValue:(NSString * _Nullable)value __attribute__((swift_name("of(value:)")));
@end


/** Values to use before the user changes anything. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SettingsDefaults")))
@interface SharedKitSettingsDefaults : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** Values to use before the user changes anything. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)settingsDefaults __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitSettingsDefaults *shared __attribute__((swift_name("shared")));
@property (readonly) NSString *ANNOUNCE_STEPS __attribute__((swift_name("ANNOUNCE_STEPS")));
@property (readonly) NSString *ANNOUNCE_STOPS __attribute__((swift_name("ANNOUNCE_STOPS")));
@property (readonly) NSString *CROWDSOURCING_ADDRESS __attribute__((swift_name("CROWDSOURCING_ADDRESS")));
@property (readonly) NSString *MAP_APPEARANCE __attribute__((swift_name("MAP_APPEARANCE")));
@property (readonly) double MAP_CENTRE_LATITUDE __attribute__((swift_name("MAP_CENTRE_LATITUDE")));
@property (readonly) double MAP_CENTRE_LONGITUDE __attribute__((swift_name("MAP_CENTRE_LONGITUDE")));
@property (readonly) double MAP_ZOOM __attribute__((swift_name("MAP_ZOOM")));
@property (readonly) NSString *SERVER_ADDRESS __attribute__((swift_name("SERVER_ADDRESS")));
@property (readonly) BOOL SHARE_POSITION __attribute__((swift_name("SHARE_POSITION")));
@property (readonly) NSString *UNIT_SYSTEM __attribute__((swift_name("UNIT_SYSTEM")));
@property (readonly) BOOL USE_SYSTEM_FONT __attribute__((swift_name("USE_SYSTEM_FONT")));
@end


/** Keys under which settings are stored, the same as on Android. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SettingsKeys")))
@interface SharedKitSettingsKeys : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** Keys under which settings are stored, the same as on Android. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)settingsKeys __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitSettingsKeys *shared __attribute__((swift_name("shared")));
@property (readonly) NSString *ANNOUNCE_STEPS __attribute__((swift_name("ANNOUNCE_STEPS")));
@property (readonly) NSString *ANNOUNCE_STOPS __attribute__((swift_name("ANNOUNCE_STOPS")));
@property (readonly) NSString *CROWDSOURCING_ADDRESS __attribute__((swift_name("CROWDSOURCING_ADDRESS")));
@property (readonly) NSString *MAP_APPEARANCE __attribute__((swift_name("MAP_APPEARANCE")));
@property (readonly) NSString *MAP_CENTRE_LATITUDE __attribute__((swift_name("MAP_CENTRE_LATITUDE")));
@property (readonly) NSString *MAP_CENTRE_LONGITUDE __attribute__((swift_name("MAP_CENTRE_LONGITUDE")));
@property (readonly) NSString *MAP_ZOOM __attribute__((swift_name("MAP_ZOOM")));
@property (readonly) NSString *SERVER_ADDRESS __attribute__((swift_name("SERVER_ADDRESS")));
@property (readonly) NSString *SHARE_POSITION __attribute__((swift_name("SHARE_POSITION")));
@property (readonly) NSString *UNIT_SYSTEM __attribute__((swift_name("UNIT_SYSTEM")));
@property (readonly) NSString *USE_SYSTEM_FONT __attribute__((swift_name("USE_SYSTEM_FONT")));
@end


/** Which walking instructions the companion reads aloud. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("StepAnnouncements")))
@interface SharedKitStepAnnouncements : SharedKitKotlinEnum<SharedKitStepAnnouncements *>
+ (instancetype)alloc __attribute__((unavailable));

/** Which walking instructions the companion reads aloud. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly, getter=companion) SharedKitStepAnnouncementsCompanion *companion __attribute__((swift_name("companion")));
@property (class, readonly) SharedKitStepAnnouncements *every __attribute__((swift_name("every")));
@property (class, readonly) SharedKitStepAnnouncements *major __attribute__((swift_name("major")));
@property (class, readonly) SharedKitStepAnnouncements *none __attribute__((swift_name("none")));
+ (SharedKitKotlinArray<SharedKitStepAnnouncements *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitStepAnnouncements *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *value __attribute__((swift_name("value")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("StepAnnouncements.Companion")))
@interface SharedKitStepAnnouncementsCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitStepAnnouncementsCompanion *shared __attribute__((swift_name("shared")));
- (SharedKitStepAnnouncements *)ofValue:(NSString * _Nullable)value __attribute__((swift_name("of(value:)")));
@end


/** Which stops the companion reads aloud. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("StopAnnouncements")))
@interface SharedKitStopAnnouncements : SharedKitKotlinEnum<SharedKitStopAnnouncements *>
+ (instancetype)alloc __attribute__((unavailable));

/** Which stops the companion reads aloud. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly, getter=companion) SharedKitStopAnnouncementsCompanion *companion __attribute__((swift_name("companion")));
@property (class, readonly) SharedKitStopAnnouncements *every __attribute__((swift_name("every")));
@property (class, readonly) SharedKitStopAnnouncements *lastTwo __attribute__((swift_name("lastTwo")));
@property (class, readonly) SharedKitStopAnnouncements *lastOne __attribute__((swift_name("lastOne")));
@property (class, readonly) SharedKitStopAnnouncements *none __attribute__((swift_name("none")));
+ (SharedKitKotlinArray<SharedKitStopAnnouncements *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitStopAnnouncements *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *value __attribute__((swift_name("value")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("StopAnnouncements.Companion")))
@interface SharedKitStopAnnouncementsCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitStopAnnouncementsCompanion *shared __attribute__((swift_name("shared")));
- (SharedKitStopAnnouncements *)ofValue:(NSString * _Nullable)value __attribute__((swift_name("of(value:)")));
@end


/** Values of the unit system setting. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("UnitSetting")))
@interface SharedKitUnitSetting : SharedKitKotlinEnum<SharedKitUnitSetting *>
+ (instancetype)alloc __attribute__((unavailable));

/** Values of the unit system setting. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly, getter=companion) SharedKitUnitSettingCompanion *companion __attribute__((swift_name("companion")));
@property (class, readonly) SharedKitUnitSetting *systemDefault __attribute__((swift_name("systemDefault")));
@property (class, readonly) SharedKitUnitSetting *metric __attribute__((swift_name("metric")));
@property (class, readonly) SharedKitUnitSetting *imperial __attribute__((swift_name("imperial")));
@property (class, readonly) SharedKitUnitSetting *usCustomary __attribute__((swift_name("usCustomary")));
@property (class, readonly) SharedKitUnitSetting *tgm10 __attribute__((swift_name("tgm10")));
@property (class, readonly) SharedKitUnitSetting *tgm12 __attribute__((swift_name("tgm12")));
+ (SharedKitKotlinArray<SharedKitUnitSetting *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitUnitSetting *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *value __attribute__((swift_name("value")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("UnitSetting.Companion")))
@interface SharedKitUnitSettingCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitUnitSettingCompanion *shared __attribute__((swift_name("shared")));

/** Anything unknown, including `locale` offered by Android, is the system default. */
- (SharedKitUnitSetting *)ofValue:(NSString * _Nullable)value __attribute__((swift_name("of(value:)")));
@end


/**
 * A text for the user, to be looked up by [key] and filled with [arguments].
 *
 * Keys are the names of the Android string resources and arguments keep their positions there.
 * [quantity] selects the plural form and is null for texts that have only one.
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LocalisedText")))
@interface SharedKitLocalisedText : SharedKitBase
- (instancetype)initWithKey:(NSString *)key arguments:(NSArray<SharedKitTextArgument *> *)arguments quantity:(SharedKitInt * _Nullable)quantity __attribute__((swift_name("init(key:arguments:quantity:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKitLocalisedTextCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitLocalisedText *)doCopyKey:(NSString *)key arguments:(NSArray<SharedKitTextArgument *> *)arguments quantity:(SharedKitInt * _Nullable)quantity __attribute__((swift_name("doCopy(key:arguments:quantity:)")));

/**
 * A text for the user, to be looked up by [key] and filled with [arguments].
 *
 * Keys are the names of the Android string resources and arguments keep their positions there.
 * [quantity] selects the plural form and is null for texts that have only one.
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * A text for the user, to be looked up by [key] and filled with [arguments].
 *
 * Keys are the names of the Android string resources and arguments keep their positions there.
 * [quantity] selects the plural form and is null for texts that have only one.
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/**
 * A text for the user, to be looked up by [key] and filled with [arguments].
 *
 * Keys are the names of the Android string resources and arguments keep their positions there.
 * [quantity] selects the plural form and is null for texts that have only one.
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<SharedKitTextArgument *> *arguments __attribute__((swift_name("arguments")));
@property (readonly) NSString *key __attribute__((swift_name("key")));
@property (readonly) SharedKitInt * _Nullable quantity __attribute__((swift_name("quantity")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LocalisedText.Companion")))
@interface SharedKitLocalisedTextCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitLocalisedTextCompanion *shared __attribute__((swift_name("shared")));
@end


/** A value to format for the user's locale and unit system before putting it in a text. */
__attribute__((swift_name("TextArgument")))
@interface SharedKitTextArgument : SharedKitBase
@end


/** A distance to express with the selected unit system. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextArgument.Distance")))
@interface SharedKitTextArgumentDistance : SharedKitTextArgument
- (instancetype)initWithMetres:(double)metres __attribute__((swift_name("init(metres:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTextArgumentDistance *)doCopyMetres:(double)metres __attribute__((swift_name("doCopy(metres:)")));

/** A distance to express with the selected unit system. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A distance to express with the selected unit system. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A distance to express with the selected unit system. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) double metres __attribute__((swift_name("metres")));
@end


/** A time span to express with the selected unit system, as "in 5 min" when [isRelative]. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextArgument.Duration")))
@interface SharedKitTextArgumentDuration : SharedKitTextArgument
- (instancetype)initWithSeconds:(int64_t)seconds isRelative:(BOOL)isRelative __attribute__((swift_name("init(seconds:isRelative:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTextArgumentDuration *)doCopySeconds:(int64_t)seconds isRelative:(BOOL)isRelative __attribute__((swift_name("doCopy(seconds:isRelative:)")));

/** A time span to express with the selected unit system, as "in 5 min" when [isRelative]. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A time span to express with the selected unit system, as "in 5 min" when [isRelative]. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A time span to express with the selected unit system, as "in 5 min" when [isRelative]. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) BOOL isRelative __attribute__((swift_name("isRelative")));
@property (readonly) int64_t seconds __attribute__((swift_name("seconds")));
@end


/** Another text, to resolve first. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextArgument.Nested")))
@interface SharedKitTextArgumentNested : SharedKitTextArgument
- (instancetype)initWithText:(SharedKitLocalisedText *)text __attribute__((swift_name("init(text:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTextArgumentNested *)doCopyText:(SharedKitLocalisedText *)text __attribute__((swift_name("doCopy(text:)")));

/** Another text, to resolve first. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Another text, to resolve first. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Another text, to resolve first. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitLocalisedText *text __attribute__((swift_name("text")));
@end


/** A number to format with at most [maximumFractionDigits], with the locale's separators. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextArgument.Number")))
@interface SharedKitTextArgumentNumber : SharedKitTextArgument
- (instancetype)initWithValue:(double)value maximumFractionDigits:(int32_t)maximumFractionDigits __attribute__((swift_name("init(value:maximumFractionDigits:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTextArgumentNumber *)doCopyValue:(double)value maximumFractionDigits:(int32_t)maximumFractionDigits __attribute__((swift_name("doCopy(value:maximumFractionDigits:)")));

/** A number to format with at most [maximumFractionDigits], with the locale's separators. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A number to format with at most [maximumFractionDigits], with the locale's separators. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A number to format with at most [maximumFractionDigits], with the locale's separators. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t maximumFractionDigits __attribute__((swift_name("maximumFractionDigits")));
@property (readonly) double value __attribute__((swift_name("value")));
@end


/** A number to spell out as an ordinal, such as "third"; digits are a fine fallback. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextArgument.Ordinal")))
@interface SharedKitTextArgumentOrdinal : SharedKitTextArgument
- (instancetype)initWithValue:(int32_t)value __attribute__((swift_name("init(value:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTextArgumentOrdinal *)doCopyValue:(int32_t)value __attribute__((swift_name("doCopy(value:)")));

/** A number to spell out as an ordinal, such as "third"; digits are a fine fallback. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A number to spell out as an ordinal, such as "third"; digits are a fine fallback. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A number to spell out as an ordinal, such as "third"; digits are a fine fallback. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t value __attribute__((swift_name("value")));
@end


/** A number to spell out with [xyz.apiote.bimba.czwek.shared.units.Dozenal.spell]. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextArgument.SpokenDozenal")))
@interface SharedKitTextArgumentSpokenDozenal : SharedKitTextArgument
- (instancetype)initWithValue:(int32_t)value __attribute__((swift_name("init(value:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTextArgumentSpokenDozenal *)doCopyValue:(int32_t)value __attribute__((swift_name("doCopy(value:)")));

/** A number to spell out with [xyz.apiote.bimba.czwek.shared.units.Dozenal.spell]. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A number to spell out with [xyz.apiote.bimba.czwek.shared.units.Dozenal.spell]. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A number to spell out with [xyz.apiote.bimba.czwek.shared.units.Dozenal.spell]. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t value __attribute__((swift_name("value")));
@end


/** Text to use as it is: a name from the timetable or digits that are already formatted. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextArgument.Text")))
@interface SharedKitTextArgumentText : SharedKitTextArgument
- (instancetype)initWithValue:(NSString *)value __attribute__((swift_name("init(value:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTextArgumentText *)doCopyValue:(NSString *)value __attribute__((swift_name("doCopy(value:)")));

/** Text to use as it is: a name from the timetable or digits that are already formatted. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Text to use as it is: a name from the timetable or digits that are already formatted. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Text to use as it is: a name from the timetable or digits that are already formatted. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *value __attribute__((swift_name("value")));
@end


/** A clock time to show in its own zone. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextArgument.Time")))
@interface SharedKitTextArgumentTime : SharedKitTextArgument
- (instancetype)initWithValue:(SharedKitZonedTime *)value __attribute__((swift_name("init(value:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTextArgumentTime *)doCopyValue:(SharedKitZonedTime *)value __attribute__((swift_name("doCopy(value:)")));

/** A clock time to show in its own zone. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** A clock time to show in its own zone. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** A clock time to show in its own zone. */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKitZonedTime *value __attribute__((swift_name("value")));
@end


/**
 * Expresses SI values in the units chosen by the user.
 *
 * Every function returns a text to localise. The `spoken` variants are meant for speech and
 * accessibility labels. [usesPlainDigits] replaces the special dozenal digits with X and E, for
 * places that cannot use the app's own font.
 */
__attribute__((swift_name("UnitSystem")))
@interface SharedKitUnitSystem : SharedKitBase
@property (class, readonly, getter=companion) SharedKitUnitSystemCompanion *companion __attribute__((swift_name("companion")));
- (SharedKitLocalisedText *)distanceMetres:(double)metres usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("distance(metres:usesPlainDigits:)")));

/** A time span, or the time until an event when [isRelative]; then negative means the past. */
- (SharedKitLocalisedText *)durationSeconds:(int64_t)seconds isRelative:(BOOL)isRelative usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("duration(seconds:isRelative:usesPlainDigits:)")));
- (SharedKitLocalisedText *)speedMetresPerSecond:(double)metresPerSecond usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("speed(metresPerSecond:usesPlainDigits:)")));
- (SharedKitLocalisedText *)spokenDistanceMetres:(double)metres __attribute__((swift_name("spokenDistance(metres:)")));
- (SharedKitLocalisedText *)spokenDurationSeconds:(int64_t)seconds isRelative:(BOOL)isRelative __attribute__((swift_name("spokenDuration(seconds:isRelative:)")));
- (SharedKitLocalisedText *)spokenSpeedMetresPerSecond:(double)metresPerSecond __attribute__((swift_name("spokenSpeed(metresPerSecond:)")));
@end


/** Systems with decimal numbers, and hours and minutes. */
__attribute__((swift_name("ConventionalUnits")))
@interface SharedKitConventionalUnits : SharedKitUnitSystem

/**
 * @note This method has protected visibility in Kotlin source and is intended only for use by subclasses.
*/
- (SharedKitLocalisedText *)countedKey:(NSString *)key value:(int64_t)value __attribute__((swift_name("counted(key:value:)")));
- (SharedKitLocalisedText *)durationSeconds:(int64_t)seconds isRelative:(BOOL)isRelative usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("duration(seconds:isRelative:usesPlainDigits:)")));

/**
 * @note This method has protected visibility in Kotlin source and is intended only for use by subclasses.
*/
- (SharedKitTextArgumentNumber *)fractionValue:(double)value __attribute__((swift_name("fraction(value:)")));
- (SharedKitLocalisedText *)spokenDurationSeconds:(int64_t)seconds isRelative:(BOOL)isRelative __attribute__((swift_name("spokenDuration(seconds:isRelative:)")));

/** "1 km and 200 m", or only the larger unit when the rest is nothing.
 *
 * @note This method has protected visibility in Kotlin source and is intended only for use by subclasses.
*/
- (SharedKitLocalisedText *)twoUnitsLargeKey:(NSString *)largeKey smallKey:(NSString *)smallKey value:(double)value smallInLarge:(int32_t)smallInLarge __attribute__((swift_name("twoUnits(largeKey:smallKey:value:smallInLarge:)")));

/**
 * @note This method has protected visibility in Kotlin source and is intended only for use by subclasses.
*/
- (SharedKitTextArgumentNumber *)wholeValue:(int64_t)value __attribute__((swift_name("whole(value:)")));
@end


/** Numbers in base 12. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Dozenal")))
@interface SharedKitDozenal : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));

/** Numbers in base 12. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)dozenal __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitDozenal *shared __attribute__((swift_name("shared")));

/**
 * [value] with digits `↊` and `↋`, or X and E when [usesPlainDigits], cut to
 * [maximumFractionDigits] after the `·` mark.
 */
- (NSString *)formatValue:(double)value maximumFractionDigits:(int32_t)maximumFractionDigits usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("format(value:maximumFractionDigits:usesPlainDigits:)")));

/**
 * [value] in words, such as "two zen three". [digits] are the twelve names from zero and
 * [multipliers] the names of powers of twelve, starting with an empty one for units.
 * Words missing from the lists are left out.
 */
- (NSString *)spellValue:(int32_t)value digits:(NSArray<NSString *> *)digits multipliers:(NSArray<NSString *> *)multipliers __attribute__((swift_name("spell(value:digits:multipliers:)")));
@end


/** Miles with a smaller unit, and miles per hour. */
__attribute__((swift_name("MileUnits")))
@interface SharedKitMileUnits : SharedKitConventionalUnits
- (SharedKitLocalisedText *)distanceMetres:(double)metres usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("distance(metres:usesPlainDigits:)")));
- (SharedKitLocalisedText *)speedMetresPerSecond:(double)metresPerSecond usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("speed(metresPerSecond:usesPlainDigits:)")));
- (SharedKitLocalisedText *)spokenDistanceMetres:(double)metres __attribute__((swift_name("spokenDistance(metres:)")));
- (SharedKitLocalisedText *)spokenSpeedMetresPerSecond:(double)metresPerSecond __attribute__((swift_name("spokenSpeed(metresPerSecond:)")));
@end


/** Miles and yards. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Imperial")))
@interface SharedKitImperial : SharedKitMileUnits
+ (instancetype)alloc __attribute__((unavailable));

/** Miles and yards. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)imperial __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitImperial *shared __attribute__((swift_name("shared")));

/** Miles and yards. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Miles and yards. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Miles and yards. */
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** Kilometres, metres and km/h. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Metric")))
@interface SharedKitMetric : SharedKitConventionalUnits
+ (instancetype)alloc __attribute__((unavailable));

/** Kilometres, metres and km/h. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)metric __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitMetric *shared __attribute__((swift_name("shared")));
- (SharedKitLocalisedText *)distanceMetres:(double)metres usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("distance(metres:usesPlainDigits:)")));

/** Kilometres, metres and km/h. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Kilometres, metres and km/h. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (SharedKitLocalisedText *)speedMetresPerSecond:(double)metresPerSecond usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("speed(metresPerSecond:usesPlainDigits:)")));
- (SharedKitLocalisedText *)spokenDistanceMetres:(double)metres __attribute__((swift_name("spokenDistance(metres:)")));
- (SharedKitLocalisedText *)spokenSpeedMetresPerSecond:(double)metresPerSecond __attribute__((swift_name("spokenSpeed(metresPerSecond:)")));

/** Kilometres, metres and km/h. */
- (NSString *)description __attribute__((swift_name("description()")));
@end


/** What the device's region uses, for resolving the "system default" setting. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("RegionalMeasurement")))
@interface SharedKitRegionalMeasurement : SharedKitKotlinEnum<SharedKitRegionalMeasurement *>
+ (instancetype)alloc __attribute__((unavailable));

/** What the device's region uses, for resolving the "system default" setting. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKitRegionalMeasurement *metric __attribute__((swift_name("metric")));
@property (class, readonly) SharedKitRegionalMeasurement *unitedKingdom __attribute__((swift_name("unitedKingdom")));
@property (class, readonly) SharedKitRegionalMeasurement *unitedStates __attribute__((swift_name("unitedStates")));
+ (SharedKitKotlinArray<SharedKitRegionalMeasurement *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKitRegionalMeasurement *> *entries __attribute__((swift_name("entries")));
@end


/**
 * Tim, Grafut, Maz: a dozenal system of units, with numbers in [base] 10 or 12.
 * As on Android, written times use dozenal digits in both bases.
 */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Tgm")))
@interface SharedKitTgm : SharedKitUnitSystem
- (instancetype)initWithBase:(int32_t)base __attribute__((swift_name("init(base:)"))) __attribute__((objc_designated_initializer));
- (SharedKitTgm *)doCopyBase:(int32_t)base __attribute__((swift_name("doCopy(base:)")));
- (SharedKitLocalisedText *)distanceMetres:(double)metres usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("distance(metres:usesPlainDigits:)")));
- (SharedKitLocalisedText *)durationSeconds:(int64_t)seconds isRelative:(BOOL)isRelative usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("duration(seconds:isRelative:usesPlainDigits:)")));

/**
 * Tim, Grafut, Maz: a dozenal system of units, with numbers in [base] 10 or 12.
 * As on Android, written times use dozenal digits in both bases.
 */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/**
 * Tim, Grafut, Maz: a dozenal system of units, with numbers in [base] 10 or 12.
 * As on Android, written times use dozenal digits in both bases.
 */
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (SharedKitLocalisedText *)speedMetresPerSecond:(double)metresPerSecond usesPlainDigits:(BOOL)usesPlainDigits __attribute__((swift_name("speed(metresPerSecond:usesPlainDigits:)")));
- (SharedKitLocalisedText *)spokenDistanceMetres:(double)metres __attribute__((swift_name("spokenDistance(metres:)")));
- (SharedKitLocalisedText *)spokenDurationSeconds:(int64_t)seconds isRelative:(BOOL)isRelative __attribute__((swift_name("spokenDuration(seconds:isRelative:)")));
- (SharedKitLocalisedText *)spokenSpeedMetresPerSecond:(double)metresPerSecond __attribute__((swift_name("spokenSpeed(metresPerSecond:)")));

/**
 * Tim, Grafut, Maz: a dozenal system of units, with numbers in [base] 10 or 12.
 * As on Android, written times use dozenal digits in both bases.
 */
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t base __attribute__((swift_name("base")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("UnitSystem.Companion")))
@interface SharedKitUnitSystemCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitUnitSystemCompanion *shared __attribute__((swift_name("shared")));

/** The system for a stored setting; unknown values follow [region]. */
- (SharedKitUnitSystem *)forSettingSetting:(NSString *)setting region:(SharedKitRegionalMeasurement *)region __attribute__((swift_name("forSetting(setting:region:)")));
@end


/** Miles and feet. */
__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("UsCustomary")))
@interface SharedKitUsCustomary : SharedKitMileUnits
+ (instancetype)alloc __attribute__((unavailable));

/** Miles and feet. */
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)usCustomary __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitUsCustomary *shared __attribute__((swift_name("shared")));

/** Miles and feet. */
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));

/** Miles and feet. */
- (NSUInteger)hash __attribute__((swift_name("hash()")));

/** Miles and feet. */
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KotlinEnumCompanion")))
@interface SharedKitKotlinEnumCompanion : SharedKitBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKitKotlinEnumCompanion *shared __attribute__((swift_name("shared")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KotlinArray")))
@interface SharedKitKotlinArray<T> : SharedKitBase
+ (instancetype)arrayWithSize:(int32_t)size init:(T _Nullable (^)(SharedKitInt *))init __attribute__((swift_name("init(size:init:)")));
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (T _Nullable)getIndex:(int32_t)index __attribute__((swift_name("get(index:)")));
- (id<SharedKitKotlinIterator>)iterator __attribute__((swift_name("iterator()")));
- (void)setIndex:(int32_t)index value:(T _Nullable)value __attribute__((swift_name("set(index:value:)")));
@property (readonly) int32_t size __attribute__((swift_name("size")));
@end


/**
 * Serialization strategy defines the serial form of a type [T], including its structural description,
 * declared by the [descriptor] and the actual serialization process, defined by the implementation
 * of the [serialize] method.
 *
 * [serialize] method takes an instance of [T] and transforms it into its serial form (a sequence of primitives),
 * calling the corresponding [Encoder] methods.
 *
 * A serial form of the type is a transformation of the concrete instance into a sequence of primitive values
 * and vice versa. The serial form is not required to completely mimic the structure of the class, for example,
 * a specific implementation may represent multiple integer values as a single string, omit or add some
 * values that are present in the type, but not in the instance.
 *
 * For a more detailed explanation of the serialization process, please refer to [KSerializer] documentation.
 */
__attribute__((swift_name("Kotlinx_serialization_coreSerializationStrategy")))
@protocol SharedKitKotlinx_serialization_coreSerializationStrategy
@required

/**
 * Serializes the [value] of type [T] using the format that is represented by the given [encoder].
 * [serialize] method is format-agnostic and operates with a high-level structured [Encoder] API.
 * Throws [SerializationException] if value cannot be serialized.
 *
 * Example of serialize method:
 * ```
 * class MyData(int: Int, stringList: List<String>, alwaysZero: Long)
 *
 * fun serialize(encoder: Encoder, value: MyData): Unit = encoder.encodeStructure(descriptor) {
 *     // encodeStructure encodes beginning and end of the structure
 *     // encode 'int' property as Int
 *     encodeIntElement(descriptor, index = 0, value.int)
 *     // encode 'stringList' property as List<String>
 *     encodeSerializableElement(descriptor, index = 1, serializer<List<String>>, value.stringList)
 *     // don't encode 'alwaysZero' property because we decided to do so
 * } // end of the structure
 * ```
 *
 * @throws SerializationException in case of any serialization-specific error
 * @throws IllegalArgumentException if the supplied input does not comply encoder's specification
 * @see KSerializer for additional information about general contracts and exception specifics
 */
- (void)serializeEncoder:(id<SharedKitKotlinx_serialization_coreEncoder>)encoder value:(id _Nullable)value __attribute__((swift_name("serialize(encoder:value:)")));

/**
 * Describes the structure of the serializable representation of [T], produced
 * by this serializer.
 */
@property (readonly) id<SharedKitKotlinx_serialization_coreSerialDescriptor> descriptor __attribute__((swift_name("descriptor")));
@end


/**
 * Deserialization strategy defines the serial form of a type [T], including its structural description,
 * declared by the [descriptor] and the actual deserialization process, defined by the implementation
 * of the [deserialize] method.
 *
 * [deserialize] method takes an instance of [Decoder], and, knowing the serial form of the [T],
 * invokes primitive retrieval methods on the decoder and then transforms the received primitives
 * to an instance of [T].
 *
 * A serial form of the type is a transformation of the concrete instance into a sequence of primitive values
 * and vice versa. The serial form is not required to completely mimic the structure of the class, for example,
 * a specific implementation may represent multiple integer values as a single string, omit or add some
 * values that are present in the type, but not in the instance.
 *
 * For a more detailed explanation of the serialization process, please refer to [KSerializer] documentation.
 */
__attribute__((swift_name("Kotlinx_serialization_coreDeserializationStrategy")))
@protocol SharedKitKotlinx_serialization_coreDeserializationStrategy
@required

/**
 * Deserializes the value of type [T] using the format that is represented by the given [decoder].
 * [deserialize] method is format-agnostic and operates with a high-level structured [Decoder] API.
 * As long as most of the formats imply an arbitrary order of properties, deserializer should be able
 * to decode these properties in an arbitrary order and in a format-agnostic way.
 * For that purposes, [CompositeDecoder.decodeElementIndex]-based loop is used: decoder firstly
 * signals property at which index it is ready to decode and then expects caller to decode
 * property with the given index.
 *
 * Throws [SerializationException] if value cannot be deserialized.
 *
 * Example of deserialize method:
 * ```
 * class MyData(int: Int, stringList: List<String>, alwaysZero: Long)
 *
 * fun deserialize(decoder: Decoder): MyData = decoder.decodeStructure(descriptor) {
 *     // decodeStructure decodes beginning and end of the structure
 *     var int: Int? = null
 *     var list: List<String>? = null
 *     loop@ while (true) {
 *         when (val index = decodeElementIndex(descriptor)) {
 *             DECODE_DONE -> break@loop
 *             0 -> {
 *                 // Decode 'int' property as Int
 *                 int = decodeIntElement(descriptor, index = 0)
 *             }
 *             1 -> {
 *                 // Decode 'stringList' property as List<String>
 *                 list = decodeSerializableElement(descriptor, index = 1, serializer<List<String>>())
 *             }
 *             else -> throw SerializationException("Unexpected index $index")
 *         }
 *      }
 *     if (int == null || list == null) throwMissingFieldException()
 *     // Always use 0 as a value for alwaysZero property because we decided to do so.
 *     return MyData(int, list, alwaysZero = 0L)
 * }
 * ```
 *
 * @throws MissingFieldException if non-optional fields were not found during deserialization
 * @throws SerializationException in case of any deserialization-specific error
 * @throws IllegalArgumentException if the decoded input is not a valid instance of [T]
 * @see KSerializer for additional information about general contracts and exception specifics
 */
- (id _Nullable)deserializeDecoder:(id<SharedKitKotlinx_serialization_coreDecoder>)decoder __attribute__((swift_name("deserialize(decoder:)")));

/**
 * Describes the structure of the serializable representation of [T], that current
 * deserializer is able to deserialize.
 */
@property (readonly) id<SharedKitKotlinx_serialization_coreSerialDescriptor> descriptor __attribute__((swift_name("descriptor")));
@end


/**
 * KSerializer is responsible for the representation of a serial form of a type [T]
 * in terms of [encoders][Encoder] and [decoders][Decoder] and for constructing and deconstructing [T]
 * from/to a sequence of encoding primitives. For classes marked with [@Serializable][Serializable], can be
 * obtained from generated companion extension `.serializer()` or from [serializer<T>()][serializer] function.
 *
 * Serialization is decoupled from the encoding process to make it completely format-agnostic.
 * Serialization represents a type as its serial form and is abstracted from the actual
 * format (whether its JSON, ProtoBuf or a hashing) and unaware of the underlying storage
 * (whether it is a string builder, byte array or a network socket), while
 * encoding/decoding is abstracted from a particular type and its serial form and is responsible
 * for transforming primitives ("here in an int property 'foo'" call from a serializer) into a particular
 * format-specific representation ("for a given int, append a property name in quotation marks,
 * then append a colon, then append an actual value" for JSON) and how to retrieve a primitive
 * ("give me an int that is 'foo' property") from the underlying representation ("expect the next string to be 'foo',
 * parse it, then parse colon, then parse a string until the next comma as an int and return it).
 *
 * Serial form consists of a structural description, declared by the [descriptor] and
 * actual serialization and deserialization processes, defined by the corresponding
 * [serialize] and [deserialize] methods implementation.
 *
 * Structural description specifies how the [T] is represented in the serial form:
 * its [kind][SerialKind] (e.g. whether it is represented as a primitive, a list or a class),
 * its [elements][SerialDescriptor.elementNames] and their [positional names][SerialDescriptor.getElementName].
 *
 * Serialization process is defined as a sequence of calls to an [Encoder], and transforms a type [T]
 * into a stream of format-agnostic primitives that represent [T], such as "here is an int, here is a double
 * and here is another nested object". It can be demonstrated by the example:
 * ```
 * class MyData(int: Int, stringList: List<String>, alwaysZero: Long)
 *
 * // .. serialize method of a corresponding serializer
 * fun serialize(encoder: Encoder, value: MyData): Unit = encoder.encodeStructure(descriptor) {
 *     // encodeStructure encodes beginning and end of the structure
 *     // encode 'int' property as Int
 *     encodeIntElement(descriptor, index = 0, value.int)
 *     // encode 'stringList' property as List<String>
 *     encodeSerializableElement(descriptor, index = 1, serializer<List<String>>, value.stringList)
 *     // don't encode 'alwaysZero' property because we decided to do so
 * } // end of the structure
 * ```
 *
 * Deserialization process is symmetric and uses [Decoder].
 *
 * ### Exception types for `KSerializer` implementation
 *
 * Implementations of [serialize] and [deserialize] methods are allowed to throw
 * any subtype of [IllegalArgumentException] in order to indicate serialization
 * and deserialization errors.
 *
 * For serializer implementations, it is recommended to throw subclasses of [SerializationException] for
 * any serialization-specific errors related to invalid or unsupported format of the data
 * and [IllegalStateException] for errors during validation of the data.
 */
__attribute__((swift_name("Kotlinx_serialization_coreKSerializer")))
@protocol SharedKitKotlinx_serialization_coreKSerializer <SharedKitKotlinx_serialization_coreSerializationStrategy, SharedKitKotlinx_serialization_coreDeserializationStrategy>
@required
@end

__attribute__((swift_name("KotlinRuntimeException")))
@interface SharedKitKotlinRuntimeException : SharedKitKotlinException
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));
@end

__attribute__((swift_name("KotlinIllegalStateException")))
@interface SharedKitKotlinIllegalStateException : SharedKitKotlinRuntimeException
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));
@end


/**
 * @note annotations
 *   kotlin.SinceKotlin(version="1.4")
*/
__attribute__((swift_name("KotlinCancellationException")))
@interface SharedKitKotlinCancellationException : SharedKitKotlinIllegalStateException
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKitKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));
@end

__attribute__((swift_name("KotlinIterator")))
@protocol SharedKitKotlinIterator
@required
- (BOOL)hasNext __attribute__((swift_name("hasNext()")));
- (id _Nullable)next __attribute__((swift_name("next()")));
@end


/**
 * Encoder is a core serialization primitive that encapsulates the knowledge of the underlying
 * format and its storage, exposing only structural methods to the serializer, making it completely
 * format-agnostic. Serialization process transforms a single value into the sequence of its
 * primitive elements, also called its serial form, while encoding transforms these primitive elements into an actual
 * format representation: JSON string, ProtoBuf ByteArray, in-memory map representation etc.
 *
 * Encoder provides high-level API that operates with basic primitive types, collections
 * and nested structures. Internally, encoder represents output storage and operates with its state
 * and lower level format-specific details.
 *
 * To be more specific, serialization transforms a value into a sequence of "here is an int, here is
 * a double, here a list of strings and here is another object that is a nested int", while encoding
 * transforms this sequence into a format-specific commands such as "insert opening curly bracket
 * for a nested object start, insert a name of the value, and the value separated with colon for an int etc."
 *
 * The symmetric interface for the deserialization process is [Decoder].
 *
 * ### Serialization. Primitives
 *
 * If a class is represented as a single [primitive][PrimitiveKind] value in its serialized form,
 * then one of the `encode*` methods (e.g. [encodeInt]) can be used directly.
 *
 * ### Serialization. Structured types.
 *
 * If a class is represented as a structure or has multiple values in its serialized form,
 * `encode*` methods are not that helpful, because they do not allow working with collection types or establish structure boundaries.
 * All these capabilities are delegated to the [CompositeEncoder] interface with a more specific API surface.
 * To denote a structure start, [beginStructure] should be used.
 * ```
 * // Denote the structure start,
 * val composite = encoder.beginStructure(descriptor)
 * // Encoding all elements within the structure using 'composite'
 * ...
 * // Denote the structure end
 * composite.endStructure(descriptor)
 * ```
 *
 * E.g. if the encoder belongs to JSON format, then [beginStructure] will write an opening bracket
 * (`{` or `[`, depending on the descriptor kind), returning the [CompositeEncoder] that is aware of colon separator,
 * that should be appended between each key-value pair, whilst [CompositeEncoder.endStructure] will write a closing bracket.
 *
 * ### Exception guarantees
 *
 * For the regular exceptions, such as invalid input, conflicting serial names,
 * [SerializationException] can be thrown by any encoder methods.
 * It is recommended to declare a format-specific subclass of [SerializationException] and throw it.
 *
 * ### Exception safety
 *
 * In general, catching [SerializationException] from any of `encode*` methods is not allowed and produces unspecified behaviour.
 * After thrown exception, the current encoder is left in an arbitrary state, no longer suitable for further encoding.
 *
 * ### Format encapsulation
 *
 * For example, for the following serializer:
 * ```
 * class StringHolder(val stringValue: String)
 *
 * object StringPairDeserializer : SerializationStrategy<StringHolder> {
 *    override val descriptor = ...
 *
 *    override fun serializer(encoder: Encoder, value: StringHolder) {
 *        // Denotes start of the structure, StringHolder is not a "plain" data type
 *        val composite = encoder.beginStructure(descriptor)
 *        // Encode the nested string value
 *        composite.encodeStringElement(descriptor, index = 0)
 *        // Denotes end of the structure
 *        composite.endStructure(descriptor)
 *    }
 * }
 * ```
 *
 * This serializer does not know anything about the underlying storage and will work with any properly-implemented encoder.
 * JSON, for example, writes an opening bracket `{` during the `beginStructure` call, writes `stringValue` key along
 * with its value in `encodeStringElement` and writes the closing bracket `}` during the `endStructure`.
 * XML would do roughly the same, but with different separators and structures, while ProtoBuf
 * machinery could be completely different.
 * In any case, all these parsing details are encapsulated by an encoder.
 *
 * ### Encoder implementation.
 *
 * While being strictly typed, an underlying format can transform actual types in the way it wants.
 * For example, a format can support only string types and encode/decode all primitives in a string form:
 * ```
 * StringFormatEncoder : Encoder {
 *
 *     ...
 *     override fun encodeDouble(value: Double) = encodeString(value.toString())
 *     override fun encodeInt(value: Int) = encodeString(value.toString())
 *     ...
 * }
 * ```
 *
 * ### Not stable for inheritance
 *
 * `Encoder` interface is not stable for inheritance in 3rd party libraries, as new methods
 * might be added to this interface or contracts of the existing methods can be changed.
 */
__attribute__((swift_name("Kotlinx_serialization_coreEncoder")))
@protocol SharedKitKotlinx_serialization_coreEncoder
@required

/**
 * Encodes the beginning of the collection with size [collectionSize] and the given serializer of its type parameters.
 * This method has to be implemented only if you need to know collection size in advance, otherwise, [beginStructure] can be used.
 */
- (id<SharedKitKotlinx_serialization_coreCompositeEncoder>)beginCollectionDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor collectionSize:(int32_t)collectionSize __attribute__((swift_name("beginCollection(descriptor:collectionSize:)")));

/**
 * Encodes the beginning of the nested structure in a serialized form
 * and returns [CompositeDecoder] responsible for encoding this very structure.
 * E.g the hierarchy:
 * ```
 * class StringHolder(val stringValue: String)
 * class Holder(val stringHolder: StringHolder)
 * ```
 *
 * with the following serialized form in JSON:
 * ```
 * {
 *   "stringHolder" : { "stringValue": "value" }
 * }
 * ```
 *
 * will be roughly represented as the following sequence of calls:
 * ```
 * // Holder serializer
 * fun serialize(encoder: Encoder, value: Holder) {
 *     val composite = encoder.beginStructure(descriptor) // the very first opening bracket '{'
 *     composite.encodeSerializableElement(descriptor, 0, value.stringHolder) // Serialize nested StringHolder
 *     composite.endStructure(descriptor) // The very last closing bracket
 * }
 *
 * // StringHolder serializer
 * fun serialize(encoder: Encoder, value: StringHolder) {
 *     val composite = encoder.beginStructure(descriptor) // One more '{' when the key "stringHolder" is already written
 *     composite.encodeStringElement(descriptor, 0, value.stringValue) // Serialize actual value
 *     composite.endStructure(descriptor) // Closing bracket
 * }
 * ```
 */
- (id<SharedKitKotlinx_serialization_coreCompositeEncoder>)beginStructureDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor __attribute__((swift_name("beginStructure(descriptor:)")));

/**
 * Encodes a boolean value.
 * Corresponding kind is [PrimitiveKind.BOOLEAN].
 */
- (void)encodeBooleanValue:(BOOL)value __attribute__((swift_name("encodeBoolean(value:)")));

/**
 * Encodes a single byte value.
 * Corresponding kind is [PrimitiveKind.BYTE].
 */
- (void)encodeByteValue:(int8_t)value __attribute__((swift_name("encodeByte(value:)")));

/**
 * Encodes a 16-bit unicode character value.
 * Corresponding kind is [PrimitiveKind.CHAR].
 */
- (void)encodeCharValue:(unichar)value __attribute__((swift_name("encodeChar(value:)")));

/**
 * Encodes a 64-bit IEEE 754 floating point value.
 * Corresponding kind is [PrimitiveKind.DOUBLE].
 */
- (void)encodeDoubleValue:(double)value __attribute__((swift_name("encodeDouble(value:)")));

/**
 * Encodes a enum value that is stored at the [index] in [enumDescriptor] elements collection.
 * Corresponding kind is [SerialKind.ENUM].
 *
 * E.g. for the enum `enum class Letters { A, B, C, D }` and
 * serializable value "C", [encodeEnum] method should be called with `2` as am index.
 *
 * This method does not imply any restrictions on the output format,
 * the format is free to store the enum by its name, index, ordinal or any other
 */
- (void)encodeEnumEnumDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)enumDescriptor index:(int32_t)index __attribute__((swift_name("encodeEnum(enumDescriptor:index:)")));

/**
 * Encodes a 32-bit IEEE 754 floating point value.
 * Corresponding kind is [PrimitiveKind.FLOAT].
 */
- (void)encodeFloatValue:(float)value __attribute__((swift_name("encodeFloat(value:)")));

/**
 * Returns [Encoder] for encoding an underlying type of a value class in an inline manner.
 * [descriptor] describes a serializable value class.
 *
 * Namely, for the `@Serializable @JvmInline value class MyInt(val my: Int)`,
 * the following sequence is used:
 * ```
 * thisEncoder.encodeInline(MyInt.serializer().descriptor).encodeInt(my)
 * ```
 *
 * Current encoder may return any other instance of [Encoder] class, depending on the provided [descriptor].
 * For example, when this function is called on Json encoder with `UInt.serializer().descriptor`, the returned encoder is able
 * to encode unsigned integers.
 *
 * Note that this function returns [Encoder] instead of the [CompositeEncoder]
 * because value classes always have the single property.
 * Calling [Encoder.beginStructure] on returned instance leads to an unspecified behavior and, in general, is prohibited.
 */
- (id<SharedKitKotlinx_serialization_coreEncoder>)encodeInlineDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor __attribute__((swift_name("encodeInline(descriptor:)")));

/**
 * Encodes a 32-bit integer value.
 * Corresponding kind is [PrimitiveKind.INT].
 */
- (void)encodeIntValue:(int32_t)value __attribute__((swift_name("encodeInt(value:)")));

/**
 * Encodes a 64-bit integer value.
 * Corresponding kind is [PrimitiveKind.LONG].
 */
- (void)encodeLongValue:(int64_t)value __attribute__((swift_name("encodeLong(value:)")));

/**
 * Notifies the encoder that value of a nullable type that is
 * being serialized is not null. It should be called before writing a non-null value
 * of nullable type:
 * ```
 * // Could be String? serialize method
 * if (value != null) {
 *     encoder.encodeNotNullMark()
 *     encoder.encodeStringValue(value)
 * } else {
 *     encoder.encodeNull()
 * }
 * ```
 *
 * This method has a use in highly-performant binary formats and can
 * be safely ignore by most of the regular formats.
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (void)encodeNotNullMark __attribute__((swift_name("encodeNotNullMark()")));

/**
 * Encodes `null` value.
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (void)encodeNull __attribute__((swift_name("encodeNull()")));

/**
 * Encodes the nullable [value] of type [T] by delegating the encoding process to the given [serializer].
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (void)encodeNullableSerializableValueSerializer:(id<SharedKitKotlinx_serialization_coreSerializationStrategy>)serializer value:(id _Nullable)value __attribute__((swift_name("encodeNullableSerializableValue(serializer:value:)")));

/**
 * Encodes the [value] of type [T] by delegating the encoding process to the given [serializer].
 * For example, `encodeInt` call is equivalent to delegating integer encoding to [Int.serializer][Int.Companion.serializer]:
 * `encodeSerializableValue(Int.serializer())`
 */
- (void)encodeSerializableValueSerializer:(id<SharedKitKotlinx_serialization_coreSerializationStrategy>)serializer value:(id _Nullable)value __attribute__((swift_name("encodeSerializableValue(serializer:value:)")));

/**
 * Encodes a 16-bit short value.
 * Corresponding kind is [PrimitiveKind.SHORT].
 */
- (void)encodeShortValue:(int16_t)value __attribute__((swift_name("encodeShort(value:)")));

/**
 * Encodes a string value.
 * Corresponding kind is [PrimitiveKind.STRING].
 */
- (void)encodeStringValue:(NSString *)value __attribute__((swift_name("encodeString(value:)")));

/**
 * Context of the current serialization process, including contextual and polymorphic serialization and,
 * potentially, a format-specific configuration.
 */
@property (readonly) SharedKitKotlinx_serialization_coreSerializersModule *serializersModule __attribute__((swift_name("serializersModule")));
@end


/**
 * Serial descriptor is an inherent property of [KSerializer] that describes the structure of the serializable type.
 * The structure of the serializable type is not only the characteristic of the type itself, but also of the serializer as well,
 * meaning that one type can have multiple descriptors that have completely different structures.
 *
 * For example, the class `class Color(val rgb: Int)` can have multiple serializable representations,
 * such as `{"rgb": 255}`, `"#0000FF"`, `[0, 0, 255]` and `{"red": 0, "green": 0, "blue": 255}`.
 * Representations are determined by serializers, and each such serializer has its own descriptor that identifies
 * each structure in a distinguishable and format-agnostic manner.
 *
 * ### Structure
 * Serial descriptor is identified by its [name][serialName] and consists of a kind, potentially empty set of
 * children elements, and additional metadata.
 *
 * * [serialName] uniquely identifies the descriptor (and the corresponding serializer) for non-generic types.
 *   For generic types, the actual type substitution is omitted from the string representation, and the name
 *   identifies the family of the serializers without type substitutions. However, type substitution is accounted for
 *   in [equals] and [hashCode] operations, meaning that descriptors of generic classes with the same name but different type
 *   arguments are not equal to each other.
 *   [serialName] is typically used to specify the type of the target class during serialization of polymorphic and sealed
 *   classes, for observability and diagnostics.
 * * [Kind][SerialKind] defines what this descriptor represents: primitive, enum, object, collection, etc.
 * * Children elements are represented as serial descriptors as well and define the structure of the type's elements.
 * * Metadata carries additional information, such as [nullability][nullable], [optionality][isElementOptional]
 *   and [serial annotations][getElementAnnotations].
 *
 * ### Usages
 * There are two general usages of the descriptors: THE serialization process and serialization introspection.
 *
 * #### Serialization
 * Serial descriptor is used as a bridge between decoders/encoders and serializers.
 * When asking for a next element, the serializer provides an expected descriptor to the decoder, and,
 * based on the descriptor content, the decoder decides how to parse its input.
 * In JSON, for example, when the encoder is asked to encode the next element and this element
 * is a subtype of [List], the encoder receives a descriptor with [StructureKind.LIST] and, based on that,
 * first writes an opening square bracket before writing the content of the list.
 *
 * Serial descriptor _encapsulates_ the structure of the data, so serializers can be free from
 * format-specific details. `ListSerializer` knows nothing about JSON and square brackets, providing
 * only the structure of the data and delegating encoding decision to the format itself.
 *
 * #### Introspection
 * Another usage of a serial descriptor is type introspection without its serialization.
 * Introspection can be used to check whether the given serializable class complies the
 * corresponding scheme and to generate JSON or ProtoBuf schema from the given class.
 *
 * ### Indices
 * Serial descriptor API operates with children indices.
 * For the fixed-size structures, such as regular classes, index is represented by a value in
 * the range from zero to [elementsCount] and represent and index of the property in this class.
 * Consequently, primitives do not have children and their element count is zero.
 *
 * For collections and maps indices do not have a fixed bound. Regular collections descriptors usually
 * have one element (`T`, maps have two, one for keys and one for values), but potentially unlimited
 * number of actual children values. Valid indices range is not known statically,
 * and implementations of such a descriptor should provide consistent and unbounded names and indices.
 *
 * In practice, for regular classes it is allowed to invoke `getElement*(index)` methods
 * with an index from `0` to [elementsCount] range and the element at the particular index corresponds to the
 * serializable property at the given position.
 * For collections and maps, index parameter for `getElement*(index)` methods should be non-negative and is effectively bounded
 * by the maximal number of collection/map elements.
 *
 * ### Thread-safety and mutability
 * Serial descriptor implementation should be immutable and, thus, thread-safe.
 *
 * ### Equality and caching
 * Serial descriptor can be used as a unique identifier for format-specific data or schemas and
 * this implies the following restrictions on its `equals` and `hashCode`:
 *
 * An [equals] implementation should use both [serialName] and elements structure.
 * Comparing [elementDescriptors] directly is discouraged,
 * because it may cause a stack overflow error, e.g., if a serializable class `T` contains elements of type `T`.
 * To avoid it, a serial descriptor implementation should compare only descriptors
 * of class' type parameters, in a way that `serializer<Box<Int>>().descriptor != serializer<Box<String>>().descriptor`.
 * If type parameters are equal, descriptor structure should be compared by using children elements
 * descriptors' [serialName]s, which correspond to class names
 * (do not confuse with elements' own names, which correspond to properties' names); and/or other [SerialDescriptor]
 * properties, such as [kind].
 * An example of [equals] implementation:
 * ```
 * if (this === other) return true
 * if (other::class != this::class) return false
 * if (serialName != other.serialName) return false
 * if (!typeParametersAreEqual(other)) return false
 * if (this.elementDescriptors().map { it.serialName } != other.elementDescriptors().map { it.serialName }) return false
 * return true
 * ```
 *
 * [hashCode] implementation should use the same properties for computing the result.
 *
 * ### User-defined serial descriptors
 * The best way to define a custom descriptor is to use [buildClassSerialDescriptor] builder function, where
 * for each serializable property the corresponding element is declared.
 *
 * Example:
 * ```
 * // Class with custom serializer and custom serial descriptor
 * class Data(
 *     val intField: Int, // This field is ignored by custom serializer
 *     val longField: Long, // This field is written as long, but in serialized form is named as "_longField"
 *     val stringList: List<String> // This field is written as regular list of strings
 * )
 *
 * // Descriptor for such class:
 * buildClassSerialDescriptor("my.package.Data") {
 *     // intField is deliberately ignored by serializer -- not present in the descriptor as well
 *     element<Long>("_longField") // longField is named as _longField
 *     element("stringField", listSerialDescriptor<String>())
 * }
 *
 * // Example of 'serialize' function for such descriptor
 * override fun serialize(encoder: Encoder, value: Data) {
 *     encoder.encodeStructure(descriptor) {
 *         encodeLongElement(descriptor, 0, value.longField) // Will be written as "_longField" because descriptor's child at index 0 says so
 *         encodeSerializableElement(descriptor, 1, ListSerializer(String.serializer()), value.stringList)
 *     }
 * }
 * ```
 *
 * For classes that are represented as a single primitive value, [PrimitiveSerialDescriptor] builder function can be used instead.
 *
 * ### Consistency violations
 * An implementation of [SerialDescriptor] should be consistent with the implementation of the corresponding [KSerializer].
 * Yet it is not type-checked statically, thus making it possible to declare a non-consistent implementation of descriptor and serializer.
 * In such cases, the behavior of an underlying format is unspecified and may lead to both runtime errors and encoding of
 * corrupted data that is impossible to decode back.
 *
 * ### Not for implementation
 *
 * `SerialDescriptor` interface should not be implemented in 3rd party libraries, as new methods
 * might be added to this interface when kotlinx.serialization adds support for new Kotlin features.
 * This interface is safe to use and construct via [buildClassSerialDescriptor], [PrimitiveSerialDescriptor], and `SerialDescriptor` factory function.
 *
 * @note annotations
 *   kotlin.SubclassOptInRequired(markerClass=[NormalClass(value=kotlinx/serialization/SealedSerializationApi)])
*/
__attribute__((swift_name("Kotlinx_serialization_coreSerialDescriptor")))
@protocol SharedKitKotlinx_serialization_coreSerialDescriptor
@required

/**
 * Returns serial annotations of the child element at the given [index].
 * This method differs from `getElementDescriptor(index).annotations` by reporting only
 * element-specific annotations:
 * ```
 * @Serializable
 * @OnClassSerialAnnotation
 * class Nested(...)
 *
 * @Serializable
 * class Outer(@OnPropertySerialAnnotation val nested: Nested)
 *
 * val outerDescriptor = Outer.serializer().descriptor
 *
 * outerDescriptor.getElementAnnotations(0) // Returns [@OnPropertySerialAnnotation]
 * outerDescriptor.getElementDescriptor(0).annotations // Returns [@OnClassSerialAnnotation]
 * ```
 * Only annotations marked with [SerialInfo] are added to the resulting list.
 *
 * @throws IndexOutOfBoundsException for an illegal [index] values.
 * @throws IllegalStateException if the current descriptor does not support children elements (e.g. is a primitive).
 */
- (NSArray<id<SharedKitKotlinAnnotation>> *)getElementAnnotationsIndex:(int32_t)index __attribute__((swift_name("getElementAnnotations(index:)")));

/**
 * Retrieves the descriptor of the child element for the given [index].
 * For the property of type `T` on the position `i`, `getElementDescriptor(i)` yields the same result
 * as for `T.serializer().descriptor`, if the serializer for this property is not explicitly overridden
 * with `@Serializable(with = ...`)`, [Polymorphic] or [Contextual].
 * This method can be used to completely introspect the type that the current descriptor describes.
 *
 * Example:
 * ```
 * @Serializable
 * @OnClassSerialAnnotation
 * class Nested(...)
 *
 * @Serializable
 * class Outer(val nested: Nested)
 *
 * val outerDescriptor = Outer.serializer().descriptor
 *
 * outerDescriptor.getElementDescriptor(0).serialName // Returns "Nested"
 * outerDescriptor.getElementDescriptor(0).annotations // Returns [@OnClassSerialAnnotation]
 * ```
 *
 * @throws IndexOutOfBoundsException for illegal [index] values.
 * @throws IllegalStateException if the current descriptor does not support children elements (e.g. is a primitive).
 */
- (id<SharedKitKotlinx_serialization_coreSerialDescriptor>)getElementDescriptorIndex:(int32_t)index __attribute__((swift_name("getElementDescriptor(index:)")));

/**
 * Returns an index in the children list of the given element by its name or [CompositeDecoder.UNKNOWN_NAME]
 * if there is no such element.
 * The resulting index, if it is not [CompositeDecoder.UNKNOWN_NAME], is guaranteed to be usable with [getElementName].
 *
 * Example:
 *
 * ```
 * @Serializable
 * class User(val name: String, val alias: String?)
 *
 * val userDescriptor = User.serializer().descriptor
 *
 * userDescriptor.getElementIndex("name") // Returns 0
 * userDescriptor.getElementIndex("alias") // Returns 1
 * userDescriptor.getElementIndex("lastName") // Returns CompositeDecoder.UNKNOWN_NAME = -3
 * ```
 *
 * @throws IllegalStateException if the current descriptor does not support children elements (e.g. is a primitive)
 */
- (int32_t)getElementIndexName:(NSString *)name __attribute__((swift_name("getElementIndex(name:)")));

/**
 * Returns a positional name of the child at the given [index].
 * Positional name represents a corresponding property name in the class, associated with
 * the current descriptor.
 *
 * Do not confuse with [serialName], which returns class name:
 *
 * ```
 * package my.app
 *
 * @Serializable
 * class User(val name: String)
 *
 * val userDescriptor = User.serializer().descriptor
 *
 * userDescriptor.serialName // Returns "my.app.User"
 * userDescriptor.getElementName(0) // Returns "name"
 * ```
 *
 * @throws IndexOutOfBoundsException for an illegal [index] values.
 * @throws IllegalStateException if the current descriptor does not support children elements (e.g. is a primitive)
 */
- (NSString *)getElementNameIndex:(int32_t)index __attribute__((swift_name("getElementName(index:)")));

/**
 * Whether the element at the given [index] is optional (can be absent in serialized form).
 * For generated descriptors, all elements that have a corresponding default parameter value are
 * marked as optional. Custom serializers can treat optional values in a serialization-specific manner
 * without a default parameters constraint.
 *
 * Example of optionality:
 * ```
 * @Serializable
 * class Holder(
 *     val a: Int, // isElementOptional(0) == false
 *     val b: Int?, // isElementOptional(1) == false
 *     val c: Int? = null, // isElementOptional(2) == true
 *     val d: List<Int>, // isElementOptional(3) == false
 *     val e: List<Int> = listOf(1), // isElementOptional(4) == true
 * )
 * ```
 * Returns `false` for valid indices of collections, maps, and enums.
 *
 * @throws IndexOutOfBoundsException for an illegal [index] values.
 * @throws IllegalStateException if the current descriptor does not support children elements (e.g. is a primitive).
 */
- (BOOL)isElementOptionalIndex:(int32_t)index __attribute__((swift_name("isElementOptional(index:)")));

/**
 * Returns serial annotations of the associated class.
 * Serial annotations can be used to specify additional metadata that may be used during serialization.
 * Only annotations marked with [SerialInfo] are added to the resulting list.
 *
 * Do not confuse with [getElementAnnotations]:
 * ```
 * @Serializable
 * @OnClassSerialAnnotation
 * class Nested(...)
 *
 * @Serializable
 * class Outer(@OnPropertySerialAnnotation val nested: Nested)
 *
 * val outerDescriptor = Outer.serializer().descriptor
 *
 * outerDescriptor.getElementAnnotations(0) // Returns [@OnPropertySerialAnnotation]
 * outerDescriptor.getElementDescriptor(0).annotations // Returns [@OnClassSerialAnnotation]
 * ```
 */
@property (readonly) NSArray<id<SharedKitKotlinAnnotation>> *annotations __attribute__((swift_name("annotations")));

/**
 * The number of elements this descriptor describes, besides from the class itself.
 * [elementsCount] describes the number of **semantic** elements, not the number
 * of actual fields/properties in the serialized form, even though they frequently match.
 *
 * For example, for the following class
 * `class Complex(val real: Long, val imaginary: Long)` the corresponding descriptor
 * and the serialized form both have two elements, while for `List<Int>`
 * the corresponding descriptor has a single element (`IntDescriptor`, the type of list element),
 * but from zero up to `Int.MAX_VALUE` values in the serialized form:
 *
 * ```
 * @Serializable
 * class Complex(val real: Long, val imaginary: Long)
 *
 * Complex.serializer().descriptor.elementsCount // Returns 2
 *
 * @Serializable
 * class OuterList(val list: List<Int>)
 *
 * OuterList.serializer().descriptor.getElementDescriptor(0).elementsCount // Returns 1
 * ```
 */
@property (readonly) int32_t elementsCount __attribute__((swift_name("elementsCount")));

/**
 * Returns `true` if this descriptor describes a serializable value class which underlying value
 * is serialized directly.
 *
 * This property is true for serializable `@JvmInline value` classes:
 * ```
 * @Serializable
 * class User(val name: Name)
 *
 * @Serializable
 * @JvmInline
 * value class Name(val value: String)
 *
 * User.serializer().descriptor.isInline // false
 * User.serializer().descriptor.getElementDescriptor(0).isInline // true
 * Name.serializer().descriptor.isInline // true
 * ```
 */
@property (readonly) BOOL isInline __attribute__((swift_name("isInline")));

/**
 * Whether the descriptor describes a nullable type.
 * Returns `true` if associated serializer can serialize/deserialize nullable elements of the described type.
 *
 * Example:
 *
 * ```
 * @Serializable
 * class User(val name: String, val alias: String?)
 *
 * val userDescriptor = User.serializer().descriptor
 *
 * userDescriptor.isNullable // Returns false
 * userDescriptor.getElementDescriptor(0).isNullable // Returns false
 * userDescriptor.getElementDescriptor(1).isNullable // Returns true
 * ```
 */
@property (readonly) BOOL isNullable __attribute__((swift_name("isNullable")));

/**
 * The kind of the serialized form that determines **the shape** of the serialized data.
 * Formats use serial kind to add and parse serializer-agnostic metadata to the result.
 *
 * For example, JSON format wraps [classes][StructureKind.CLASS] and [StructureKind.MAP] into
 * brackets, while ProtoBuf just serialize these types in separate ways.
 *
 * Kind should be consistent with the implementation, for example, if it is a [primitive][PrimitiveKind],
 * then its element count should be zero and vice versa.
 *
 * Example of introspecting kinds:
 *
 * ```
 * @Serializable
 * class User(val name: String)
 *
 * val userDescriptor = User.serializer().descriptor
 *
 * userDescriptor.kind // Returns StructureKind.CLASS
 * userDescriptor.getElementDescriptor(0).kind // Returns PrimitiveKind.STRING
 * ```
 */
@property (readonly) SharedKitKotlinx_serialization_coreSerialKind *kind __attribute__((swift_name("kind")));

/**
 * Serial name of the descriptor that identifies a pair of the associated serializer and target class.
 *
 * For generated and default serializers, the serial name is equal to the corresponding class's fully qualified name
 * or, if overridden, [SerialName].
 * Custom serializers should provide a unique serial name that identifies both the serializable class and
 * the serializer itself, ignoring type arguments if they are present, for example: `my.package.LongAsTrimmedString`.
 *
 * Do not confuse with [getElementName], which returns property name:
 *
 * ```
 * package my.app
 *
 * @Serializable
 * class User(val name: String)
 *
 * val userDescriptor = User.serializer().descriptor
 *
 * userDescriptor.serialName // Returns "my.app.User"
 * userDescriptor.getElementName(0) // Returns "name"
 * ```
 */
@property (readonly) NSString *serialName __attribute__((swift_name("serialName")));
@end


/**
 * Decoder is a core deserialization primitive that encapsulates the knowledge of the underlying
 * format and an underlying storage, exposing only structural methods to the deserializer, making it completely
 * format-agnostic. Deserialization process takes a decoder and asks him for a sequence of primitive elements,
 * defined by a deserializer serial form, while decoder knows how to retrieve these primitive elements from an actual format
 * representations.
 *
 * Decoder provides high-level API that operates with basic primitive types, collections
 * and nested structures. Internally, the decoder represents input storage, and operates with its state
 * and lower level format-specific details.
 *
 * To be more specific, serialization asks a decoder for a sequence of "give me an int, give me
 * a double, give me a list of strings and give me another object that is a nested int", while decoding
 * transforms this sequence into a format-specific commands such as "parse the part of the string until the next quotation mark
 * as an int to retrieve an int, parse everything within the next curly braces to retrieve elements of a nested object etc."
 *
 * The symmetric interface for the serialization process is [Encoder].
 *
 * ### Deserialization. Primitives
 *
 * If a class is represented as a single [primitive][PrimitiveKind] value in its serialized form,
 * then one of the `decode*` methods (e.g. [decodeInt]) can be used directly.
 *
 * ### Deserialization. Structured types
 *
 * If a class is represented as a structure or has multiple values in its serialized form,
 * `decode*` methods are not that helpful, because format may not require a strict order of data
 * (e.g. JSON or XML), do not allow working with collection types or establish structure boundaries.
 * All these capabilities are delegated to the [CompositeDecoder] interface with a more specific API surface.
 * To denote a structure start, [beginStructure] should be used.
 * ```
 * // Denote the structure start,
 * val composite = decoder.beginStructure(descriptor)
 * // Decode all elements within the structure using 'composite'
 * ...
 * // Denote the structure end
 * composite.endStructure(descriptor)
 * ```
 *
 * E.g. if the decoder belongs to JSON format, then [beginStructure] will parse an opening bracket
 * (`{` or `[`, depending on the descriptor kind), returning the [CompositeDecoder] that is aware of colon separator,
 * that should be read after each key-value pair, whilst [CompositeDecoder.endStructure] will parse a closing bracket.
 *
 * ### Exception guarantees
 *
 * For the regular exceptions, such as invalid input, missing control symbols or attributes, and unknown symbols,
 * [SerializationException] can be thrown by any decoder methods. It is recommended to declare a format-specific
 * subclass of [SerializationException] and throw it.
 *
 * ### Exception safety
 *
 * In general, catching [SerializationException] from any of `decode*` methods is not allowed and produces unspecified behavior.
 * After thrown exception, the current decoder is left in an arbitrary state, no longer suitable for further decoding.
 *
 * ### Format encapsulation
 *
 * For example, for the following deserializer:
 * ```
 * class StringHolder(val stringValue: String)
 *
 * object StringPairDeserializer : DeserializationStrategy<StringHolder> {
 *    override val descriptor = ...
 *
 *    override fun deserializer(decoder: Decoder): StringHolder {
 *        // Denotes start of the structure, StringHolder is not a "plain" data type
 *        val composite = decoder.beginStructure(descriptor)
 *        if (composite.decodeElementIndex(descriptor) != 0)
 *            throw MissingFieldException("Field 'stringValue' is missing")
 *        // Decode the nested string value
 *        val value = composite.decodeStringElement(descriptor, index = 0)
 *        // Denotes end of the structure
 *        composite.endStructure(descriptor)
 *    }
 * }
 * ```
 *
 * This deserializer does not know anything about the underlying data and will work with any properly-implemented decoder.
 * JSON, for example, parses an opening bracket `{` during the `beginStructure` call, checks that the next key
 * after this bracket is `stringValue` (using the descriptor), returns the value after the colon as string value
 * and parses closing bracket `}` during the `endStructure`.
 * XML would do roughly the same, but with different separators and parsing structures, while ProtoBuf
 * machinery could be completely different.
 * In any case, all these parsing details are encapsulated by a decoder.
 *
 * ### Decoder implementation
 *
 * While being strictly typed, an underlying format can transform actual types in the way it wants.
 * For example, a format can support only string types and encode/decode all primitives in a string form:
 * ```
 * StringFormatDecoder : Decoder {
 *
 *     ...
 *     override fun decodeDouble(): Double = decodeString().toDouble()
 *     override fun decodeInt(): Int = decodeString().toInt()
 *     ...
 * }
 * ```
 *
 * ### Not stable for inheritance
 *
 * `Decoder` interface is not stable for inheritance in 3rd-party libraries, as new methods
 * might be added to this interface or contracts of the existing methods can be changed.
 */
__attribute__((swift_name("Kotlinx_serialization_coreDecoder")))
@protocol SharedKitKotlinx_serialization_coreDecoder
@required

/**
 * Decodes the beginning of the nested structure in a serialized form
 * and returns [CompositeDecoder] responsible for decoding this very structure.
 *
 * Typically, classes, collections and maps are represented as a nested structure in a serialized form.
 * E.g. the following JSON
 * ```
 * {
 *     "a": 2,
 *     "b": { "nested": "c" }
 *     "c": [1, 2, 3],
 *     "d": null
 * }
 * ```
 * has three nested structures: the very beginning of the data, "b" value and "c" value.
 */
- (id<SharedKitKotlinx_serialization_coreCompositeDecoder>)beginStructureDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor __attribute__((swift_name("beginStructure(descriptor:)")));

/**
 * Decodes a boolean value.
 * Corresponding kind is [PrimitiveKind.BOOLEAN].
 */
- (BOOL)decodeBoolean __attribute__((swift_name("decodeBoolean()")));

/**
 * Decodes a single byte value.
 * Corresponding kind is [PrimitiveKind.BYTE].
 */
- (int8_t)decodeByte __attribute__((swift_name("decodeByte()")));

/**
 * Decodes a 16-bit unicode character value.
 * Corresponding kind is [PrimitiveKind.CHAR].
 */
- (unichar)decodeChar __attribute__((swift_name("decodeChar()")));

/**
 * Decodes a 64-bit IEEE 754 floating point value.
 * Corresponding kind is [PrimitiveKind.DOUBLE].
 */
- (double)decodeDouble __attribute__((swift_name("decodeDouble()")));

/**
 * Decodes a enum value and returns its index in [enumDescriptor] elements collection.
 * Corresponding kind is [SerialKind.ENUM].
 *
 * E.g. for the enum `enum class Letters { A, B, C, D }` and
 * underlying input "C", [decodeEnum] method should return `2` as a result.
 *
 * This method does not imply any restrictions on the input format,
 * the format is free to store the enum by its name, index, ordinal or any other enum representation.
 */
- (int32_t)decodeEnumEnumDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)enumDescriptor __attribute__((swift_name("decodeEnum(enumDescriptor:)")));

/**
 * Decodes a 32-bit IEEE 754 floating point value.
 * Corresponding kind is [PrimitiveKind.FLOAT].
 */
- (float)decodeFloat __attribute__((swift_name("decodeFloat()")));

/**
 * Returns [Decoder] for decoding an underlying type of a value class in an inline manner.
 * [descriptor] describes a target value class.
 *
 * Namely, for the `@Serializable @JvmInline value class MyInt(val my: Int)`, the following sequence is used:
 * ```
 * thisDecoder.decodeInline(MyInt.serializer().descriptor).decodeInt()
 * ```
 *
 * Current decoder may return any other instance of [Decoder] class, depending on the provided [descriptor].
 * For example, when this function is called on `Json` decoder with
 * `UInt.serializer().descriptor`, the returned decoder is able to decode unsigned integers.
 *
 * Note that this function returns [Decoder] instead of the [CompositeDecoder]
 * because value classes always have the single property.
 *
 * Calling [Decoder.beginStructure] on returned instance leads to an unspecified behavior and, in general, is prohibited.
 */
- (id<SharedKitKotlinx_serialization_coreDecoder>)decodeInlineDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor __attribute__((swift_name("decodeInline(descriptor:)")));

/**
 * Decodes a 32-bit integer value.
 * Corresponding kind is [PrimitiveKind.INT].
 */
- (int32_t)decodeInt __attribute__((swift_name("decodeInt()")));

/**
 * Decodes a 64-bit integer value.
 * Corresponding kind is [PrimitiveKind.LONG].
 */
- (int64_t)decodeLong __attribute__((swift_name("decodeLong()")));

/**
 * Returns `true` if the current value in decoder is not null, false otherwise.
 * This method is usually used to decode potentially nullable data:
 * ```
 * // Could be String? deserialize() method
 * public fun deserialize(decoder: Decoder): String? {
 *     if (decoder.decodeNotNullMark()) {
 *         return decoder.decodeString()
 *     } else {
 *         return decoder.decodeNull()
 *     }
 * }
 * ```
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (BOOL)decodeNotNullMark __attribute__((swift_name("decodeNotNullMark()")));

/**
 * Decodes the `null` value and returns it.
 *
 * It is expected that `decodeNotNullMark` was called
 * prior to `decodeNull` invocation and the case when it returned `true` was handled.
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (SharedKitKotlinNothing * _Nullable)decodeNull __attribute__((swift_name("decodeNull()")));

/**
 * Decodes the nullable value of type [T] by delegating the decoding process to the given [deserializer].
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (id _Nullable)decodeNullableSerializableValueDeserializer:(id<SharedKitKotlinx_serialization_coreDeserializationStrategy>)deserializer __attribute__((swift_name("decodeNullableSerializableValue(deserializer:)")));

/**
 * Decodes the value of type [T] by delegating the decoding process to the given [deserializer].
 * For example, `decodeInt` call is equivalent to delegating integer decoding to [Int.serializer][Int.Companion.serializer]:
 * `decodeSerializableValue(Int.serializer())`
 */
- (id _Nullable)decodeSerializableValueDeserializer:(id<SharedKitKotlinx_serialization_coreDeserializationStrategy>)deserializer __attribute__((swift_name("decodeSerializableValue(deserializer:)")));

/**
 * Decodes a 16-bit short value.
 * Corresponding kind is [PrimitiveKind.SHORT].
 */
- (int16_t)decodeShort __attribute__((swift_name("decodeShort()")));

/**
 * Decodes a string value.
 * Corresponding kind is [PrimitiveKind.STRING].
 */
- (NSString *)decodeString __attribute__((swift_name("decodeString()")));

/**
 * Context of the current serialization process, including contextual and polymorphic serialization and,
 * potentially, a format-specific configuration.
 */
@property (readonly) SharedKitKotlinx_serialization_coreSerializersModule *serializersModule __attribute__((swift_name("serializersModule")));
@end


/**
 * [CompositeEncoder] is a part of encoding process that is bound to a particular structured part of
 * the serialized form, described by the serial descriptor passed to [Encoder.beginStructure].
 *
 * All `encode*` methods have `index` and `serialDescriptor` parameters with a strict semantics and constraints:
 *   * `descriptor` is always the same as one used in [Encoder.beginStructure]. While this parameter may seem redundant,
 *      it is required for efficient serialization process to avoid excessive field spilling.
 *      If you are writing your own format, you can safely ignore this parameter and use one used in `beginStructure`
 *      for simplicity.
 *   * `index` of the element being encoded. This element at this index in the descriptor should be associated with
 *      the one being written.
 *
 * The symmetric interface for the deserialization process is [CompositeDecoder].
 *
 * ### Not stable for inheritance
 *
 * `CompositeEncoder` interface is not stable for inheritance in 3rd party libraries, as new methods
 * might be added to this interface or contracts of the existing methods can be changed.
 */
__attribute__((swift_name("Kotlinx_serialization_coreCompositeEncoder")))
@protocol SharedKitKotlinx_serialization_coreCompositeEncoder
@required

/**
 * Encodes a boolean [value] associated with an element at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.BOOLEAN] kind.
 */
- (void)encodeBooleanElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(BOOL)value __attribute__((swift_name("encodeBooleanElement(descriptor:index:value:)")));

/**
 * Encodes a single byte [value] associated with an element at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.BYTE] kind.
 */
- (void)encodeByteElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(int8_t)value __attribute__((swift_name("encodeByteElement(descriptor:index:value:)")));

/**
 * Encodes a 16-bit unicode character [value] associated with an element at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.CHAR] kind.
 */
- (void)encodeCharElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(unichar)value __attribute__((swift_name("encodeCharElement(descriptor:index:value:)")));

/**
 * Encodes a 64-bit IEEE 754 floating point [value] associated with an element
 * at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.DOUBLE] kind.
 */
- (void)encodeDoubleElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(double)value __attribute__((swift_name("encodeDoubleElement(descriptor:index:value:)")));

/**
 * Encodes a 32-bit IEEE 754 floating point [value] associated with an element
 * at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.FLOAT] kind.
 */
- (void)encodeFloatElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(float)value __attribute__((swift_name("encodeFloatElement(descriptor:index:value:)")));

/**
 * Returns [Encoder] for decoding an underlying type of a value class in an inline manner.
 * Serializable value class is described by the [child descriptor][SerialDescriptor.getElementDescriptor]
 * of given [descriptor] at [index].
 *
 * Namely, for the `@Serializable @JvmInline value class MyInt(val my: Int)`,
 * and `@Serializable class MyData(val myInt: MyInt)` the following sequence is used:
 * ```
 * thisEncoder.encodeInlineElement(MyData.serializer.descriptor, 0).encodeInt(my)
 * ```
 *
 * This method provides an opportunity for the optimization to avoid boxing of a carried value
 * and its invocation should be equivalent to the following:
 * ```
 * thisEncoder.encodeSerializableElement(MyData.serializer.descriptor, 0, MyInt.serializer(), myInt)
 * ```
 *
 * Current encoder may return any other instance of [Encoder] class, depending on provided descriptor.
 * For example, when this function is called on Json encoder with descriptor that has
 * `UInt.serializer().descriptor` at the given [index], the returned encoder is able
 * to encode unsigned integers.
 *
 * Note that this function returns [Encoder] instead of the [CompositeEncoder]
 * because value classes always have the single property.
 * Calling [Encoder.beginStructure] on returned instance leads to an unspecified behavior and, in general, is prohibited.
 *
 * @see Encoder.encodeInline
 * @see SerialDescriptor.getElementDescriptor
 */
- (id<SharedKitKotlinx_serialization_coreEncoder>)encodeInlineElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("encodeInlineElement(descriptor:index:)")));

/**
 * Encodes a 32-bit integer [value] associated with an element at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.INT] kind.
 */
- (void)encodeIntElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(int32_t)value __attribute__((swift_name("encodeIntElement(descriptor:index:value:)")));

/**
 * Encodes a 64-bit integer [value] associated with an element at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.LONG] kind.
 */
- (void)encodeLongElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(int64_t)value __attribute__((swift_name("encodeLongElement(descriptor:index:value:)")));

/**
 * Delegates nullable [value] encoding of the type [T] to the given [serializer].
 * [value] is associated with an element at the given [index] in [serial descriptor][descriptor].
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (void)encodeNullableSerializableElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index serializer:(id<SharedKitKotlinx_serialization_coreSerializationStrategy>)serializer value:(id _Nullable)value __attribute__((swift_name("encodeNullableSerializableElement(descriptor:index:serializer:value:)")));

/**
 * Delegates [value] encoding of the type [T] to the given [serializer].
 * [value] is associated with an element at the given [index] in [serial descriptor][descriptor].
 */
- (void)encodeSerializableElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index serializer:(id<SharedKitKotlinx_serialization_coreSerializationStrategy>)serializer value:(id _Nullable)value __attribute__((swift_name("encodeSerializableElement(descriptor:index:serializer:value:)")));

/**
 * Encodes a 16-bit short [value] associated with an element at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.SHORT] kind.
 */
- (void)encodeShortElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(int16_t)value __attribute__((swift_name("encodeShortElement(descriptor:index:value:)")));

/**
 * Encodes a string [value] associated with an element at the given [index] in [serial descriptor][descriptor].
 * The element at the given [index] should have [PrimitiveKind.STRING] kind.
 */
- (void)encodeStringElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index value:(NSString *)value __attribute__((swift_name("encodeStringElement(descriptor:index:value:)")));

/**
 * Denotes the end of the structure associated with current encoder.
 * For example, composite encoder of JSON format will write
 * a closing bracket in the underlying input and reduce the number of nesting for pretty printing.
 */
- (void)endStructureDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor __attribute__((swift_name("endStructure(descriptor:)")));

/**
 * Whether the format should encode values that are equal to the default values.
 * This method is used by plugin-generated serializers for properties with default values:
 * ```
 * @Serializable
 * class WithDefault(val int: Int = 42)
 * // serialize method
 * if (value.int != 42 || output.shouldEncodeElementDefault(serialDesc, 0)) {
 *    encoder.encodeIntElement(serialDesc, 0, value.int);
 * }
 * ```
 *
 * This method is never invoked for properties annotated with [EncodeDefault].
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (BOOL)shouldEncodeElementDefaultDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("shouldEncodeElementDefault(descriptor:index:)")));

/**
 * Context of the current serialization process, including contextual and polymorphic serialization and,
 * potentially, a format-specific configuration.
 */
@property (readonly) SharedKitKotlinx_serialization_coreSerializersModule *serializersModule __attribute__((swift_name("serializersModule")));
@end


/**
 * [SerializersModule] is a collection of serializers used by [ContextualSerializer] and [PolymorphicSerializer]
 * to override or provide serializers at the runtime, whereas at the compile-time they provided by the serialization plugin.
 * It can be considered as a map where serializers can be found using their statically known KClasses.
 *
 * To enable runtime serializers resolution, one of the special annotations must be used on target types
 * ([Polymorphic] or [Contextual]), and a serial module with serializers should be used during construction of [SerialFormat].
 *
 * Serializers module can be built with `SerializersModule {}` builder function.
 * Empty module can be obtained with `EmptySerializersModule()` factory function.
 *
 * @see Contextual
 * @see Polymorphic
 */
__attribute__((swift_name("Kotlinx_serialization_coreSerializersModule")))
@interface SharedKitKotlinx_serialization_coreSerializersModule : SharedKitBase

/**
 * Copies contents of this module to the given [collector].
 */
- (void)dumpToCollector:(id<SharedKitKotlinx_serialization_coreSerializersModuleCollector>)collector __attribute__((swift_name("dumpTo(collector:)")));

/**
 * Returns a contextual serializer associated with a given [kClass].
 * If given class has generic parameters and module has provider for [kClass],
 * [typeArgumentsSerializers] are used to create serializer.
 * This method is used in context-sensitive operations on a property marked with [Contextual] by a [ContextualSerializer].
 *
 * @see SerializersModuleBuilder.contextual
 */
- (id<SharedKitKotlinx_serialization_coreKSerializer> _Nullable)getContextualKClass:(id<SharedKitKotlinKClass>)kClass typeArgumentsSerializers:(NSArray<id<SharedKitKotlinx_serialization_coreKSerializer>> *)typeArgumentsSerializers __attribute__((swift_name("getContextual(kClass:typeArgumentsSerializers:)")));

/**
 * Returns a polymorphic serializer registered for a class of the given [value] in the scope of [baseClass].
 */
- (id<SharedKitKotlinx_serialization_coreSerializationStrategy> _Nullable)getPolymorphicBaseClass:(id<SharedKitKotlinKClass>)baseClass value:(id)value __attribute__((swift_name("getPolymorphic(baseClass:value:)")));

/**
 * Returns a polymorphic deserializer registered for a [serializedClassName] in the scope of [baseClass]
 * or default value constructed from [serializedClassName] if a default serializer provider was registered.
 */
- (id<SharedKitKotlinx_serialization_coreDeserializationStrategy> _Nullable)getPolymorphicBaseClass:(id<SharedKitKotlinKClass>)baseClass serializedClassName:(NSString * _Nullable)serializedClassName __attribute__((swift_name("getPolymorphic(baseClass:serializedClassName:)")));
@end

__attribute__((swift_name("KotlinAnnotation")))
@protocol SharedKitKotlinAnnotation
@required
@end


/**
 * Serial kind is an intrinsic property of [SerialDescriptor] that indicates how
 * the corresponding type is structurally represented by its serializer.
 *
 * Kind is used by serialization formats to determine how exactly the given type
 * should be serialized. For example, JSON format detects the kind of the value and,
 * depending on that, may write it as a plain value for primitive kinds, open a
 * curly brace '{' for class-like structures and square bracket '[' for list- and array- like structures.
 *
 * Kinds are used both during serialization, to serialize a value properly and statically, and
 * to introspect the type structure or build serialization schema.
 *
 * Kind should match the structure of the serialized form, not the structure of the corresponding Kotlin class.
 * Meaning that if serializable class `class IntPair(val left: Int, val right: Int)` is represented by the serializer
 * as a single `Long` value, its descriptor should have [PrimitiveKind.LONG] without nested elements even though the class itself
 * represents a structure with two primitive fields.
 */
__attribute__((swift_name("Kotlinx_serialization_coreSerialKind")))
@interface SharedKitKotlinx_serialization_coreSerialKind : SharedKitBase
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end


/**
 * [CompositeDecoder] is a part of decoding process that is bound to a particular structured part of
 * the serialized form, described by the serial descriptor passed to [Decoder.beginStructure].
 *
 * Typically, for unordered data, [CompositeDecoder] is used by a serializer withing a [decodeElementIndex]-based
 * loop that decodes all the required data one-by-one in any order and then terminates by calling [endStructure].
 * Please refer to [decodeElementIndex] for example of such loop.
 *
 * All `decode*` methods have `index` and `serialDescriptor` parameters with a strict semantics and constraints:
 *   * `descriptor` argument is always the same as one used in [Decoder.beginStructure].
 *   * `index` of the element being decoded. For [sequential][decodeSequentially] decoding, it is always a monotonic
 *      sequence from `0` to `descriptor.elementsCount` and for indexing-loop it is always an index that [decodeElementIndex]
 *      has returned from the last call.
 *
 * The symmetric interface for the serialization process is [CompositeEncoder].
 *
 * ### Not stable for inheritance
 *
 * `CompositeDecoder` interface is not stable for inheritance in 3rd party libraries, as new methods
 * might be added to this interface or contracts of the existing methods can be changed.
 */
__attribute__((swift_name("Kotlinx_serialization_coreCompositeDecoder")))
@protocol SharedKitKotlinx_serialization_coreCompositeDecoder
@required

/**
 * Decodes a boolean value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.BOOLEAN] kind.
 */
- (BOOL)decodeBooleanElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeBooleanElement(descriptor:index:)")));

/**
 * Decodes a single byte value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.BYTE] kind.
 */
- (int8_t)decodeByteElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeByteElement(descriptor:index:)")));

/**
 * Decodes a 16-bit unicode character value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.CHAR] kind.
 */
- (unichar)decodeCharElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeCharElement(descriptor:index:)")));

/**
 * Method to decode collection size that may be called before the collection decoding.
 * Collection type includes [Collection], [Map] and [Array] (including primitive arrays).
 * Method can return `-1` if the size is not known in advance, though for [sequential decoding][decodeSequentially]
 * knowing precise size is a mandatory requirement.
 */
- (int32_t)decodeCollectionSizeDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor __attribute__((swift_name("decodeCollectionSize(descriptor:)")));

/**
 * Decodes a 64-bit IEEE 754 floating point value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.DOUBLE] kind.
 */
- (double)decodeDoubleElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeDoubleElement(descriptor:index:)")));

/**
 *  Decodes the index of the next element to be decoded.
 *  Index represents a position of the current element in the serial descriptor element that can be found
 *  with [SerialDescriptor.getElementIndex].
 *
 *  If this method returns non-negative index, the caller should call one of the `decode*Element` methods
 *  with a resulting index.
 *  Apart from positive values, this method can return [DECODE_DONE] to indicate that no more elements
 *  are left or [UNKNOWN_NAME] to indicate that symbol with an unknown name was encountered.
 *
 * Example of usage:
 * ```
 * class MyPair(i: Int, d: Double)
 *
 * object MyPairSerializer : KSerializer<MyPair> {
 *     // ... other methods omitted
 *
 *    fun deserialize(decoder: Decoder): MyPair {
 *        val composite = decoder.beginStructure(descriptor)
 *        var i: Int? = null
 *        var d: Double? = null
 *        while (true) {
 *            when (val index = composite.decodeElementIndex(descriptor)) {
 *                0 -> i = composite.decodeIntElement(descriptor, 0)
 *                1 -> d = composite.decodeDoubleElement(descriptor, 1)
 *                DECODE_DONE -> break // Input is over
 *                else -> error("Unexpected index: $index)
 *            }
 *        }
 *        composite.endStructure(descriptor)
 *        require(i != null && d != null)
 *        return MyPair(i, d)
 *    }
 * }
 * ```
 * This example is a rough equivalent of what serialization plugin generates for serializable pair class.
 *
 * The need in such a loop comes from unstructured nature of most serialization formats.
 * For example, JSON for the following input `{"d": 2.0, "i": 1}`, will first read `d` key with index `1`
 * and only after `i` with the index `0`.
 *
 * A potential implementation of this method for JSON format can be the following:
 * ```
 * fun decodeElementIndex(descriptor: SerialDescriptor): Int {
 *     // Ignore arrays
 *     val nextKey: String? = myStringJsonParser.nextKey()
 *     if (nextKey == null) return DECODE_DONE
 *     return descriptor.getElementIndex(nextKey) // getElementIndex can return UNKNOWN_NAME
 * }
 * ```
 *
 * If [decodeSequentially] returns `true`, the caller might skip calling this method.
 */
- (int32_t)decodeElementIndexDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor __attribute__((swift_name("decodeElementIndex(descriptor:)")));

/**
 * Decodes a 32-bit IEEE 754 floating point value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.FLOAT] kind.
 */
- (float)decodeFloatElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeFloatElement(descriptor:index:)")));

/**
 * Returns [Decoder] for decoding an underlying type of a value class in an inline manner.
 * Serializable value class is described by the [child descriptor][SerialDescriptor.getElementDescriptor]
 * of given [descriptor] at [index].
 *
 * Namely, for the `@Serializable @JvmInline value class MyInt(val my: Int)`,
 * and `@Serializable class MyData(val myInt: MyInt)` the following sequence is used:
 * ```
 * thisDecoder.decodeInlineElement(MyData.serializer().descriptor, 0).decodeInt()
 * ```
 *
 * This method provides an opportunity for the optimization to avoid boxing of a carried value
 * and its invocation should be equivalent to the following:
 * ```
 * thisDecoder.decodeSerializableElement(MyData.serializer.descriptor, 0, MyInt.serializer())
 * ```
 *
 * Current decoder may return any other instance of [Decoder] class, depending on the provided descriptor.
 * For example, when this function is called on `Json` decoder with descriptor that has
 * `UInt.serializer().descriptor` at the given [index], the returned decoder is able
 * to decode unsigned integers.
 *
 * Note that this function returns [Decoder] instead of the [CompositeDecoder]
 * because value classes always have the single property.
 * Calling [Decoder.beginStructure] on returned instance leads to an unspecified behavior and, in general, is prohibited.
 *
 * @see Decoder.decodeInline
 * @see SerialDescriptor.getElementDescriptor
 */
- (id<SharedKitKotlinx_serialization_coreDecoder>)decodeInlineElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeInlineElement(descriptor:index:)")));

/**
 * Decodes a 32-bit integer value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.INT] kind.
 */
- (int32_t)decodeIntElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeIntElement(descriptor:index:)")));

/**
 * Decodes a 64-bit integer value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.LONG] kind.
 */
- (int64_t)decodeLongElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeLongElement(descriptor:index:)")));

/**
 * Decodes nullable value of the type [T] with the given [deserializer].
 *
 * If value at given [index] was already decoded with previous [decodeSerializableElement] call with the same index,
 * [previousValue] would contain a previously decoded value.
 * This parameter can be used to aggregate multiple values of the given property to the only one.
 * Implementation can safely ignore it and return a new value, efficiently using 'the last one wins' strategy,
 * or apply format-specific aggregating strategies, e.g. appending scattered Protobuf lists to a single one.
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (id _Nullable)decodeNullableSerializableElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index deserializer:(id<SharedKitKotlinx_serialization_coreDeserializationStrategy>)deserializer previousValue:(id _Nullable)previousValue __attribute__((swift_name("decodeNullableSerializableElement(descriptor:index:deserializer:previousValue:)")));

/**
 * Checks whether the current decoder supports strictly ordered decoding of the data
 * without calling to [decodeElementIndex].
 * If the method returns `true`, the caller might skip [decodeElementIndex] calls
 * and start invoking `decode*Element` directly, incrementing the index of the element one by one.
 * This method can be called by serializers (either generated or user-defined) as a performance optimization,
 * but there is no guarantee that the method will be ever called. Practically, it means that implementations
 * that may benefit from sequential decoding should also support a regular [decodeElementIndex]-based decoding as well.
 *
 * Example of usage:
 * ```
 * class MyPair(i: Int, d: Double)
 *
 * object MyPairSerializer : KSerializer<MyPair> {
 *     // ... other methods omitted
 *
 *    fun deserialize(decoder: Decoder): MyPair {
 *        val composite = decoder.beginStructure(descriptor)
 *        if (composite.decodeSequentially()) {
 *            val i = composite.decodeIntElement(descriptor, index = 0) // Mind the sequential indexing
 *            val d = composite.decodeIntElement(descriptor, index = 1)
 *            composite.endStructure(descriptor)
 *            return MyPair(i, d)
 *        } else {
 *            // Fallback to `decodeElementIndex` loop, refer to its documentation for details
 *        }
 *    }
 * }
 * ```
 * This example is a rough equivalent of what serialization plugin generates for serializable pair class.
 *
 * Sequential decoding is a performance optimization for formats with strictly ordered schema,
 * usually binary ones. Regular formats such as JSON or ProtoBuf cannot use this optimization,
 * because e.g. in the latter example, the same data can be represented both as
 * `{"i": 1, "d": 1.0}` and `{"d": 1.0, "i": 1}` (thus, unordered).
 *
 * @note annotations
 *   kotlinx.serialization.ExperimentalSerializationApi
*/
- (BOOL)decodeSequentially __attribute__((swift_name("decodeSequentially()")));

/**
 * Decodes value of the type [T] with the given [deserializer].
 *
 * Implementations of [CompositeDecoder] may use their format-specific deserializers
 * for particular data types, e.g. handle [ByteArray] specifically if format is binary.
 *
 * If value at given [index] was already decoded with previous [decodeSerializableElement] call with the same index,
 * [previousValue] would contain a previously decoded value.
 * This parameter can be used to aggregate multiple values of the given property to the only one.
 * Implementation can safely ignore it and return a new value, effectively using 'the last one wins' strategy,
 * or apply format-specific aggregating strategies, e.g. appending scattered Protobuf lists to a single one.
 */
- (id _Nullable)decodeSerializableElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index deserializer:(id<SharedKitKotlinx_serialization_coreDeserializationStrategy>)deserializer previousValue:(id _Nullable)previousValue __attribute__((swift_name("decodeSerializableElement(descriptor:index:deserializer:previousValue:)")));

/**
 * Decodes a 16-bit short value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.SHORT] kind.
 */
- (int16_t)decodeShortElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeShortElement(descriptor:index:)")));

/**
 * Decodes a string value from the underlying input.
 * The resulting value is associated with the [descriptor] element at the given [index].
 * The element at the given index should have [PrimitiveKind.STRING] kind.
 */
- (NSString *)decodeStringElementDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor index:(int32_t)index __attribute__((swift_name("decodeStringElement(descriptor:index:)")));

/**
 * Denotes the end of the structure associated with current decoder.
 * For example, composite decoder of JSON format will expect (and parse)
 * a closing bracket in the underlying input.
 */
- (void)endStructureDescriptor:(id<SharedKitKotlinx_serialization_coreSerialDescriptor>)descriptor __attribute__((swift_name("endStructure(descriptor:)")));

/**
 * Context of the current decoding process, including contextual and polymorphic serialization and,
 * potentially, a format-specific configuration.
 */
@property (readonly) SharedKitKotlinx_serialization_coreSerializersModule *serializersModule __attribute__((swift_name("serializersModule")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KotlinNothing")))
@interface SharedKitKotlinNothing : SharedKitBase
@end


/**
 * [SerializersModuleCollector] can introspect and accumulate content of any [SerializersModule] via [SerializersModule.dumpTo],
 * using a visitor-like pattern: [contextual] and [polymorphic] functions are invoked for each registered serializer.
 */
__attribute__((swift_name("Kotlinx_serialization_coreSerializersModuleCollector")))
@protocol SharedKitKotlinx_serialization_coreSerializersModuleCollector
@required

/**
 * Accept a provider, associated with generic [kClass] for contextual serialization.
 */
- (void)contextualKClass:(id<SharedKitKotlinKClass>)kClass provider:(id<SharedKitKotlinx_serialization_coreKSerializer> (^)(NSArray<id<SharedKitKotlinx_serialization_coreKSerializer>> *))provider __attribute__((swift_name("contextual(kClass:provider:)")));

/**
 * Accept a serializer, associated with [kClass] for contextual serialization.
 */
- (void)contextualKClass:(id<SharedKitKotlinKClass>)kClass serializer:(id<SharedKitKotlinx_serialization_coreKSerializer>)serializer __attribute__((swift_name("contextual(kClass:serializer:)")));

/**
 * Accept a serializer, associated with [actualClass] for polymorphic serialization.
 */
- (void)polymorphicBaseClass:(id<SharedKitKotlinKClass>)baseClass actualClass:(id<SharedKitKotlinKClass>)actualClass actualSerializer:(id<SharedKitKotlinx_serialization_coreKSerializer>)actualSerializer __attribute__((swift_name("polymorphic(baseClass:actualClass:actualSerializer:)")));

/**
 * Accept a default deserializer provider, associated with the [baseClass] for polymorphic deserialization.
 *
 * This function affect only deserialization process. To avoid confusion, it was deprecated and replaced with [polymorphicDefaultDeserializer].
 * To affect serialization process, use [SerializersModuleCollector.polymorphicDefaultSerializer].
 *
 * [defaultDeserializerProvider] is invoked when no polymorphic serializers associated with the `className`
 * in the scope of [baseClass] were found. `className` could be `null` for formats that support nullable class discriminators
 * (currently only `Json` with `useArrayPolymorphism` set to `false`).
 *
 * [defaultDeserializerProvider] can be stateful and lookup a serializer for the missing type dynamically.
 *
 * @see SerializersModuleCollector.polymorphicDefaultDeserializer
 * @see SerializersModuleCollector.polymorphicDefaultSerializer
 */
- (void)polymorphicDefaultBaseClass:(id<SharedKitKotlinKClass>)baseClass defaultDeserializerProvider:(id<SharedKitKotlinx_serialization_coreDeserializationStrategy> _Nullable (^)(NSString * _Nullable))defaultDeserializerProvider __attribute__((swift_name("polymorphicDefault(baseClass:defaultDeserializerProvider:)"))) __attribute__((deprecated("Deprecated in favor of function with more precise name: polymorphicDefaultDeserializer")));

/**
 * Accept a default deserializer provider, associated with the [baseClass] for polymorphic deserialization.
 * [defaultDeserializerProvider] is invoked when no polymorphic serializers associated with the `className`
 * in the scope of [baseClass] were found. `className` could be `null` for formats that support nullable class discriminators
 * (currently only `Json` with `useArrayPolymorphism` set to `false`).
 *
 * Default deserializers provider affects only deserialization process. Serializers are accepted in the
 * [SerializersModuleCollector.polymorphicDefaultSerializer] method.
 *
 * [defaultDeserializerProvider] can be stateful and lookup a serializer for the missing type dynamically.
 */
- (void)polymorphicDefaultDeserializerBaseClass:(id<SharedKitKotlinKClass>)baseClass defaultDeserializerProvider:(id<SharedKitKotlinx_serialization_coreDeserializationStrategy> _Nullable (^)(NSString * _Nullable))defaultDeserializerProvider __attribute__((swift_name("polymorphicDefaultDeserializer(baseClass:defaultDeserializerProvider:)")));

/**
 * Accept a default serializer provider, associated with the [baseClass] for polymorphic serialization.
 * [defaultSerializerProvider] is invoked when no polymorphic serializers for `value` in the scope of [baseClass] were found.
 *
 * Default serializers provider affects only serialization process. Deserializers are accepted in the
 * [SerializersModuleCollector.polymorphicDefaultDeserializer] method.
 *
 * [defaultSerializerProvider] can be stateful and lookup a serializer for the missing type dynamically.
 */
- (void)polymorphicDefaultSerializerBaseClass:(id<SharedKitKotlinKClass>)baseClass defaultSerializerProvider:(id<SharedKitKotlinx_serialization_coreSerializationStrategy> _Nullable (^)(id))defaultSerializerProvider __attribute__((swift_name("polymorphicDefaultSerializer(baseClass:defaultSerializerProvider:)")));
@end

__attribute__((swift_name("KotlinKDeclarationContainer")))
@protocol SharedKitKotlinKDeclarationContainer
@required
@end

__attribute__((swift_name("KotlinKAnnotatedElement")))
@protocol SharedKitKotlinKAnnotatedElement
@required
@end


/**
 * @note annotations
 *   kotlin.SinceKotlin(version="1.1")
*/
__attribute__((swift_name("KotlinKClassifier")))
@protocol SharedKitKotlinKClassifier
@required
@end

__attribute__((swift_name("KotlinKClass")))
@protocol SharedKitKotlinKClass <SharedKitKotlinKDeclarationContainer, SharedKitKotlinKAnnotatedElement, SharedKitKotlinKClassifier>
@required

/**
 * @note annotations
 *   kotlin.SinceKotlin(version="1.1")
*/
- (BOOL)isInstanceValue:(id _Nullable)value __attribute__((swift_name("isInstance(value:)")));
@property (readonly) NSString * _Nullable qualifiedName __attribute__((swift_name("qualifiedName")));
@property (readonly) NSString * _Nullable simpleName __attribute__((swift_name("simpleName")));
@end

#pragma pop_macro("_Nullable_result")
#pragma clang diagnostic pop
NS_ASSUME_NONNULL_END
