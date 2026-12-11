package eu.mokrzycki.viewowl.core.data

import eu.mokrzycki.viewowl.core.data.update.GitHubUpdateRepository
import eu.mokrzycki.viewowl.core.data.update.UpdateRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindInspectionRepository(impl: InMemoryInspectionRepository): InspectionRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SharedPrefsSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAppInfoRepository(impl: AndroidAppInfoRepository): AppInfoRepository

    @Binds
    @Singleton
    abstract fun bindDeviceInfoProvider(impl: AndroidDeviceInfoProvider): DeviceInfoProvider

    @Binds
    @Singleton
    abstract fun bindAccessibilityStatusChecker(impl: AndroidAccessibilityStatusChecker): AccessibilityStatusChecker

    @Binds
    @Singleton
    abstract fun bindUpdateRepository(impl: GitHubUpdateRepository): UpdateRepository
}
