package com.pasajero.app.ui.ride

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pasajero.app.data.model.Driver
import com.pasajero.app.data.model.GeoPoint
import com.pasajero.app.data.model.Place
import com.pasajero.app.data.model.PlaceType
import com.pasajero.app.data.model.Route
import com.pasajero.app.data.model.TripState
import com.pasajero.app.data.repository.DemoRepository
import com.pasajero.app.data.repository.GeoapifyRepository
import com.pasajero.app.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Shared ViewModel (activity-scoped) that drives the whole ride-request flow:
 * current location, address search, route calculation, simulated drivers and
 * the 6 trip states. Uses LiveData + Coroutines (MVVM).
 */
class RideViewModel(
    private val geoapify: GeoapifyRepository = GeoapifyRepository()
) : ViewModel() {

    private val _currentLocation = MutableLiveData<GeoPoint?>()
    val currentLocation: LiveData<GeoPoint?> = _currentLocation

    private val _origin = MutableLiveData<Place?>()
    val origin: LiveData<Place?> = _origin

    private val _destination = MutableLiveData<Place?>()
    val destination: LiveData<Place?> = _destination

    private val _searchResults = MutableLiveData<List<Place>>(emptyList())
    val searchResults: LiveData<List<Place>> = _searchResults

    private val _searching = MutableLiveData(false)
    val searching: LiveData<Boolean> = _searching

    private val _route = MutableLiveData<Route?>()
    val route: LiveData<Route?> = _route

    private val _drivers = MutableLiveData<List<Driver>>(emptyList())
    val drivers: LiveData<List<Driver>> = _drivers

    private val _selectedDriver = MutableLiveData<Driver?>()
    val selectedDriver: LiveData<Driver?> = _selectedDriver

    private val _tripState = MutableLiveData(TripState.IDLE)
    val tripState: LiveData<TripState> = _tripState

    private val _driverPosition = MutableLiveData<GeoPoint?>()
    val driverPosition: LiveData<GeoPoint?> = _driverPosition

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private var searchJob: Job? = null
    private var tripJob: Job? = null

    fun onLocationFixed(point: GeoPoint) {
        _currentLocation.value = point
        // Reverse geocode to label the origin field.
        viewModelScope.launch {
            when (val res = geoapify.reverseGeocode(point)) {
                is Resource.Success -> _origin.value = res.data
                is Resource.Error -> _origin.value = Place(
                    "current", "Mi ubicación", "", point, PlaceType.SEARCH
                )
                else -> {}
            }
        }
    }

    fun quickPlaces(): List<Place> =
        _currentLocation.value?.let { DemoRepository.quickPlaces(it) } ?: emptyList()

    fun recentPlaces(): List<Place> =
        _currentLocation.value?.let { DemoRepository.recentPlaces(it) } ?: emptyList()

    fun search(query: String) {
        searchJob?.cancel()
        if (query.trim().length < 3) {
            _searchResults.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            _searching.value = true
            delay(300) // debounce
            when (val res = geoapify.autocomplete(query, _currentLocation.value)) {
                is Resource.Success -> _searchResults.value = res.data
                is Resource.Error -> _message.value = res.message
                else -> {}
            }
            _searching.value = false
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
    }

    /** User picked a destination -> compute route and generate nearby drivers. */
    fun selectDestination(place: Place) {
        _destination.value = place
        _searchResults.value = emptyList()
        val from = _origin.value?.point ?: _currentLocation.value ?: return
        viewModelScope.launch {
            when (val res = geoapify.route(from, place.point)) {
                is Resource.Success -> {
                    _route.value = res.data
                    _drivers.value = DemoRepository.nearbyDrivers(from)
                }
                is Resource.Error -> _message.value = res.message
                else -> {}
            }
        }
    }

    fun selectDriver(driver: Driver) {
        _selectedDriver.value = driver
    }

    fun autoSelectDriver() {
        _selectedDriver.value = _drivers.value?.minByOrNull { it.etaMinutes }
    }

    /** Confirm the trip and run the simulated state machine. */
    fun confirmTrip() {
        if (_selectedDriver.value == null) autoSelectDriver()
        val driver = _selectedDriver.value ?: return
        tripJob?.cancel()
        tripJob = viewModelScope.launch {
            _tripState.value = TripState.SEARCHING
            delay(2500)
            _tripState.value = TripState.ASSIGNED
            _driverPosition.value = driver.point
            delay(2500)
            _tripState.value = TripState.ON_THE_WAY
            animateDriverToOrigin(driver)
            _tripState.value = TripState.ARRIVED
            delay(2500)
            _tripState.value = TripState.IN_PROGRESS
            animateAlongRoute()
            _tripState.value = TripState.COMPLETED
        }
    }

    private suspend fun animateDriverToOrigin(driver: Driver) {
        val target = _origin.value?.point ?: _currentLocation.value ?: return
        val steps = 10
        val start = driver.point
        for (i in 1..steps) {
            val t = i / steps.toDouble()
            _driverPosition.value = GeoPoint(
                start.latitude + (target.latitude - start.latitude) * t,
                start.longitude + (target.longitude - start.longitude) * t
            )
            delay(500)
        }
    }

    private suspend fun animateAlongRoute() {
        val pts = _route.value?.points ?: return
        if (pts.isEmpty()) { delay(3000); return }
        val stride = (pts.size / 20).coerceAtLeast(1)
        var i = 0
        while (i < pts.size) {
            _driverPosition.value = pts[i]
            delay(350)
            i += stride
        }
        _driverPosition.value = pts.last()
    }

    fun cancelTrip() {
        tripJob?.cancel()
        _tripState.value = TripState.IDLE
        _selectedDriver.value = null
        _driverPosition.value = null
    }

    fun reset() {
        tripJob?.cancel()
        _tripState.value = TripState.IDLE
        _destination.value = null
        _route.value = null
        _drivers.value = emptyList()
        _selectedDriver.value = null
        _driverPosition.value = null
        _searchResults.value = emptyList()
    }

    fun messageShown() { _message.value = null }
}
