package com.audionode.mobile.di

import com.audionode.mobile.network.AudioSender
import com.audionode.mobile.network.UdpAudioSender
import com.audionode.mobile.settings.DataStoreSettingsRepository
import com.audionode.mobile.settings.SettingsRepository
import com.audionode.mobile.stream.DefaultStreamingManager
import com.audionode.mobile.stream.StreamingManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        dataStoreSettingsRepository: DataStoreSettingsRepository
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAudioSender(
        udpAudioSender: UdpAudioSender
    ): AudioSender

    @Binds
    @Singleton
    abstract fun bindStreamingManager(
        defaultStreamingManager: DefaultStreamingManager
    ): StreamingManager
}
