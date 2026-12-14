package com.example.autogid

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.autogid.databinding.FragmentAddCarBinding
import com.example.autogid.databinding.FragmentCarDetailsBinding
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import java.util.Locale


class AddCarFragment : Fragment() {
    private var _binding: FragmentAddCarBinding? = null

    private val binding get() = _binding!!

    private var selectedMaintenanceDate: Date = Date()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAddCarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.ibExit.setOnClickListener {
            parentFragmentManager.beginTransaction().replace(R.id.fcv, GarageFragment()).commit()
        }
        binding.etdMaintenance.setOnClickListener {
            showDatePicker()
        }
        val db = AppDatabase.getDatabase(requireContext())
        val carDao = db.DAO()


        binding.button.setOnClickListener {
            val name = binding.tvCarname.text.toString().trim()
            val mileage = binding.etMileage.text.toString().trim()
            val description = binding.editTextTextMultiLine.text.toString().trim()


            if (name.isEmpty() || mileage.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните название и пробег", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newCar = CarsEntity(
                name = name,
                date_of_maintenance = selectedMaintenanceDate,
                mileage = mileage,
                description = description
            )

            viewLifecycleOwner.lifecycleScope.launch {
                carDao.insert(newCar) // убедитесь, что метод в DAO называется insert
                Toast.makeText(requireContext(), "Машина добавлена", Toast.LENGTH_SHORT).show()

                // Возвращаемся обратно в гараж после сохранения
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fcv, GarageFragment())
                    .commit()
            }
        }

    }
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format(
                    Locale.getDefault(),
                    "%02d.%02d.%04d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )
                binding.etdMaintenance.setText(formattedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    
}