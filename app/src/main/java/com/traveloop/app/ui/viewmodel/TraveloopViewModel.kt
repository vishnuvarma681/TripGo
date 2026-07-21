package com.traveloop.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.traveloop.app.data.auth.AuthService
import com.traveloop.app.data.auth.TravelUser
import com.traveloop.app.data.local.TraveloopDatabase
import com.traveloop.app.data.model.ActivityItem
import com.traveloop.app.data.model.PackingItem
import com.traveloop.app.data.model.Stop
import com.traveloop.app.data.model.Trip
import com.traveloop.app.data.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TraveloopViewModel @Inject constructor(
    private val authService: AuthService,
    private val repository: TripRepository
) : ViewModel() {

    // Auth states
    val currentUser: StateFlow<TravelUser?> = authService.currentUser
    val isMockAuthMode: Boolean get() = authService.isMockMode

    private val _authStateMessage = MutableStateFlow<String?>(null)
    val authStateMessage = _authStateMessage.asStateFlow()

    // List of all trips
    val trips: StateFlow<List<Trip>> = repository.getAllTrips()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Active trip selection details (loaded dynamically)
    private val _selectedTripId = MutableStateFlow<Long?>(null)
    val selectedTripId = _selectedTripId.asStateFlow()

    val selectedTrip: StateFlow<Trip?> = _selectedTripId.flatMapLatest { id ->
        if (id != null) repository.getTripById(id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    val selectedTripStops: StateFlow<List<Stop>> = _selectedTripId.flatMapLatest { id ->
        if (id != null) repository.getStopsForTrip(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val selectedTripActivities: StateFlow<List<ActivityItem>> = _selectedTripId.flatMapLatest { id ->
        if (id != null) repository.getActivitiesForTrip(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val selectedTripPackingItems: StateFlow<List<PackingItem>> = _selectedTripId.flatMapLatest { id ->
        if (id != null) repository.getPackingItemsForTrip(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Auth actions
    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            authService.login(email, password)
                .onSuccess {
                    _authStateMessage.value = null
                    onSuccess()
                }
                .onFailure {
                    _authStateMessage.value = it.message ?: "Authentication failed."
                }
        }
    }

    fun signup(email: String, name: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            authService.signup(email, name, password)
                .onSuccess {
                    _authStateMessage.value = null
                    onSuccess()
                }
                .onFailure {
                    _authStateMessage.value = it.message ?: "Signup failed."
                }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        authService.logout()
        _selectedTripId.value = null
        onSuccess()
    }

    fun deleteAccount(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authService.deleteAccount().onSuccess {
                onSuccess()
            }
        }
    }

    fun clearAuthMessage() {
        _authStateMessage.value = null
    }

    // Load active trip
    fun selectTrip(tripId: Long) {
        _selectedTripId.value = tripId
    }

    // Trip actions
    fun createTrip(name: String, startDate: Long, endDate: Long, description: String, coverIndex: Int, onSuccess: (Long) -> Unit) {
        viewModelScope.launch {
            val trip = Trip(
                name = name,
                startDate = startDate,
                endDate = endDate,
                description = description,
                coverGradientIndex = coverIndex
            )
            val newId = repository.insertTrip(trip)
            
            // Add default packing items on trip creation
            val defaultPacking = listOf(
                PackingItem(tripId = newId, itemName = "Passport / Travel ID", category = "Documents"),
                PackingItem(tripId = newId, itemName = "Boarding Pass / Tickets", category = "Documents"),
                PackingItem(tripId = newId, itemName = "Hotel Booking Printout", category = "Documents"),
                PackingItem(tripId = newId, itemName = "Toothbrush & Paste", category = "Toiletries"),
                PackingItem(tripId = newId, itemName = "Shampoo & Bodywash", category = "Toiletries"),
                PackingItem(tripId = newId, itemName = "Comfortable Walking Shoes", category = "Clothing"),
                PackingItem(tripId = newId, itemName = "T-shirts & Socks", category = "Clothing"),
                PackingItem(tripId = newId, itemName = "Phone Charger & Power Bank", category = "Electronics"),
                PackingItem(tripId = newId, itemName = "Universal Outlet Adapter", category = "Electronics")
            )
            repository.insertPackingItems(defaultPacking)
            
            onSuccess(newId)
        }
    }

    fun updateTripDetails(name: String, description: String) {
        val current = selectedTrip.value ?: return
        viewModelScope.launch {
            repository.updateTrip(current.copy(name = name, description = description))
        }
    }

    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            repository.deleteTrip(trip)
            if (_selectedTripId.value == trip.id) {
                _selectedTripId.value = null
            }
        }
    }

    // Stop actions
    fun addStopToTrip(cityName: String, country: String, startDate: Long, endDate: Long) {
        val tripId = _selectedTripId.value ?: return
        viewModelScope.launch {
            val currentStops = selectedTripStops.value
            val stop = Stop(
                tripId = tripId,
                cityName = cityName,
                country = country,
                startDate = startDate,
                endDate = endDate,
                orderIndex = currentStops.size
            )
            val stopId = repository.insertStop(stop)

            // Auto-populate some initial activities recommendation
            val recommendations = TraveloopDatabase.getActivitiesForCity(cityName)
            recommendations.forEach { rec ->
                repository.insertActivity(
                    ActivityItem(
                        stopId = stopId,
                        name = rec.name,
                        category = rec.category,
                        cost = rec.cost,
                        durationMinutes = rec.durationMinutes,
                        isSelected = false // Recommended but not selected yet
                    )
                )
            }
        }
    }

    fun removeStop(stopId: Long) {
        viewModelScope.launch {
            repository.deleteStop(stopId)
        }
    }

    fun reorderStops(reorderedList: List<Stop>) {
        viewModelScope.launch {
            val updated = reorderedList.mapIndexed { index, stop ->
                stop.copy(orderIndex = index)
            }
            repository.insertStops(updated)
        }
    }

    // Activity actions
    fun toggleActivitySelection(activity: ActivityItem) {
        viewModelScope.launch {
            repository.updateActivity(activity.copy(isSelected = !activity.isSelected))
        }
    }

    fun addNewCustomActivity(stopId: Long, name: String, category: String, cost: Double, duration: Int) {
        viewModelScope.launch {
            val newItem = ActivityItem(
                stopId = stopId,
                name = name,
                category = category,
                cost = cost,
                durationMinutes = duration,
                isSelected = true
            )
            repository.insertActivity(newItem)
        }
    }

    fun deleteActivityItem(activityId: Long) {
        viewModelScope.launch {
            repository.deleteActivity(activityId)
        }
    }

    // Packing actions
    fun togglePackingItem(item: PackingItem) {
        viewModelScope.launch {
            repository.updatePackingItem(item.copy(isPacked = !item.isPacked))
        }
    }

    fun addCustomPackingItem(itemName: String, category: String) {
        val tripId = _selectedTripId.value ?: return
        viewModelScope.launch {
            val item = PackingItem(
                tripId = tripId,
                itemName = itemName,
                category = category,
                isPacked = false
            )
            repository.insertPackingItem(item)
        }
    }

    fun removePackingItem(item: PackingItem) {
        viewModelScope.launch {
            repository.deletePackingItem(item)
        }
    }

    fun resetPackingChecklist() {
        val currentItems = selectedTripPackingItems.value
        viewModelScope.launch {
            currentItems.forEach {
                repository.updatePackingItem(it.copy(isPacked = false))
            }
        }
    }
}
