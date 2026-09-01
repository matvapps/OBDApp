package com.matvappstudio.brrrum.domain.model

sealed class ChatAction {
    object None : ChatAction()
    data class StartAnalysis(val workflow: AnalysisWorkflow, val duration: Long? = null) : ChatAction()
}


enum class ChatUiType {
    Buttons, MultiSelect, SearchableMultiSelect
}

data class SelectionItem(
    val id: String,
    val text: String,
    val isSupported: Boolean = true,
    val iconRes: Int? = null,
    val color: Int? = null
)

data class ChatOption(
    val id: String,
    val text: String,
    val nextStepId: ChatStepId? = null,
    val action: ChatAction = ChatAction.None,
    val isSupported: Boolean = true
)

data class ChatStep(
    val id: ChatStepId,
    val message: String,
    val options: List<ChatOption> = emptyList(),
    val uiType: ChatUiType = ChatUiType.Buttons,
    val selectionItems: List<SelectionItem> = emptyList()
) {
    val isInteractive: Boolean
        get() = options.isNotEmpty() || uiType != ChatUiType.Buttons
}
