package com.traveloop.app.data.repository

import com.traveloop.app.data.local.ActivityDao
import com.traveloop.app.data.local.PackingDao
import com.traveloop.app.data.local.StopDao
import com.traveloop.app.data.local.TripDao
import com.traveloop.app.data.model.ActivityItem
import com.traveloop.app.data.model.PackingItem
import com.traveloop.app.data.model.Stop
import com.traveloop.app.data.model.Trip
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripRepository @Inject constructor(
    private val tripDao: TripDao,
    private val stopDao: StopDao,
    private val activityDao: ActivityDao,
    private val packingDao: PackingDao
) {
    // Trip operations
    fun getAllTrips(): Flow<List<Trip>> = tripDao.getAllTrips()
    
    fun getTripById(tripId: Long): Flow<Trip?> = tripDao.getTripById(tripId)
    
    suspend fun insertTrip(trip: Trip): Long = tripDao.insertTrip(trip)
    
    suspend fun updateTrip(trip: Trip) = tripDao.updateTrip(trip)
    
    suspend fun deleteTrip(trip: Trip) = tripDao.deleteTrip(trip)

    // Stop operations
    fun getStopsForTrip(tripId: Long): Flow<List<Stop>> = stopDao.getStopsForTrip(tripId)
    
    suspend fun insertStop(stop: Stop): Long = stopDao.insertStop(stop)
    
    suspend fun insertStops(stops: List<Stop>) = stopDao.insertStops(stops)
    
    suspend fun updateStop(stop: Stop) = stopDao.updateStop(stop)
    
    suspend fun deleteStop(stopId: Long) = stopDao.deleteStop(stopId)

    // Activity operations
    fun getActivitiesForStop(stopId: Long): Flow<List<ActivityItem>> = activityDao.getActivitiesForStop(stopId)
    
    fun getActivitiesForTrip(tripId: Long): Flow<List<ActivityItem>> = activityDao.getActivitiesForTrip(tripId)
    
    suspend fun insertActivity(activity: ActivityItem): Long = activityDao.insertActivity(activity)
    
    suspend fun updateActivity(activity: ActivityItem) = activityDao.updateActivity(activity)
    
    suspend fun deleteActivity(activityId: Long) = activityDao.deleteActivity(activityId)

    // Packing operations
    fun getPackingItemsForTrip(tripId: Long): Flow<List<PackingItem>> = packingDao.getPackingItemsForTrip(tripId)
    
    suspend fun insertPackingItem(item: PackingItem): Long = packingDao.insertPackingItem(item)
    
    suspend fun insertPackingItems(items: List<PackingItem>) = packingDao.insertPackingItems(items)
    
    suspend fun updatePackingItem(item: PackingItem) = packingDao.updatePackingItem(item)
    
    suspend fun deletePackingItem(item: PackingItem) = packingDao.deletePackingItem(item)
    
    suspend fun deletePackingItemsForTrip(tripId: Long) = packingDao.deletePackingItemsForTrip(tripId)
}
