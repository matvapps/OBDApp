package com.matvappstudio.brrrum.presentation.aiagent

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.workers.AnalysisWorker
import com.matvappstudio.brrrum.databinding.FragmentAgentBinding
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatStep
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.ChatUiType
import com.matvappstudio.brrrum.presentation.aiagent.adapter.AiAgentAdapter
import com.matvappstudio.brrrum.presentation.aiagent.adapter.SelectionAdapter
import com.matvappstudio.brrrum.presentation.aiagent.result.AnalysisResultFragment
import com.matvappstudio.brrrum.presentation.base.BaseContainerActivity
import com.matvappstudio.brrrum.presentation.base.BaseFragment
import com.matvappstudio.brrrum.presentation.connect.startConnectActivity
import com.matvappstudio.brrrum.presentation.dialog.AppAlertDialog
import com.matvappstudio.brrrum.presentation.dialog.ButtonStyle
import com.matvappstudio.brrrum.presentation.dialog.DialogButton
import com.matvappstudio.brrrum.utils.CustomToast
import com.matvappstudio.brrrum.utils.dpToPx
import com.matvappstudio.brrrum.utils.makeGone
import com.matvappstudio.brrrum.utils.makeVisible
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class AiAgentFragment : BaseFragment<FragmentAgentBinding>() {

    override fun isScrollable() = true

    companion object {
        const val EXTRA_WORKFLOW = "extra_workflow"
        const val EXTRA_SELECTED_IDS = "extra_selected_ids"
        const val EXTRA_AUTO_START = "extra_auto_start"

        fun createDtcAnalysisBundle(codes: List<String>): Bundle {
            return Bundle().apply {
                putString(EXTRA_WORKFLOW, AnalysisWorkflow.DTC.name)
                putStringArrayList(EXTRA_SELECTED_IDS, ArrayList(codes))
                putBoolean(EXTRA_AUTO_START, true)
            }
        }
    }

    private val viewModel: AiAgentViewModel by viewModel()
    private lateinit var chatAdapter: AiAgentAdapter
    private lateinit var selectionAdapter: SelectionAdapter
    private lateinit var optionsBehavior: BottomSheetBehavior<View>
    private val selectedIds = mutableSetOf<String>()
    private var lastMessagesCount = 0

    override fun getViewBinding() = FragmentAgentBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lastMessagesCount = savedInstanceState?.getInt("last_messages_count") ?: 0
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("last_messages_count", lastMessagesCount)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDecisionTree()
        getBaseActivity()?.apply {
            setTitle(getString(R.string.title_ai_agent))
//            btnAction.makeVisible()
//            btnAction.setImageResource(R.drawable.ic_delete_red)
//            btnAction.setOnClickListener {
//                viewModel.clearHistory()
//            }
        }
    }

    override fun setUp() {
        setupChatRecycler()
        setupSelectionRecycler()
        setupOptionsPanel()
        observeViewModel()

        viewModel.handleArguments(arguments)

        arguments?.getLong(AnalysisWorker.EXTRA_SCROLL_TO_MESSAGE_ID, -1L)?.let { id ->
            if (id != -1L) viewModel.handleScrollToMessage(id)
        }

        binding.btnConfirmSelection.root.setOnClickListener {
            viewModel.onSelectionConfirmed(selectedIds.toList())
            selectedIds.clear()
        }

        binding.btnStartAnalysis.root.setOnClickListener {
            viewModel.startConfirmedAnalysis()
            optionsBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }

        binding.btnBack.setOnClickListener {
            viewModel.goBack()
        }

        binding.btnScrollToBottom.setOnClickListener {
            binding.recyclerChat.smoothScrollToPosition(0)
        }
    }

    private fun setupOptionsPanel() {
        optionsBehavior = BottomSheetBehavior.from(binding.cardOptions)
        optionsBehavior.state = BottomSheetBehavior.STATE_COLLAPSED

        val screenHeight = resources.displayMetrics.heightPixels
        optionsBehavior.maxHeight = (screenHeight * 0.52f).toInt()

        optionsBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                updateRecyclerPadding(bottomSheet)
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                updateRecyclerPadding(bottomSheet)
            }
        })

        binding.cardOptions.addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
            updateRecyclerPadding(view)
        }

        binding.cardOptions.setOnClickListener {
            optionsBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        }

        binding.recyclerChat.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val layoutManager = binding.recyclerChat.layoutManager as? LinearLayoutManager
                
                // Show/hide scroll to bottom button
                if (layoutManager != null) {
                    if (layoutManager.findFirstVisibleItemPosition() > 0) {
                        binding.btnScrollToBottom.makeVisible()
                    } else {
                        binding.btnScrollToBottom.makeGone()
                    }
                }

                // dy < 0: finger moves down, list moves down (scrolling UP to history in reverse layout)
                // We only collapse if the user is actively scrolling up (away from newest messages)
                if (dy < -20 && optionsBehavior.state == BottomSheetBehavior.STATE_EXPANDED) {
                    // Only collapse if we are not at the bottom (newest messages)
                    if (layoutManager?.findFirstVisibleItemPosition() != 0) {
                        optionsBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
                    }
                }
            }
        })
    }

    private fun setupChatRecycler() {
        chatAdapter = AiAgentAdapter(
            onStopClick = { showStopAnalysisDialog(it) },
            onViewAnalysisClick = { openAnalysisResult(it) }
        )
        binding.recyclerChat.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, true)
            adapter = chatAdapter
        }
    }

    private fun setupSelectionRecycler() {
        selectionAdapter = SelectionAdapter { id ->
            if (selectedIds.contains(id)) selectedIds.remove(id) else selectedIds.add(id)
            updateSelectionList()
        }
        binding.recyclerSelection.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = selectionAdapter
        }

        binding.edtSearch.doAfterTextChanged { text ->
            updateSelectionList(text?.toString() ?: "")
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.chatMessages.collectLatest { messages ->
                        val shouldScroll = messages.size > lastMessagesCount
                        lastMessagesCount = messages.size
                        chatAdapter.submitList(messages) {
                            if (shouldScroll && messages.isNotEmpty()) {
                                binding.recyclerChat.scrollToPosition(0)
                            }
                        }
                    }
                }
                launch {
                    viewModel.currentStep.collectLatest { step ->
                        updateUiForStep(step)
                        binding.btnBack.visibility =
                            if (viewModel.isBackVisible() && viewModel.isConnected.value) View.VISIBLE else View.GONE
                        if (step != null) optionsBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                    }
                }
                launch {
                    viewModel.isConnected.collectLatest { isConnected ->
                        if (!isConnected) {
                            binding.txtvOptionTitle.text =
                                getString(R.string.ai_agent_no_connection)
                            binding.txtvOptionTitle.setTextColor(requireContext().getColor(R.color.colorRed))
                            binding.btnConnect.root.makeVisible()
                            binding.btnConnect.root.setOnClickListener { requireContext().startConnectActivity() }
                            binding.scrollOptions.makeGone()
                            binding.layoutButtons.makeGone()
                            binding.layoutMultiSelect.makeGone()
                            binding.btnConfirmSelection.root.makeGone()
                            binding.btnStartAnalysis.root.makeGone()
                            binding.txtvAnalysisSummary.makeGone()
                            binding.edtSearch.makeGone()
                            optionsBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                        } else {
                            binding.txtvOptionTitle.setTextColor(requireContext().getColor(R.color.colorGray))
                            binding.btnConnect.root.makeGone()
                            // Force UI update to show buttons if we just connected
                            val currentStep = viewModel.currentStep.value
                            updateUiForStep(currentStep)
                            if (currentStep != null) {
                                optionsBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                            }
                        }
                    }
                }
                launch {
                    viewModel.isLoading.collectLatest { isLoading ->
                        binding.progressLoading.visibility =
                            if (isLoading) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    viewModel.scrollToMessageId.collect { id ->
                        val pos = chatAdapter.currentList.indexOfFirst { it.id == id }
                        if (pos != -1) binding.recyclerChat.smoothScrollToPosition(pos)
                    }
                }
            }
        }
    }

    private fun updateRecyclerPadding(bottomSheet: View) {
        // Використовуємо post, щоб дочекатися завершення проходу layout CoordinatorLayout,
        // бо top може бути 0 в момент виклику колбеку, хоча в'ю вже має бути зміщена
        bottomSheet.post {
            if (view == null) return@post

            val rootHeight = binding.root.height
            if (rootHeight == 0) return@post

            val top = bottomSheet.top
            val state = optionsBehavior.state

            // Якщо top == 0, але стан НЕ Expanded — це означає, що координати ще не оновилися.
            // У такому разі використовуємо peekHeight як безпечне значення для Collapsed стану.
            val padding = if (top <= 0 && state != BottomSheetBehavior.STATE_EXPANDED) {
                if (state == BottomSheetBehavior.STATE_COLLAPSED) optionsBehavior.peekHeight else 0
            } else {
                rootHeight - top
            }

            binding.recyclerChat.setPadding(
                binding.recyclerChat.paddingLeft,
                binding.recyclerChat.paddingTop,
                binding.recyclerChat.paddingRight,
                padding.coerceAtLeast(0) + 16.dpToPx
            )
        }
    }

    private fun updateUiForStep(step: ChatStep?) {
        if (!viewModel.isConnected.value) return

        binding.layoutButtons.removeAllViews()
        if (step == null) {
            binding.txtvOptionTitle.text = getString(R.string.waiting_status)
            binding.scrollOptions.makeGone()
            binding.layoutButtons.makeGone()
            binding.layoutMultiSelect.makeGone()
            binding.btnConfirmSelection.root.makeGone()
            binding.btnStartAnalysis.root.makeGone()
            binding.txtvAnalysisSummary.makeGone()
            binding.edtSearch.makeGone()
            return
        }

        binding.scrollOptions.makeVisible()
        
        binding.txtvOptionTitle.text = when(step.id) {
            ChatStepId.LIST_ANALYSIS -> getString(R.string.ai_agent_select_action)
            ChatStepId.CONFIRM_ANALYSIS -> getString(R.string.title_analysis_result)
            ChatStepId.ANALYSIS_DURATION -> getString(R.string.ai_agent_select_duration)
            ChatStepId.INPUT_DATA_SELECTION -> getString(R.string.ai_agent_select_pids)
            ChatStepId.DTC_SELECTION -> getString(R.string.ai_agent_select_dtcs)
            ChatStepId.DTC_FETCHING -> getString(R.string.ai_agent_fetching_dtcs)
            else -> getString(R.string.ai_agent_select_action)
        }
        
        binding.txtvAnalysisSummary.makeGone()
        binding.btnStartAnalysis.root.makeGone()

        when (step.uiType) {
            ChatUiType.Buttons -> {
                binding.layoutMultiSelect.makeGone()
                binding.btnConfirmSelection.root.makeGone()
                binding.edtSearch.makeGone()
                
                if (step.id == ChatStepId.CONFIRM_ANALYSIS) {
                    binding.layoutButtons.makeGone()
                    binding.txtvAnalysisSummary.makeVisible()
                    binding.txtvAnalysisSummary.text = viewModel.getAnalysisSummary()
                    binding.btnStartAnalysis.root.makeVisible()
                    binding.btnStartAnalysis.root.text = getString(R.string.btn_start_analysis)
                } else {
                    binding.layoutButtons.makeVisible()
                    step.options.forEach { option ->
                        val btn = createOptionButton(option)
                        binding.layoutButtons.addView(btn)
                    }
                }
            }

            ChatUiType.MultiSelect, ChatUiType.SearchableMultiSelect -> {
                binding.layoutButtons.makeGone()
                binding.layoutMultiSelect.makeVisible()
                binding.btnConfirmSelection.root.makeVisible()
                binding.edtSearch.visibility =
                    if (step.uiType == ChatUiType.SearchableMultiSelect) View.VISIBLE else View.GONE
                updateSelectionList()
            }
        }
    }

    private fun createOptionButton(option: ChatOption): View {
        val btn = LayoutInflater.from(context)
            .inflate(R.layout.item_chat_option_button, binding.layoutButtons, false) as TextView
        
        val resId = resources.getIdentifier(option.id, "string", requireContext().packageName)
        btn.text = if (resId != 0) getString(resId) else option.text
        
        btn.isEnabled = option.isSupported
        if (option.isSupported) {
            btn.setOnClickListener {
                viewModel.onOptionSelected(option)
            }
        } else {
            btn.setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    CustomToast.showToast(requireContext(), getString(R.string.ai_agent_analysis_not_supported))
                }
                true
            }
        }
        return btn
    }

    private fun updateSelectionList(query: String = "") {
        val step = viewModel.currentStep.value ?: return
        val filtered = step.selectionItems.filter {
            it.text.contains(query, ignoreCase = true) || it.id.contains(query, ignoreCase = true)
        }.map { it to selectedIds.contains(it.id) }

        selectionAdapter.submitList(filtered)
    }

    private fun openAnalysisResult(messageId: Long) {
        val bundle = AnalysisResultFragment.createBundle(messageId)
        BaseContainerActivity.start(
            requireContext(),
            AnalysisResultFragment::class.java,
            getString(R.string.title_analysis_result),
            bundle
        )
    }

    private fun showStopAnalysisDialog(messageId: Long) {
        AppAlertDialog.Builder()
            .setTitle(getString(R.string.are_you_sure))
            .setSubtitle(getString(R.string.dialog_title_cancel_analisys))
            .addButton(DialogButton(getString(R.string.btn_cancel), ButtonStyle.ButtonStrokeAccent))
            .addButton(DialogButton(getString(R.string.dialog_btn_stop), ButtonStyle.ButtonOrange) {
                viewModel.stopAnalysis(messageId)
            })
            .build()
            .show(parentFragmentManager)
    }
}
