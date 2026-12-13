package com.example.autogid

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.autogid.databinding.FragmentGarageBinding
import com.example.autogid.databinding.FragmentSettingsBinding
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

        val carsList = listOf(
            Car("Toyota Camry", "120000"),
            Car("BMW X5", "85000"),
            Car("Lada Vesta", "42000")
        )

        val adapter = CarItemAdapter(carsList) { selectedCar ->
            Toast.makeText(requireContext(), "Выбрана: ${selectedCar.name}", Toast.LENGTH_SHORT).show()
        }

        binding.rvCars.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCars.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

//
}