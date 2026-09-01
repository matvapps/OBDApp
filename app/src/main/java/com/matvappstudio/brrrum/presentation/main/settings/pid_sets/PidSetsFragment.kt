package com.matvappstudio.brrrum.presentation.main.settings.pid_sets

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Pair
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.databinding.FragmentPidSetsBinding
import com.matvappstudio.brrrum.obd.models.PidFileInfo
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.utils.CustomToast
import com.matvappstudio.brrrum.utils.adapter.SRAdapter
import com.matvappstudio.brrrum.utils.makeVisibleOrGone
import java.io.File
import java.io.FileOutputStream

class PidSetsFragment : BaseFragment<FragmentPidSetsBinding>() {

    private lateinit var adapter: PidSetsAdapter
    override fun isScrollable() = true

    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                copyFileToInternalStorage(uri)
            }
        }
    }

    override fun getViewBinding() = FragmentPidSetsBinding.inflate(layoutInflater)

    override fun setUp() {
        adapter = PidSetsAdapter(requireContext(), mutableListOf())
        adapter.onDeleteClick = { deleteFile(it) }
        
        binding.recyclerPidSets.adapter = adapter
        binding.recyclerPidSets.layoutManager = LinearLayoutManager(requireContext())
        
        binding.btnUploadCsv.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "text/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            pickFileLauncher.launch(Intent.createChooser(intent, "Select CSV"))
        }

        loadFiles()
    }

    private fun loadFiles() {
        val allPidFiles = mutableListOf<PidFileInfo>()

        // 1. Load from assets
        try {
            requireContext().assets.list("")?.filter { it.endsWith(".csv") && it != "obd2_std_PIDs.csv" }?.forEach { name ->
                allPidFiles.add(PidFileInfo(name, true))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Load from internal storage
        val files = requireContext().filesDir.listFiles()?.filter { it.extension == "csv" } ?: emptyList()
        files.forEach { file ->
            allPidFiles.add(PidFileInfo(file.name, false, file.lastModified(), file))
        }

        adapter.setItems(allPidFiles.toMutableList())
        binding.emptyView.makeVisibleOrGone(allPidFiles.isEmpty())
    }

    private fun copyFileToInternalStorage(uri: Uri) {
        try {
            val fileName = getFileName(uri) ?: "custom_pids_${System.currentTimeMillis()}.csv"
            val destinationFile = File(requireContext().filesDir, fileName)
            
            requireContext().contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destinationFile).use { output ->
                    input.copyTo(output)
                }
            }
            loadFiles()
            CustomToast.showToast(requireContext(), getString(R.string.save))
        } catch (e: Exception) {
            e.printStackTrace()
            CustomToast.showToast(requireContext(), getString(R.string.error_copying_file))
        }
    }

    private fun getFileName(uri: Uri): String? {
        val path = uri.path ?: return null
        return path.substringAfterLast('/')
    }

    private fun deleteFile(pidFileInfo: PidFileInfo) {
        if (pidFileInfo.isAsset) {
            CustomToast.showToast(requireContext(), getString(R.string.built_in_file_cannot_be_deleted))
            return
        }
        
        pidFileInfo.file?.let { file ->
            if (file.delete()) {
                loadFiles()
                CustomToast.showToast(requireContext(), getString(R.string.file_deleted))
            }
        }
    }

    class PidSetsAdapter(context: Context, items: MutableList<PidFileInfo>) : SRAdapter<PidFileInfo>(context, items) {
        var onDeleteClick: ((PidFileInfo) -> Unit)? = null
        override fun getHolderType(obj: PidFileInfo): Pair<Class<out SRViewHolder<PidFileInfo>>, Int> {
            return Pair(PidSetViewHolder::class.java, R.layout.item_pid_set)
        }
    }
}
