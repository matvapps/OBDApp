package com.matvappstudio.brrrum.presentation.main.garage.add_car

import android.graphics.PorterDuff
import android.os.Build
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.google.gson.Gson
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.databinding.FragmentAddCarBinding
import com.matvappstudio.brrrum.databinding.ItemCarColorBinding
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.presentation.base.startActivityWithFragment
import com.matvappstudio.brrrum.presentation.dialog.AppAlertDialog
import com.matvappstudio.brrrum.presentation.dialog.ButtonStyle
import com.matvappstudio.brrrum.presentation.dialog.DialogButton
import com.matvappstudio.brrrum.presentation.dialog.SelectionListDialog
import com.matvappstudio.brrrum.presentation.main.garage.MyGarageViewModel
import com.matvappstudio.brrrum.presentation.main.garage.select_csv.SelectCSVDialog
import com.matvappstudio.brrrum.utils.adapter.RecyclerViewUtils.setUpSimple
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.adapter.SelectionType
import com.matvappstudio.brrrum.utils.makeGone
import com.matvappstudio.brrrum.utils.makeVisible
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.net.URL
import java.util.Calendar

class AddCarFragment : BaseFragment<FragmentAddCarBinding>() {

    private val viewModel: MyGarageViewModel by viewModel()
    override fun isScrollable() = true

    companion object {
        const val ARG_CAR_ENTITY = "arg_car_entity"
    }

    private var carEntity: CarEntity? = null
    private val fuelTypes by  lazy {
        listOf(
            getString(R.string.gasoline),
            getString(R.string.diesel),
            getString(R.string.electric),
            getString(R.string.lpg),
            getString(R.string.cng)
        )
    }
    private val selectedCsvFiles = mutableListOf<String>()

    private val carColors by lazy {
        listOf(
            ContextCompat.getColor(requireContext(), R.color.colorRed),
            ContextCompat.getColor(requireContext(), R.color.colorTeal),
            ContextCompat.getColor(requireContext(), R.color.colorOrange),
            ContextCompat.getColor(requireContext(), R.color.colorBlue),
            ContextCompat.getColor(requireContext(), R.color.colorYellow),
            ContextCompat.getColor(requireContext(), R.color.colorPurple)
        )
    }
    private var selectedColorIndex: Int = 0

    private val colorToDrawable = mapOf(
        0 to R.drawable.car_mustang_red,
        1 to R.drawable.car_mustang_teal,
        2 to R.drawable.car_mustang_orange,
        3 to R.drawable.car_mustang_blue,
        4 to R.drawable.car_mustang_yellow,
        5 to R.drawable.car_mustang_violet
    )

    private val popularMakes = listOf(
        "Audi", "BMW", "BYD", "Chery", "Chevrolet", "Citroen", "Dacia",
        "Fiat", "Ford", "Genesis", "Geely", "Great Wall", "Honda", "Hyundai",
        "Infiniti", "Jaguar", "Jeep", "Kia", "Lada", "Land Rover", "Lexus",
        "Mazda", "Mercedes-Benz", "Mini", "Mitsubishi", "Nissan", "Opel",
        "Peugeot", "Porsche", "Renault", "Seat", "Skoda", "SsangYong",
        "Subaru", "Suzuki", "Tesla", "Toyota", "Volkswagen", "Volvo"
    )

    private val DEFAULT_INIT_STRING = "ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0"

    private val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (hasChanges()) {
                showExitConfirmationDialog()
            } else {
                isEnabled = false
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }


    private val profInitStrings = mapOf(
        // Universal
        "Default" to "ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0",

        // Ford
        "Ford HS-CAN Engine" to "ATZ;ATSP6;ATSH7E0",
        "Ford HS-CAN TCM" to "ATZ;ATSP6;ATSH7E1",
        "Ford MS-CAN BCM" to "ATZ;ATSPB;ATSH726",
        "Ford Odometer" to "ATZ;ATSP6;ATSH720",
        "Ford Adaptations" to "ATZ;ATSP6;ATSH7E0;ATAL;ATCAF0",

        // GM
        "GM VPW ECM" to "ATZ;ATSP2;ATSH6C10F1",
        "GM CAN ECM" to "ATZ;ATSP6;ATSH7E0",
        "GM TCM" to "ATZ;ATSP6;ATSH7E1",
        "GM ABS" to "ATZ;ATSP6;ATSH7E2",
        "GM BCM Comfort" to "ATZ;ATSP6;ATSH7E3",

        // VAG
        "VAG Engine UDS" to "ATZ;ATSP6;ATSH7E0",
        "VAG Transmission" to "ATZ;ATSP6;ATSH7E1",
        "VAG ABS" to "ATZ;ATSP6;ATSH7E2",
        "VAG Comfort BCM" to "ATZ;ATSP6;ATSH7E3",
        "VAG Instrument Cluster" to "ATZ;ATSP6;ATSH720",

        // Toyota/Lexus
        "Toyota ECM" to "ATZ;ATSP6;ATSH7E0",
        "Toyota Hybrid Battery" to "ATZ;ATSP6;ATSH7E2",
        "Toyota ABS" to "ATZ;ATSP6;ATSH7E1",

        // BMW
        "BMW DME" to "ATZ;ATSP6;ATSH7E0",
        "BMW EGS" to "ATZ;ATSP6;ATSH7E1",
        "BMW DSC" to "ATZ;ATSP6;ATSH7E2",
        "BMW KOMBI" to "ATZ;ATSP6;ATSH720",

        // Mercedes
        "Mercedes ME" to "ATZ;ATSP6;ATSH7E0",
        "Mercedes EGS" to "ATZ;ATSP6;ATSH7E1",
        "Mercedes ESP" to "ATZ;ATSP6;ATSH7E2",
        "Mercedes SAM/IC" to "ATZ;ATSP6;ATSH720",

        // Hyundai/Kia
        "Hyundai ECM" to "ATZ;ATSP6;ATSH7E0",
        "Hyundai TCM" to "ATZ;ATSP6;ATSH7E1",
        "Hyundai EV BMS" to "ATZ;ATSP6;ATSH7E4",

        // Nissan/Infiniti
        "Nissan ECM" to "ATZ;ATSP6;ATSH7E0",
        "Nissan CVT" to "ATZ;ATSP6;ATSH7E1",

        // PSA
        "PSA ECM" to "ATZ;ATSP6;ATSH7E0",
        "PSA ABS" to "ATZ;ATSP6;ATSH7E2",

        // Volvo
        "Volvo ECM" to "ATZ;ATSP6;ATSH7E0",
        "Volvo Hybrid BMS" to "ATZ;ATSP6;ATSH7E4",

        // Renault/Dacia
        "Renault ECM" to "ATZ;ATSP6;ATSH7E0",
        "Renault BCM" to "ATZ;ATSP6;ATSH7E3",

        // Subaru
        "Subaru ECM" to "ATZ;ATSP6;ATSH7E0",
        "Subaru CVT" to "ATZ;ATSP6;ATSH7E1",

        // Fiat/Alfa
        "Fiat ECM" to "ATZ;ATSP6;ATSH7E0",
        "Alfa Romeo TCM" to "ATZ;ATSP6;ATSH7E1",

        // Jaguar/Land Rover
        "JLR ECM" to "ATZ;ATSP6;ATSH7E0",
        "JLR BCM Comfort" to "ATZ;ATSP6;ATSH7E3"
    )

    private val predefinedInitStrings = mapOf(
        // Universal
        "Default" to "ATZ;ATL0;ATE1;ATH1;ATAT1;ATSTFF;ATI;ATDP;ATSP0",
        "Lada Yanvar 5.1" to "ATZ;ATSP5;ATIB10;ATSH8110F1;ATST10;ATSW00",
        "Lada Yanvar 7.2" to "ATZ;ATAL;ATSP5;ATIB10;ATSH8110F1;ATST32;ATSW00;ATFI",
        "Toyota Hybrid" to "ATZ;ATSP6;ATSH7E2",
        "Toyota JDM (CAN)" to "ATZ;ATSP6;ATAL;ATSH7E0;ATCRA7E8;ATST32;ATSW00",
        "Toyota JDM (ISO)" to "ATZ;ATSP3;ATAL;ATIIA33;ATIB10;ATSH686AF1;ATST32;ATSW00",
        "VAG UDS" to "ATZ;ATSP6;ATSH7E0",
        "Ford MSCAN" to "ATZ;ATSPB",
        "Nissan JDM" to "ATZ;ATSP5;ATAL;ATIB10;ATSH8110FC;ATST32;ATSW00",
        "Renault (K-Line)" to "ATZ;ATSP5;ATSH817AF1;ATSW00",
        "Mitsubishi MUT" to "ATZ;ATSP0;ATAL;ATIB10",
        "BMW / VAG K-Line" to "ATZ;ATSP2",
        "Honda Accord" to "ATZ;ATSP7;ATSHDA1DF1",
        "Opel KWP2000" to "ATZ;ATSP5;ATAL",
        "ZAZ Mikas 10.3" to "ATZ;ATSP5;ATSH8110F1;ATFI",
        "UAZ / VAZ Bosch 17.9.7" to "ATZ;ATSP5;ATAL;ATSH8110F1;ATFI",
        "Mercedes CDI" to "ATZ;ATSP5;ATSH8112F1",
        "Fiat / Alfa Romeo" to "ATZ;ATSP5;ATSH8110F1",
        "Peugeot / Citroen" to "ATZ;ATSP5;ATSH8110F1;ATFI;3E",
        "Chery Tiggo" to "ATZ;ATAL;ATSP5;ATIB10;ATSH8011F1;ATST10;ATSW00",
        "BYD / Geely" to "ATZ;ATSP5;ATSH8111F1;ATSW00",
        "Great Wall Delphi MT20U" to "ATZ;ATAL;ATIB10;ATSP5;ATSH8111F1;ATST10;ATSW00",
        "Land Rover Discovery III" to "ATZ;ATSP7;ATSHDA10F1",
        //"Subaru ABS" to "ATZ;ATSP5;ATSH8028F1;10",
        "SsangYong MSE" to "ATZ;ATSP5;ATIB10;ATSH8101F3;ATST32;ATSW00",
        "Suzuki Swift" to "ATZ;ATSP5;ATSH8111F1",
        "Daihatsu Terios" to "ATZ;ATIB10;ATIIA10;ATSH8110F0;ATSPA5;ATSW00",
        "Hyundai Elantra" to "ATZ;ATSP5;ATSH8111F1",
        "Peugeot 308 (Complex)" to "ATZ;ATSP6;ATSH6A9;ATFCSH6A9;ATFCSD300000;ATFCSM1;ATCRA689;ATSTC4;81;ATST64;1003;10C0",
        //"VW Haldex (Kodiaq)" to "ATZ;ATSP6;ATSH70F;ATCRA779;ATFCSH70F;ATFCSD300000;ATFCSM1;1003",
        //"VAZ Largus ABS" to "ATZ;ATSP5;ATIB10;ATSH8101F1;ATST32;ATSW00",
        //"VAZ Largus Airbag" to "ATZ;ATSP5;ATIB10;ATSH812CF1;ATST32;ATSW00",
        //"Lifan Solano ABS" to "ATZ;ATSP5;ATSH8028F1;ATWM8028F1021081;ATFI",
        "Sirius D42 (Chevrolet)" to "ATZ;ATSP5;ATAL;ATIB10;ATSH8211F1;ATST32;ATSW00;ATFI"
    )

    override fun getViewBinding(): FragmentAddCarBinding =
        FragmentAddCarBinding.inflate(layoutInflater)

    override fun setUp() {
        carEntity = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable(ARG_CAR_ENTITY, CarEntity::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable(ARG_CAR_ENTITY)
        }


        if (carEntity != null) {
            selectedColorIndex = if (carEntity!!.carColor in 0..5) carEntity!!.carColor else 0
        }

        setupFuelType()
        setupYears()
        setupInitStrings()
        setupColors()
        fetchMakes()

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backPressedCallback)

        if (carEntity != null) {
            val car = carEntity!!
            val isDefaultCar = car.id == -1L

            getBaseActivity()?.btnAction?.let { btnAction ->
                btnAction.setOnClickListener { saveCar() }
                btnAction.setImageResource(R.drawable.ic_done)
                btnAction.makeVisible()
            }

            binding.apply {
                layoutCarInfo.makeVisibleOrGone(!isDefaultCar)

                actMake.setText(car.make, false)
                actModel.setText(car.model, false)
                actYear.setText(if (car.year != 0) car.year.toString() else "", false)
                actFuelType.setText(car.fuelType, false)
                updateEngineHint(car.fuelType)
                edtEngine.setText(car.engineCapacity)
                edtVin.setText(car.vin)
                edtNote.setText(car.note)
                actInitString.setText(car.initString ?: DEFAULT_INIT_STRING)
                switchProfMode.isChecked = car.isProfessionalMode
                viewProfModeDisable.makeVisibleOrGone(!car.isProfessionalMode)
                updateCarImageColor(selectedColorIndex)
                btnSave.setText(R.string.save)

                btnSave.makeGone()

                selectedCsvFiles.addAll(car.csvFiles ?: emptyList())
                updateChips()

                if (!isDefaultCar) fetchModels(car.make)
            }
        } else {
            binding.actInitString.setText(DEFAULT_INIT_STRING)
            binding.viewProfModeDisable.makeVisibleOrGone(true)
            updateCarImageColor(selectedColorIndex)
        }

        binding.switchProfMode.setOnCheckedChangeListener { _, isChecked ->
            binding.viewProfModeDisable.makeVisibleOrGone(!isChecked)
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

        binding.btnSave.setOnClickListener { saveCar() }

        binding.btnResetInit.setOnClickListener {
            binding.actInitString.setText(DEFAULT_INIT_STRING)
        }

        binding.viewProfModeDisable.setOnClickListener {  }

        binding.btnInitInfo.setOnClickListener {
            startActivityWithFragment(
                InitStringInfoFragment::class.java,
                getString(R.string.titile_init_commands)
            )
        }
    }

    private fun setupColors() {
        val adapter = binding.recyclerColors.setUpSimple(
            layoutResId = R.layout.item_car_color,
            holderClass = ColorViewHolder::class.java,
            items = carColors.toMutableList(),
            layoutManager = GridLayoutManager(requireContext(), 2),
            initialSelectedItems = listOf(carColors[selectedColorIndex]),
            selectionType = SelectionType.SINGLE,
            onClickListener = { color ->
                val index = carColors.indexOf(color)
                if (index != -1) {
                    selectedColorIndex = index
                    updateCarImageColor(index)
                }
            }
        )

        adapter.itemSelectListener = { item, checked ->
            val index = carColors.indexOf(item)
            selectedColorIndex = index
            updateCarImageColor(index)
        }
    }

    private fun updateCarImageColor(index: Int) {
        val drawableRes = colorToDrawable[index] ?: R.drawable.car_mustang_red
        binding.imgCarBrand.setImageResource(drawableRes)
    }

    class ColorViewHolder(view: View, adapter: SRAdapter<Int>) :
        SRAdapter.SRViewHolder<Int>(view, adapter) {
        override fun bindHolder(obj: Int) {
            val itemBinding = ItemCarColorBinding.bind(itemView)
            itemBinding.color.background.setColorFilter(obj, PorterDuff.Mode.SRC_IN)
            itemView.isSelected = adapter.isSelected(obj)
            itemView.setOnClickListener { adapter.toggleSelection(obj) }
        }
    }

    private fun setupFuelType() {
        val adapter = ArrayAdapter(requireContext(), R.layout.item_dropdown, fuelTypes)
        binding.actFuelType.setAdapter(adapter)
        binding.actFuelType.setOnItemClickListener { _, _, position, _ ->
            updateEngineHint(fuelTypes[position])
        }
    }

    private fun updateEngineHint(fuelType: String) {
        binding.tilEngine.hint = if (fuelType == getString(R.string.electric))
            getString(R.string.hint_power)
        else getString(R.string.hint_engine_capacity)
    }

    private fun setupYears() {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear downTo 1980).map { it.toString() }
        binding.actYear.setAdapter(ArrayAdapter(requireContext(), R.layout.item_dropdown, years))
    }

    private fun setupInitStrings() {
        binding.tilInitString.setEndIconOnClickListener {
            showPredefinedStringsDialog()
        }
    }

    private fun showPredefinedStringsDialog() {
        val currentString = binding.actInitString.text.toString()
        val currentKey = predefinedInitStrings.entries.find { it.value == currentString }?.key

        val items = predefinedInitStrings.map {
            SelectionListDialog.SelectionItem(id = it.key, title = it.key, subtitle = it.value)
        }
        SelectionListDialog(
            title = getString(R.string.select_init_string),
            items = items,
            initialSelectedIds = if (currentKey != null) listOf(currentKey) else emptyList()
        ) { selected ->
            selected.firstOrNull()?.let { item ->
                predefinedInitStrings[item.id]?.let {
                    binding.actInitString.setText(it)
                }
            }
        }.show(childFragmentManager)
    }

    private fun fetchMakes() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response =
                    URL("https://vpic.nhtsa.dot.gov/api/vehicles/GetAllMakes?format=json").readText()
                val result = Gson().fromJson(response, NhtsaResponse::class.java)
                val allMakes = result.Results.mapNotNull { it.Make_Name }.sorted()

                val combinedMakes = popularMakes + (allMakes - popularMakes)

                withContext(Dispatchers.Main) {
                    binding.actMake.setAdapter(
                        ArrayAdapter(
                            requireContext(),
                            R.layout.item_dropdown,
                            combinedMakes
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
                val response =
                    URL("https://vpic.nhtsa.dot.gov/api/vehicles/GetModelsForMake/$make?format=json").readText()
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

    private fun updateChips() {
        binding.cgCsvFiles.removeAllViews()
        selectedCsvFiles.forEach { fileName ->
            addChip(fileName)
        }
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

    private fun saveCar() {
        val make = binding.actMake.text.toString()
        val model = binding.actModel.text.toString()
        val isDefaultCar = carEntity?.id == -1L

        if (!isDefaultCar && (make.isEmpty() || model.isEmpty())) return

        val newCar = CarEntity(
            id = carEntity?.id ?: 0,
            name = if (make.isNotEmpty() && model.isNotEmpty()) "$make $model" else (carEntity?.name ?: ""),
            make = make,
            model = model,
            year = binding.actYear.text.toString().toIntOrNull() ?: 0,
            fuelType = binding.actFuelType.text.toString(),
            engineCapacity = binding.edtEngine.text.toString(),
            vin = binding.edtVin.text.toString(),
            note = binding.edtNote.text.toString(),
            csvFiles = ArrayList(selectedCsvFiles),
            imagePath = carEntity?.imagePath,
            initString = binding.actInitString.text.toString(),
            isProfessionalMode = binding.switchProfMode.isChecked,
            carColor = selectedColorIndex
        )

        if (newCar.id == 0L) {
            viewModel.addCar(newCar)
        } else {
            viewModel.updateCar(newCar)
        }
        backPressedCallback.isEnabled = false
        activity?.onBackPressedDispatcher?.onBackPressed()
    }

    private fun hasChanges(): Boolean {
        if (carEntity == null) {
            return binding.actMake.text.toString().isNotEmpty() ||
                    binding.actModel.text.toString().isNotEmpty() ||
                    binding.actYear.text.toString().isNotEmpty() ||
                    binding.actFuelType.text.toString().isNotEmpty() ||
                    binding.edtEngine.text.toString().isNotEmpty() ||
                    binding.edtVin.text.toString().isNotEmpty() ||
                    binding.edtNote.text.toString().isNotEmpty() ||
                    selectedCsvFiles.isNotEmpty() ||
                    binding.actInitString.text.toString() != DEFAULT_INIT_STRING ||
                    binding.switchProfMode.isChecked ||
                    selectedColorIndex != 0
        }

        val car = carEntity!!
        val currentYear = binding.actYear.text.toString().toIntOrNull() ?: 0

        return binding.actMake.text.toString() != car.make ||
                binding.actModel.text.toString() != car.model ||
                currentYear != car.year ||
                binding.actFuelType.text.toString() != car.fuelType ||
                binding.edtEngine.text.toString() != car.engineCapacity ||
                binding.edtVin.text.toString() != car.vin ||
                binding.edtNote.text.toString() != (car.note ?: "") ||
                selectedCsvFiles != (car.csvFiles ?: emptyList<String>()) ||
                binding.actInitString.text.toString() != (car.initString ?: DEFAULT_INIT_STRING) ||
                binding.switchProfMode.isChecked != car.isProfessionalMode ||
                selectedColorIndex != car.carColor
    }

    private fun showExitConfirmationDialog() {
        AppAlertDialog.Builder()
            .setTitle(getString(R.string.dialog_title_close_edit))
            .setSubtitle(getString(R.string.dialog_subtitle_close_edit))
            .addButton(
                DialogButton(
                    text = getString(R.string.btn_ok),
                    style = ButtonStyle.ButtonMain,
                    onClick = {
                        backPressedCallback.isEnabled = false
                        activity?.onBackPressedDispatcher?.onBackPressed()
                    }
                )
            )
            .addButton(
                DialogButton(
                    text = getString(R.string.cancel),
                    style = ButtonStyle.ButtonStrokeAccent,
                    onClick = { }
                )
            )
            .build()
            .show(childFragmentManager)
    }

    private data class NhtsaResponse(val Results: List<NhtsaResult>)
    private data class NhtsaResult(val Make_Name: String?, val Model_Name: String?)
}
