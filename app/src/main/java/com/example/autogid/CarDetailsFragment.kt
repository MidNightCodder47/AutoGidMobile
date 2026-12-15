package com.example.autogid

import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.autogid.databinding.FragmentCarDetailsBinding
import com.example.autogid.databinding.FragmentGarageBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class CarDetailsFragment() : Fragment() {

    private var _binding: FragmentCarDetailsBinding? = null

    private val binding get() = _binding!!

    private lateinit var selectedCar: Car


    override fun onCreate(savedInstanceState: Bundle?,) {
        super.onCreate(savedInstanceState)

        selectedCar = if (Build.VERSION.SDK_INT >= 33){
            requireArguments().getSerializable("selected_car",Car::class.java)!!
        } else {
            @Suppress("Deprecation")
            requireArguments().getSerializable("selected_car") as Car
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCarDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        val carDao = db.DAO()

        binding.ibExit.setOnClickListener {
            parentFragmentManager.beginTransaction().replace(R.id.fcv, GarageFragment()).commit()
        }

        binding.tvCarname.text = selectedCar.name
        binding.etMileage.setText(selectedCar.mileage)

        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

        binding.etdMaintenance.setText(dateFormat.format(selectedCar.date_of_maintenance))

        binding.editTextTextMultiLine.setText(selectedCar.description)

        binding.button.setOnClickListener {
            val updatedMileage = binding.etMileage.text.toString()
            val updatedDate = binding.etdMaintenance.text.toString()
            val updatedDescription = binding.editTextTextMultiLine.text.toString()

            val updatedCarEntity = CarsEntity(
                id = selectedCar.id,
                name = selectedCar.name,
                mileage = updatedMileage,
                date_of_maintenance = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).parse(updatedDate),
                description = updatedDescription
            )
            viewLifecycleOwner.lifecycleScope.launch {
                carDao.update(updatedCarEntity)
                Toast.makeText(requireContext(), "Данные обновлены", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }

        }

        binding.etdMaintenance.setOnClickListener {
            showDatePicker()
        }
        binding.btnDelete.setOnClickListener {
            selectedCar?.let { car ->
                viewLifecycleOwner.lifecycleScope.launch {
                    carDao.deleteById(car.id)
                    Toast.makeText(requireContext(), "Машина удалена", Toast.LENGTH_SHORT).show()

                    parentFragmentManager.popBackStack()
                }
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