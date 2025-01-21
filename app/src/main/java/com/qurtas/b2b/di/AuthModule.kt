package com.qurtas.b2b.di

import android.content.Context
import com.qurtas.b2b.authRepo.AuthRepository
import com.qurtas.b2b.utils.NetworkConnectionInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Singleton
    @Provides
    fun providesContext(@ApplicationContext context: Context) = context

    @Singleton
    @Provides
    fun providesNetworkInterceptor(@ApplicationContext context: Context) =
        NetworkConnectionInterceptor(context)

    @Singleton
    @Provides
    fun providesMainRepository(networkConnectionInterceptor: NetworkConnectionInterceptor) =
        AuthRepository(networkConnectionInterceptor)
}