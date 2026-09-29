package com.matvappstudio.brrrum.domain.model

import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

sealed class ChatAction {
    object None : ChatAction()
    data class StartAnalysis(val workflow: AnalysisWorkflow, val duration: Long? = null) : ChatAction()
}

enum class ChatUiType {
    Buttons, MultiSelect, SearchableMultiSelect
}

enum class ChatOptionStyle {
    Primary, Secondary, Card
}

@Immutable
data class SelectionItem(
    val id: String,
    val text: String,
    val isSupported: Boolean = true,
    val iconRes: String? = null,
    val iconResInt: Int? = null,
    val iconDrawable: DrawableResource? = null,
    val color: Int? = null
)

@Immutable
data class ChatOption(
    val id: String,
    val text: String = "",
    val textRes: StringResource? = null,
    val nextStepId: ChatStepId? = null,
    val action: ChatAction = ChatAction.None,
    val isSupported: Boolean = true,
    val style: ChatOptionStyle = ChatOptionStyle.Primary,
    val car: CarEntity? = null
)

@Immutable
data class ChatStep(
    val id: ChatStepId,
    val message: String = "",
    val messageRes: StringResource? = null,
    val options: List<ChatOption> = emptyList(),
    val uiType: ChatUiType = ChatUiType.Buttons,
    val selectionItems: List<SelectionItem> = emptyList()
) {
    val isInteractive: Boolean
        get() = options.isNotEmpty() || uiType != ChatUiType.Buttons
}
