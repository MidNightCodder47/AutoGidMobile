package com.example.autogid

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.autogid.databinding.FragmentMappingBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.runtime.image.ImageProvider
import kotlinx.coroutines.launch

class MappingFragment : Fragment() {

    private var _binding: FragmentMappingBinding? = null
    private val binding get() = _binding!!

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var userPlacemark: PlacemarkMapObject? = null

    private val servicePlacemarks = mutableListOf<PlacemarkMapObject>()

    private var allPoints: List<ServicePointEntity> = emptyList()
    private var selectedType: String = "ALL"

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineGranted || coarseGranted) {
                getCurrentLocation()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Доступ к геолокации отклонён",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMappingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Adding test data
        viewLifecycleOwner.lifecycleScope.launch {
            TestData.insertTestPoints(requireContext())
        }

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(requireActivity())

        val database = AppDatabase.getDatabase(requireContext())
        val repository = ServicePointRepository(database.servicePointDao())

        // base map position - moscow
        binding.mapView.mapWindow.map.move(
            CameraPosition(
                Point(55.7558, 37.6173),
                12.0f,
                0.0f,
                0.0f
            )
        )

        setupLocationButton()
        setupFilter()

        // get points from db and draw them
        viewLifecycleOwner.lifecycleScope.launch {
            repository.getAllPoints().collect { points ->
                allPoints = points
                filterAndDrawPoints()
            }
        }
    }

    // button - find me
    private fun setupLocationButton() {
        binding.btnMe.setOnClickListener {

            if (hasLocationPermission()) {
                getCurrentLocation()
            } else {
                requestPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }
    private fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineGranted || coarseGranted
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {

        if (!hasLocationPermission()) return

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->

            if (location != null && _binding != null) {

                val point = Point(
                    location.latitude,
                    location.longitude
                )

                binding.mapView.mapWindow.map.move(
                    CameraPosition(point, 14.0f, 0.0f, 0.0f)
                )

                // deleting previous point
                userPlacemark?.let {
                    binding.mapView.mapWindow.map.mapObjects.remove(it)
                }

                // Adding new point
                userPlacemark =
                    binding.mapView.mapWindow.map.mapObjects.addPlacemark().apply {

                        geometry = point

                        val bitmap = ContextCompat.getDrawable(
                            requireContext(),
                            R.drawable.ic_pin
                        )?.toBitmap(96, 96)

                        bitmap?.let {
                            setIcon(ImageProvider.fromBitmap(it))
                        }

                        setIconStyle(
                            IconStyle().apply {
                                scale = 1.2f
                            }
                        )
                    }

            } else if (_binding != null) {
                Toast.makeText(
                    requireContext(),
                    "Не удалось определить местоположение",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    private fun setupFilter() {

        val items = listOf(
            getString(R.string.marksfilter_All),
            getString(R.string.marksfilter_carwash),
            getString(R.string.marksfilter_service)

//            "@strings/",
//            "Автомойки",
//            "Автосервисы"
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            items
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.spinner.adapter = adapter

        binding.spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    selectedType = when (position) {
                        1 -> "WASH"
                        2 -> "WORKSHOP"
                        else -> "ALL"
                    }

                    filterAndDrawPoints()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun filterAndDrawPoints() {

        val filteredPoints = when (selectedType) {
            "WASH" -> allPoints.filter { it.type == "WASH" }

            "WORKSHOP" -> allPoints.filter {
                it.type == "WORKSHOP"
            }

            else -> allPoints
        }

        drawServicePoints(filteredPoints)
    }

    private fun drawServicePoints(points: List<ServicePointEntity>) {

        val mapObjects = binding.mapView.mapWindow.map.mapObjects

        servicePlacemarks.forEach {
            mapObjects.remove(it)
        }

        servicePlacemarks.clear()

        points.forEach { servicePoint ->

            val point = Point(
                servicePoint.latitude,
                servicePoint.longitude
            )

            val placemark = mapObjects.addPlacemark()

            placemark.geometry = point

            val iconResource = when (servicePoint.type) {
                "WASH" -> R.drawable.ic_carwash
                "WORKSHOP" -> R.drawable.ic_workshop
                else -> R.drawable.ic_pin
            }

            val bitmap = ContextCompat.getDrawable(
                requireContext(),
                iconResource
            )?.toBitmap(96, 96)

            bitmap?.let {
                placemark.setIcon(ImageProvider.fromBitmap(it))
            }

            placemark.setIconStyle(
                IconStyle().apply {
                    scale = 1.0f
                }
            )

            placemark.setText(servicePoint.name)

            servicePlacemarks.add(placemark)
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
        userPlacemark = null
        servicePlacemarks.clear()
        _binding = null
        super.onDestroyView()
    }
}