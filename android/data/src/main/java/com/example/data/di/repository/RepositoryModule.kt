package com.example.data.di.repository

import com.example.core.auth.TokenStorage
import com.example.data.datasource.AuthRemoteDataSource
import com.example.data.datasource.CheckSystemHealthRemoteDataSource
import com.example.data.datasource.DeviceCalendarLocalDataSource
import com.example.data.datasource.OnboardingLocalDataSource
import com.example.data.datasource.NotificationRemoteDataSource
import com.example.data.datasource.SettingRemoteDataSource
import com.example.data.datasource.SpiritRemoteDataSource
import com.example.data.datasource.SupportRemoteDataSource
import com.example.data.datasource.TaskFileLocalDataSource
import com.example.data.datasource.TaskRemoteDataSource
import com.example.data.repository.AuthRepositoryImpl
import com.example.data.repository.CheckSystemHealthRepositoryImpl
import com.example.data.repository.CurrencyRepositoryImpl
import com.example.data.repository.DecorationRepositoryImpl
import com.example.data.repository.DeviceCalendarRepositoryImpl
import com.example.data.repository.DisplaySettingRepositoryImpl
import com.example.data.repository.OnboardingRepositoryImpl
import com.example.data.repository.NotificationRepositoryImpl
import com.example.data.repository.NotificationSettingRepositoryImpl
import com.example.data.repository.SpiritRepositoryImpl
import com.example.data.repository.SupportRepositoryImpl
import com.example.data.repository.TaskFileRepositoryImpl
import com.example.data.repository.TaskRepositoryImpl
import com.example.data.repository.TaskSearchRepositoryImpl
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.CheckSystemHealthRepository
import com.example.domain.repository.CurrencyRepository
import com.example.domain.repository.DecorationRepository
import com.example.domain.repository.DeviceCalendarRepository
import com.example.domain.repository.DisplaySettingRepository
import com.example.domain.repository.OnboardingRepository
import com.example.domain.repository.NotificationRepository
import com.example.domain.repository.NotificationSettingRepository
import com.example.domain.repository.SpiritRepository
import com.example.domain.repository.SupportRepository
import com.example.domain.repository.TaskFileRepository
import com.example.domain.repository.TaskRepository
import com.example.domain.repository.TaskSearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun provideHealthCheckRepository(
        checkSystemHealthRemoteDataSource: CheckSystemHealthRemoteDataSource
    ): CheckSystemHealthRepository = CheckSystemHealthRepositoryImpl(checkSystemHealthRemoteDataSource)

    @Provides
    @Singleton
    fun provideTaskRepository(
        taskRemoteDataSource: TaskRemoteDataSource
    ): TaskRepository = TaskRepositoryImpl(taskRemoteDataSource)

    @Provides
    @Singleton
    fun provideAuthRepository(
        authRemoteDataSource: AuthRemoteDataSource,
        tokenStorage: TokenStorage
    ): AuthRepository = AuthRepositoryImpl(authRemoteDataSource, tokenStorage)

    @Provides
    @Singleton
    fun provideNotificationRepository(
        notificationRemoteDataSource: NotificationRemoteDataSource
    ): NotificationRepository = NotificationRepositoryImpl(notificationRemoteDataSource)

    @Provides
    @Singleton
    fun provideDisplaySettingRepository(
        settingRemoteDataSource: SettingRemoteDataSource
    ): DisplaySettingRepository = DisplaySettingRepositoryImpl(settingRemoteDataSource)

    @Provides
    @Singleton
    fun provideNotificationSettingRepository(
        settingRemoteDataSource: SettingRemoteDataSource
    ): NotificationSettingRepository = NotificationSettingRepositoryImpl(settingRemoteDataSource)

    @Provides
    @Singleton
    fun provideSpiritRepository(
        spiritRemoteDataSource: SpiritRemoteDataSource
    ): SpiritRepository = SpiritRepositoryImpl(spiritRemoteDataSource)

    @Provides
    @Singleton
    fun provideDecorationRepository(
        spiritRemoteDataSource: SpiritRemoteDataSource
    ): DecorationRepository = DecorationRepositoryImpl(spiritRemoteDataSource)

    @Provides
    @Singleton
    fun provideCurrencyRepository(
        spiritRemoteDataSource: SpiritRemoteDataSource
    ): CurrencyRepository = CurrencyRepositoryImpl(spiritRemoteDataSource)

    @Provides
    @Singleton
    fun provideTaskSearchRepository(
        taskRemoteDataSource: TaskRemoteDataSource
    ): TaskSearchRepository = TaskSearchRepositoryImpl(taskRemoteDataSource)

    @Provides
    @Singleton
    fun provideSupportRepository(
        supportRemoteDataSource: SupportRemoteDataSource
    ): SupportRepository = SupportRepositoryImpl(supportRemoteDataSource)

    @Provides
    @Singleton
    fun provideDeviceCalendarRepository(
        deviceCalendarLocalDataSource: DeviceCalendarLocalDataSource
    ): DeviceCalendarRepository = DeviceCalendarRepositoryImpl(deviceCalendarLocalDataSource)

    @Provides
    @Singleton
    fun provideTaskFileRepository(
        taskFileLocalDataSource: TaskFileLocalDataSource
    ): TaskFileRepository = TaskFileRepositoryImpl(taskFileLocalDataSource)

    @Provides
    @Singleton
    fun provideOnboardingRepository(
        onboardingLocalDataSource: OnboardingLocalDataSource
    ): OnboardingRepository = OnboardingRepositoryImpl(onboardingLocalDataSource)
}
