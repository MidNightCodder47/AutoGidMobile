package com.example.autogid

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.autogid.databinding.FragmentGarageBinding
import com.example.autogid.databinding.FragmentSettingsBinding
import com.google.android.play.core.integrity.e
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select

class GarageFragment : Fragment() {

    private var _binding: FragmentGarageBinding? = null

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentGarageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvCars.layoutManager = LinearLayoutManager(requireContext())

        val db = AppDatabase.getDatabase(requireContext())
        val carDao = db.DAO()

        binding.btnAddCar.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fcv, AddCarFragment())
                .addToBackStack(null)
                .commit()
        }



        viewLifecycleOwner.lifecycleScope.launch {

            carDao.getAllCars().collect { entitiesList ->
                val carsList = entitiesList.map { entity ->
                    Car(
                        id = entity.id,
                        name = entity.name,
                        mileage = entity.mileage,
                        date_of_maintenance = entity.date_of_maintenance,
                        description = entity.description
                    )
                }

                val adapter = CarItemAdapter(carsList) { selectedCar ->
                    val bundle = Bundle().apply {
                        putSerializable("selected_car", selectedCar)
                    }

                    val fragment = CarDetailsFragment().apply {
                        arguments = bundle
                    }

                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fcv, fragment)
                        .addToBackStack(null)
                        .commit()

                    Toast.makeText(
                        requireContext(),
                        "Выбрана: ${selectedCar.name}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                binding.rvCars.adapter = adapter
            }
        }
    }







    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

//
}