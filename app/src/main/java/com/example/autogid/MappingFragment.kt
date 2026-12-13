package com.example.autogid

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat.getCurrentLocation


import com.example.autogid.databinding.FragmentMappingBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider


class MappingFragment : Fragment() {


    private var _binding: FragmentMappingBinding? = null
    private val binding get() = _binding!!

    private lateinit var fusedLocationClient: FusedLocationProviderClient






    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMappingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())


        super.onViewCreated(view, savedInstanceState)
        binding.mapView.mapWindow.map.move(
            CameraPosition(Point(55.7558, 37.6173), 12.0f, 0.0f, 0.0f)
        )

        binding.btnMe.setOnClickListener {
            getCurrentLocation()
        }
    }
    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        binding.mapView.onStart()
    }

    override fun onStop() {
        binding.mapView.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }
    override fun onDestroyView() {

        super.onDestroyView()
        _binding = null

    }
    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val lat = location.latitude
                    val lon = location.longitude
                    binding.mapView.mapWindow.map.move(
                        CameraPosition(Point(lat, lon), 12.0f, 0.0f, 0.0f))
                    binding.mapView.mapWindow.map.mapObjects.addPlacemark().apply {
                        geometry = Point(lat, lon)
                        setIcon(ImageProvider.fromResource(requireContext(), R.drawable.ic_pin))
                    }

                } else {

                }
            }
    }



}