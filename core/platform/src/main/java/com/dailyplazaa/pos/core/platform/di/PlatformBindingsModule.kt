package com.dailyplazaa.pos.core.platform.di

import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.AppIntegrityPort
import com.dailyplazaa.pos.core.domain.ports.BarcodeProductLookupPort
import com.dailyplazaa.pos.core.domain.ports.BarcodeScannerPort
import com.dailyplazaa.pos.core.domain.ports.CrashReporterPort
import com.dailyplazaa.pos.core.domain.ports.EntitlementPort
import com.dailyplazaa.pos.core.domain.ports.LocationLookupPort
import com.dailyplazaa.pos.core.domain.ports.MediaPickerPort
import com.dailyplazaa.pos.core.domain.ports.PerformanceMonitorPort
import com.dailyplazaa.pos.core.domain.ports.ProductImagePort
import com.dailyplazaa.pos.core.domain.ports.RemoteConfigPort
import com.dailyplazaa.pos.core.domain.ports.ShareExportPort
import com.dailyplazaa.pos.core.domain.promo.PromoExtensionPort
import com.dailyplazaa.pos.core.domain.promo.SocialPostReachabilityVerifier
import com.dailyplazaa.pos.core.platform.promo.FirebasePromoExtensionAdapter
import com.dailyplazaa.pos.core.platform.promo.HttpHeadSocialReachabilityVerifier
import com.dailyplazaa.pos.core.platform.promo.YouTubeOEmbedReachabilityVerifier
import com.dailyplazaa.pos.core.platform.intents.AndroidIntentShareAdapter
import com.dailyplazaa.pos.core.platform.intents.AndroidLocationAdapter
import com.dailyplazaa.pos.core.platform.intents.MediaStorageAdapter
import com.dailyplazaa.pos.core.platform.observability.FirebaseAnalyticsAdapter
import com.dailyplazaa.pos.core.platform.observability.FirebaseCrashlyticsAdapter
import com.dailyplazaa.pos.core.platform.observability.FirebasePerfAdapter
import com.dailyplazaa.pos.core.platform.observability.FirebaseRemoteConfigAdapter
import com.dailyplazaa.pos.core.platform.play.FreeEntitlementAdapter
import com.dailyplazaa.pos.core.platform.play.PlayIntegrityAdapter
import com.dailyplazaa.pos.core.platform.scanner.BeepSoundPlayer
import com.dailyplazaa.pos.core.platform.scanner.OpenFoodFactsBarcodeLookupAdapter
import com.dailyplazaa.pos.core.platform.scanner.ProductImageStorageAdapter
import dagger.Binds
import dagger.multibindings.IntoSet
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlatformBindingsModule {
    @Binds @Singleton abstract fun bindCrashReporter(impl: FirebaseCrashlyticsAdapter): CrashReporterPort
    @Binds @Singleton abstract fun bindAnalytics(impl: FirebaseAnalyticsAdapter): AnalyticsPort
    @Binds @Singleton abstract fun bindPerf(impl: FirebasePerfAdapter): PerformanceMonitorPort
    @Binds @Singleton abstract fun bindRemoteConfig(impl: FirebaseRemoteConfigAdapter): RemoteConfigPort
    @Binds @Singleton abstract fun bindIntegrity(impl: PlayIntegrityAdapter): AppIntegrityPort
    @Binds @Singleton abstract fun bindEntitlement(impl: FreeEntitlementAdapter): EntitlementPort
    @Binds @Singleton abstract fun bindShareExport(impl: AndroidIntentShareAdapter): ShareExportPort
    @Binds @Singleton abstract fun bindMediaPicker(impl: MediaStorageAdapter): MediaPickerPort
    @Binds @Singleton abstract fun bindBarcodeBeep(impl: BeepSoundPlayer): BarcodeScannerPort
    @Binds @Singleton abstract fun bindBarcodeProductLookup(impl: OpenFoodFactsBarcodeLookupAdapter): BarcodeProductLookupPort
    @Binds @Singleton abstract fun bindProductImage(impl: ProductImageStorageAdapter): ProductImagePort
    @Binds @Singleton abstract fun bindLocationLookup(impl: AndroidLocationAdapter): LocationLookupPort
    @Binds @Singleton abstract fun bindPromoExtension(impl: FirebasePromoExtensionAdapter): PromoExtensionPort
    @Binds @IntoSet abstract fun bindYouTubeReachabilityVerifier(impl: YouTubeOEmbedReachabilityVerifier): SocialPostReachabilityVerifier
    @Binds @IntoSet abstract fun bindHttpHeadReachabilityVerifier(impl: HttpHeadSocialReachabilityVerifier): SocialPostReachabilityVerifier
}
