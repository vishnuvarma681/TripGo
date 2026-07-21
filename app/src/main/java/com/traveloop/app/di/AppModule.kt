package com.traveloop.app.di

import android.content.Context
import com.traveloop.app.data.auth.AuthService
import com.traveloop.app.data.auth.DynamicAuthService
import com.traveloop.app.data.local.ActivityDao
import com.traveloop.app.data.local.PackingDao
import com.traveloop.app.data.local.StopDao
import com.traveloop.app.data.local.TraveloopDatabase
import com.traveloop.app.data.local.TripDao
import com.traveloop.app.data.repository.TripRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TraveloopDatabase {
        return TraveloopDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideTripDao(db: TraveloopDatabase): TripDao = db.tripDao()

    @Provides
    @Singleton
    fun provideStopDao(db: TraveloopDatabase): StopDao = db.stopDao()

    @Provides
    @Singleton
    fun provideActivityDao(db: TraveloopDatabase): ActivityDao = db.activityDao()

    @Provides
    @Singleton
    fun providePackingDao(db: TraveloopDatabase): PackingDao = db.packingDao()

    @Provides
    @Singleton
    fun provideTripRepository(
        tripDao: TripDao,
        stopDao: StopDao,
        activityDao: ActivityDao,
        packingDao: PackingDao
    ): TripRepository {
        return TripRepository(tripDao, stopDao, activityDao, packingDao)
    }

    @Provides
    @Singleton
    fun provideAuthService(@ApplicationContext context: Context): AuthService {
        return DynamicAuthService(context)
    }
}
