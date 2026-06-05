package com.pasajero.app.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.LocationServices
import com.pasajero.app.R
import com.pasajero.app.data.model.Driver
import com.pasajero.app.data.model.GeoPoint
import com.pasajero.app.data.model.Route
import com.pasajero.app.data.model.TripState
import com.pasajero.app.databinding.FragmentMapBinding
import com.pasajero.app.ui.adapter.DriverAdapter
import com.pasajero.app.ui.main.MenuSheetFragment
import com.pasajero.app.ui.ride.DestinationSheetFragment
import com.pasajero.app.ui.ride.RideViewModel
import com.pasajero.app.util.GeoapifyTileSource
import com.pasajero.app.util.clpFormat
import com.pasajero.app.util.fadeIn
import com.pasajero.app.util.formatKm
import com.pasajero.app.util.gone
import com.pasajero.app.util.visible
import org.osmdroid.util.GeoPoint as OsmPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/**
 * Main screen: Geoapify map with floating controls and the whole ride-request
 * flow driven by [RideViewModel] (drivers panel + 6 trip states).
 */
class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RideViewModel by activityViewModels()
    private lateinit var driverAdapter: DriverAdapter

    private val fusedClient by lazy {
        LocationServices.getFusedLocationProviderClient(requireContext())
    }

    private var userMarker: Marker? = null
    private var destinationMarker: Marker? = null
    private var driverMarker: Marker? = null
    private var routeLine: Polyline? = null

    private val locationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) fetchLocation()
        else Toast.makeText(
            requireContext(), R.string.location_permission_rationale, Toast.LENGTH_LONG
        ).show()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupMap()
        setupControls()
        setupDriversPanel()
        observeViewModel()
        ensureLocation()
    }

    // region Map setup
    private fun setupMap() {
        val dark = isDarkTheme()
        binding.map.apply {
            setTileSource(GeoapifyTileSource.create(dark))
            setMultiTouchControls(true)
            setUseDataConnection(true)
            controller.setZoom(15.0)
            // Default center (Santiago, Chile) until a real fix arrives.
            controller.setCenter(OsmPoint(-33.4489, -70.6693))
        }
    }

    private fun isDarkTheme(): Boolean {
        val mode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode == Configuration.UI_MODE_NIGHT_YES
    }
    // endregion

    // region Controls
    private fun setupControls() {
        binding.searchCard.setOnClickListener { openDestinationSheet() }
        binding.searchHint.setOnClickListener { openDestinationSheet() }
        binding.btnMenu.setOnClickListener {
            MenuSheetFragment().show(parentFragmentManager, MenuSheetFragment.TAG)
        }
        binding.btnCenter.setOnClickListener { ensureLocation(recenter = true) }
        binding.btnSos.setOnClickListener {
            Toast.makeText(requireContext(), R.string.sos, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openDestinationSheet() {
        DestinationSheetFragment().show(parentFragmentManager, DestinationSheetFragment.TAG)
    }
    // endregion

    // region Drivers panel
    private fun setupDriversPanel() {
        driverAdapter = DriverAdapter { driver ->
            viewModel.selectDriver(driver)
        }
        binding.panelDrivers.rvDrivers.layoutManager = LinearLayoutManager(requireContext())
        binding.panelDrivers.rvDrivers.adapter = driverAdapter

        binding.panelDrivers.btnAuto.setOnClickListener { viewModel.autoSelectDriver() }
        binding.panelDrivers.btnConfirm.setOnClickListener { viewModel.confirmTrip() }
        binding.panelStatus.btnCancelTrip.setOnClickListener { viewModel.cancelTrip() }
        binding.panelStatus.btnFinishTrip.setOnClickListener {
            viewModel.reset()
            Toast.makeText(
                requireContext(), R.string.trip_completed_thanks, Toast.LENGTH_LONG
            ).show()
        }
        binding.panelStatus.btnCall.setOnClickListener {
            Toast.makeText(requireContext(), R.string.state_assigned, Toast.LENGTH_SHORT).show()
        }
    }
    // endregion

    // region Observers
    private fun observeViewModel() {
        viewModel.currentLocation.observe(viewLifecycleOwner) { point ->
            point?.let { centerOn(it); drawUserMarker(it) }
        }
        viewModel.route.observe(viewLifecycleOwner) { route ->
            route?.let { drawRoute(it) }
        }
        viewModel.drivers.observe(viewLifecycleOwner) { drivers ->
            driverAdapter.submitList(drivers)
        }
        viewModel.selectedDriver.observe(viewLifecycleOwner) { driver ->
            driverAdapter.setSelected(driver?.id)
        }
        viewModel.destination.observe(viewLifecycleOwner) { dest ->
            if (dest != null) drawDestinationMarker(dest.point) else clearDestinationMarker()
        }
        viewModel.tripState.observe(viewLifecycleOwner) { state ->
            renderTripState(state)
        }
        viewModel.driverPosition.observe(viewLifecycleOwner) { pos ->
            pos?.let { drawDriverMarker(it) }
        }
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                viewModel.messageShown()
            }
        }
    }

    private fun renderTripState(state: TripState) {
        val drivers = binding.panelDrivers.driversContent
        val status = binding.panelStatus.statusContent
        val route = viewModel.route.value

        when (state) {
            TripState.IDLE -> {
                if (route != null) {
                    showRouteSummary(route)
                    drivers.visible()
                    status.gone()
                    binding.bottomPanel.fadeIn()
                } else {
                    binding.bottomPanel.gone()
                }
            }
            else -> {
                drivers.gone()
                status.visible()
                binding.bottomPanel.fadeIn()
                bindStatusContent(state)
            }
        }
    }

    private fun showRouteSummary(route: Route) {
        binding.panelDrivers.tvDistance.text = getString(
            R.string.distance_format, route.distanceKm.formatKm()
        )
        binding.panelDrivers.tvDuration.text = getString(
            R.string.duration_format, route.durationMinutes
        )
    }

    private fun bindStatusContent(state: TripState) {
        val s = binding.panelStatus
        val driver = viewModel.selectedDriver.value

        // Defaults
        s.searchProgress.gone()
        s.statusCheck.gone()
        s.driverInfo.gone()
        s.btnCancelTrip.visible()
        s.btnFinishTrip.gone()
        s.statusIndicator.clearAnimation()

        when (state) {
            TripState.SEARCHING -> {
                s.tvStatusTitle.setText(R.string.state_searching)
                s.tvStatusSubtitle.text = getString(R.string.loading)
                s.searchProgress.visible()
                pulse(s.statusIndicator)
            }
            TripState.ASSIGNED -> {
                s.tvStatusTitle.setText(R.string.state_assigned)
                s.tvStatusSubtitle.text = driver?.let {
                    getString(R.string.arrives_in, it.etaMinutes)
                } ?: ""
                showDriverInfo()
            }
            TripState.ON_THE_WAY -> {
                s.tvStatusTitle.setText(R.string.state_on_the_way)
                s.tvStatusSubtitle.text = driver?.let {
                    getString(R.string.arrives_in, it.etaMinutes)
                } ?: ""
                showDriverInfo()
                pulse(s.statusIndicator)
            }
            TripState.ARRIVED -> {
                s.tvStatusTitle.setText(R.string.state_arrived)
                s.tvStatusSubtitle.text = driver?.vehicleModel ?: ""
                showDriverInfo()
            }
            TripState.IN_PROGRESS -> {
                s.tvStatusTitle.setText(R.string.state_in_progress)
                s.tvStatusSubtitle.text = viewModel.destination.value?.title ?: ""
                showDriverInfo()
                pulse(s.statusIndicator)
            }
            TripState.COMPLETED -> {
                s.tvStatusTitle.setText(R.string.state_completed)
                s.tvStatusSubtitle.setText(R.string.trip_completed_thanks)
                s.statusCheck.visible()
                s.btnCancelTrip.gone()
                s.btnFinishTrip.visible()
            }
            TripState.IDLE -> Unit
        }
    }

    private fun showDriverInfo() {
        val driver = viewModel.selectedDriver.value ?: return
        val s = binding.panelStatus
        s.driverInfo.visible()
        s.tvTripDriverName.text = "${driver.name} · ${driver.rating}★"
        s.tvTripVehicle.text = "${driver.vehicleModel} · ${driver.plate} · ${driver.priceClp.clpFormat()}"
    }

    private fun pulse(view: View) {
        val anim = AnimationUtils.loadAnimation(requireContext(), R.anim.pulse)
        view.startAnimation(anim)
    }
    // endregion

    // region Map drawing
    private fun centerOn(point: GeoPoint) {
        binding.map.controller.animateTo(OsmPoint(point.latitude, point.longitude))
    }

    private fun drawUserMarker(point: GeoPoint) {
        if (userMarker == null) {
            userMarker = Marker(binding.map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_marker)
                title = getString(R.string.my_location)
            }
            binding.map.overlays.add(userMarker)
        }
        userMarker?.position = OsmPoint(point.latitude, point.longitude)
        binding.map.invalidate()
    }

    private fun drawDestinationMarker(point: GeoPoint) {
        if (destinationMarker == null) {
            destinationMarker = Marker(binding.map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_dot_destination)
            }
            binding.map.overlays.add(destinationMarker)
        }
        destinationMarker?.position = OsmPoint(point.latitude, point.longitude)
        binding.map.invalidate()
    }

    private fun clearDestinationMarker() {
        destinationMarker?.let { binding.map.overlays.remove(it) }
        destinationMarker = null
        routeLine?.let { binding.map.overlays.remove(it) }
        routeLine = null
        driverMarker?.let { binding.map.overlays.remove(it) }
        driverMarker = null
        binding.map.invalidate()
    }

    private fun drawDriverMarker(point: GeoPoint) {
        if (driverMarker == null) {
            driverMarker = Marker(binding.map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_car_marker)
            }
            binding.map.overlays.add(driverMarker)
        }
        driverMarker?.position = OsmPoint(point.latitude, point.longitude)
        binding.map.invalidate()
    }

    private fun drawRoute(route: Route) {
        routeLine?.let { binding.map.overlays.remove(it) }
        val line = Polyline(binding.map).apply {
            outlinePaint.color = ContextCompat.getColor(requireContext(), R.color.brand_green)
            outlinePaint.strokeWidth = 12f
            setPoints(route.points.map { OsmPoint(it.latitude, it.longitude) })
        }
        routeLine = line
        binding.map.overlays.add(line)
        // Zoom to fit the route bounds.
        if (route.points.isNotEmpty()) {
            val osm = route.points.map { OsmPoint(it.latitude, it.longitude) }
            try {
                val bb = org.osmdroid.util.BoundingBox.fromGeoPoints(osm)
                binding.map.zoomToBoundingBox(bb.increaseByScale(1.4f), true, 120)
            } catch (_: Exception) { /* ignore tiny routes */ }
        }
        binding.map.invalidate()
    }
    // endregion

    // region Location
    private fun ensureLocation(recenter: Boolean = false) {
        val granted = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            fetchLocation(recenter)
        } else {
            locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun fetchLocation(recenter: Boolean = false) {
        try {
            fusedClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val point = GeoPoint(location.latitude, location.longitude)
                    if (viewModel.currentLocation.value == null || recenter) {
                        viewModel.onLocationFixed(point)
                    } else {
                        centerOn(point)
                    }
                } else if (viewModel.currentLocation.value == null) {
                    // Emulators sometimes return null; seed a demo location.
                    viewModel.onLocationFixed(GeoPoint(-33.4489, -70.6693))
                }
            }.addOnFailureListener {
                if (viewModel.currentLocation.value == null) {
                    viewModel.onLocationFixed(GeoPoint(-33.4489, -70.6693))
                }
            }
        } catch (e: SecurityException) {
            locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
    // endregion

    override fun onResume() {
        super.onResume()
        binding.map.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.map.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
