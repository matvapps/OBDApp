package com.matvappstudio.brrrum.presentation.main.garage.add_car

import android.widget.ArrayAdapter
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.google.gson.Gson
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.databinding.DialogAddCarBinding
import com.matvappstudio.brrrum.presentation.base.BaseBottomSheetDialog
import com.matvappstudio.brrrum.presentation.main.garage.select_csv.SelectCSVDialog
import com.matvappstudio.brrrum.utils.dpToPx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.net.URL

@Deprecated("Used AddCarFragment instead")
class AddCarDialog(
    private val carEntity: CarEntity? = null,
    private val onResult: (CarEntity) -> Unit
) : BaseBottomSheetDialog<DialogAddCarBinding>() {
    override fun getViewBinding(): DialogAddCarBinding = DialogAddCarBinding.inflate(layoutInflater)
    override fun getDialogTag() = "AddCarDialog"
    override fun getStandardHeight() = 600.dpToPx

    private val fuelTypes = listOf("Gasoline", "Diesel", "Electric")
    private val selectedCsvFiles = mutableListOf<String>()

    override fun setUp() {
        setupFuelType()
        fetchMakes()

        carEntity?.let { car ->
            binding.apply {
                txtvDialogTitle.text = getString(R.string.update_car_profile)
                actMake.setText(car.make)
                actModel.setText(car.model)
                edtYear.setText(if (car.year != 0) car.year.toString() else "")
                actFuelType.setText(car.fuelType)
                edtEngine.setText(car.engineCapacity)
                edtVin.setText(car.vin)
                edtNote.setText(car.note)
                btnAdd.setText(R.string.save)

                selectedCsvFiles.addAll(car.csvFiles ?: emptyList())
                updateChips()

                fetchModels(car.make)
            }
        }

        binding.btnAttachCsv.setOnClickListener {
            SelectCSVDialog(selectedCsvFiles) { selected ->
                selectedCsvFiles.clear()
                selectedCsvFiles.addAll(selected)
                updateChips()
            }.show(childFragmentManager)
        }

        binding.actMake.setOnItemClickListener { _, _, _, _ ->
            val make = binding.actMake.text.toString()
            fetchModels(make)
            autoSelectBrandCsv(make)
        }
        binding.btnAdd.setOnClickListener { saveCar() }

        setupDropdownHeights()
    }

    private fun autoSelectBrandCsv(make: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val assets = requireContext().assets.list("") ?: emptyArray()
                val brandCsv = assets.find { it.equals("$make.csv", ignoreCase = true) }
                if (brandCsv != null && !selectedCsvFiles.contains(brandCsv)) {
                    withContext(Dispatchers.Main) {
                        selectedCsvFiles.add(brandCsv)
                        updateChips()
                    }
                }
            } catch (e: Exception) {
                Timber.e(e)
            }
        }
    }

    private fun setupDropdownHeights() {
        val density = resources.displayMetrics.density
        val maxHeight = (55 * 5 * density).toInt()
        binding.actMake.dropDownHeight = maxHeight
        binding.actModel.dropDownHeight = maxHeight
        binding.actFuelType.dropDownHeight = maxHeight
    }

    private fun updateChips() {
        binding.cgCsvFiles.removeAllViews()
        selectedCsvFiles.forEach { fileName ->
            addChip(fileName)
        }
    }

    private fun setupFuelType() {
        binding.actFuelType.setAdapter(
            ArrayAdapter(
                requireContext(),
                R.layout.item_dropdown,
                fuelTypes
            )
        )
        binding.actFuelType.setOnItemClickListener { _, _, position, _ ->
            binding.tilEngine.hint = if (fuelTypes[position] == "Electric") "Power (kW)" else "Engine capacity (L)"
        }
    }

    private fun fetchMakes() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = URL("https://vpic.nhtsa.dot.gov/api/vehicles/GetAllMakes?format=json").readText()
                val result = Gson().fromJson(response, NhtsaResponse::class.java)
                val makes = result.Results.mapNotNull { it.Make_Name }.sorted()
                withContext(Dispatchers.Main) {
                    binding.actMake.setAdapter(
                        ArrayAdapter(
                            requireContext(),
                            R.layout.item_dropdown,
                            makes
                        )
                    )
                }
            } catch (e: Exception) {
                Timber.e(e)
            }
        }
    }

    private fun fetchModels(make: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = URL("https://vpic.nhtsa.dot.gov/api/vehicles/GetModelsForMake/$make?format=json").readText()
                val result = Gson().fromJson(response, NhtsaResponse::class.java)
                val models = result.Results.mapNotNull { it.Model_Name }.sorted()
                withContext(Dispatchers.Main) {
                    binding.actModel.setAdapter(
                        ArrayAdapter(
                            requireContext(),
                            R.layout.item_dropdown,
                            models
                        )
                    )
                }
            } catch (e: Exception) {
                Timber.e(e)
            }
        }
    }

    private fun saveCar() {
        val make = binding.actMake.text.toString()
        val model = binding.actModel.text.toString()
        if (make.isEmpty() || model.isEmpty()) return

        onResult(
            CarEntity(
                id = carEntity?.id ?: 0,
                name = "$make $model",
                make = make,
                model = model,
                year = binding.edtYear.text.toString().toIntOrNull() ?: 0,
                fuelType = binding.actFuelType.text.toString(),
                engineCapacity = binding.edtEngine.text.toString(),
                vin = binding.edtVin.text.toString(),
                note = binding.edtNote.text.toString(),
                csvFiles = ArrayList(selectedCsvFiles)
            )
        )
        dismissDialog()
    }

    private fun addChip(fileName: String) {
        val chip = layoutInflater.inflate(R.layout.item_chip_csv, binding.cgCsvFiles, false) as Chip
        chip.apply {
            text = fileName
            setOnCloseIconClickListener {
                binding.cgCsvFiles.removeView(this)
                selectedCsvFiles.remove(fileName)
            }
        }
        binding.cgCsvFiles.addView(chip)
    }

    private data class NhtsaResponse(val Results: List<NhtsaResult>)
    private data class NhtsaResult(val Make_Name: String?, val Model_Name: String?)
}