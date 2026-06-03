package com.jellyfin.material.di

import android.content.Context
import com.jellyfin.material.api.ApiClient
import com.jellyfin.material.api.JellyfinApi
import com.jellyfin.material.util.SessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSessionManager(@ApplicationContext context: Context): SessionManager =
        SessionManager(context)

    @Provides
    fun provideJellyfinApi(sessionManager: SessionManager): JellyfinApi {
        val serverUrl = runBlocking { sessionManager.serverUrl.first() } ?: "http://localhost:8096"
        val token = runBlocking { sessionManager.accessToken.first() }
        return ApiClient.create(serverUrl, token)
    }
}
