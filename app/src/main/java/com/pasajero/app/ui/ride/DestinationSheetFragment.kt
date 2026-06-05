package com.pasajero.app.ui.ride

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.pasajero.app.data.model.Place
import com.pasajero.app.databinding.SheetDestinationBinding
import com.pasajero.app.ui.adapter.PlaceAdapter
import com.pasajero.app.util.gone
import com.pasajero.app.util.visible

/**
 * Elegant bottom sheet to pick the destination with Geoapify autocomplete,
 * quick-access places (Casa/Trabajo) and recent destinations. Never covers the
 * whole map: its height is capped to leave the map visible above it.
 */
class DestinationSheetFragment : BottomSheetDialogFragment() {

    private var _binding: SheetDestinationBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RideViewModel by activityViewModels()
    private lateinit var adapter: PlaceAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = SheetDestinationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvOrigin.text = viewModel.origin.value?.title
            ?: getString(com.pasajero.app.R.string.my_location)

        adapter = PlaceAdapter { place -> onPlaceSelected(place) }
        binding.rvPlaces.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPlaces.adapter = adapter

        showDefaultSuggestions()

        binding.etDestination.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val text = s?.toString().orEmpty()
                if (text.isBlank()) {
                    viewModel.clearSearch()
                    showDefaultSuggestions()
                } else {
                    viewModel.search(text)
                }
            }
        })

        viewModel.searchResults.observe(viewLifecycleOwner) { results ->
            if (binding.etDestination.text.isNotBlank()) {
                adapter.submitList(results)
            }
        }
        viewModel.searching.observe(viewLifecycleOwner) { loading ->
            if (loading) binding.searchSpinner.visible() else binding.searchSpinner.gone()
        }

        binding.etDestination.requestFocus()
    }

    private fun showDefaultSuggestions() {
        val combined = viewModel.quickPlaces() + viewModel.recentPlaces()
        adapter.submitList(combined)
    }

    private fun onPlaceSelected(place: Place) {
        viewModel.selectDestination(place)
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "DestinationSheet"
    }
}
