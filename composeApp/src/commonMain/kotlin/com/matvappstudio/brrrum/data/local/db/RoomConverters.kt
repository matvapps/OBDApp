package com.matvappstudio.brrrum.data.local.db

import androidx.room.TypeConverter
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.utils.ResourceMapper
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.StringResource

class RoomConverters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String? =
        value?.let { Json.encodeToString(ListSerializer(String.serializer()), it) }

    @TypeConverter
    fun toStringList(value: String?): List<String>? =
        value?.let { Json.decodeFromString(ListSerializer(String.serializer()), it) }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String? =
        value?.let { Json.encodeToString(MapSerializer(String.serializer(), String.serializer()), it) }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String>? =
        value?.let { Json.decodeFromString(MapSerializer(String.serializer(), String.serializer()), it) }

    @TypeConverter
    fun fromMessageSender(value: MessageSender): String = value.name

    @TypeConverter
    fun toMessageSender(value: String): MessageSender =
        runCatching { MessageSender.valueOf(value) }.getOrDefault(MessageSender.AGENT)

    @TypeConverter
    fun fromMessageStatus(value: MessageStatus): String = value.name

    @TypeConverter
    fun toMessageStatus(value: String): MessageStatus =
        runCatching { MessageStatus.valueOf(value) }.getOrDefault(MessageStatus.SENT)

    @TypeConverter
    fun fromChatStepId(value: ChatStepId?): String? = value?.name

    @TypeConverter
    fun toChatStepId(value: String?): ChatStepId? =
        value?.let { runCatching { ChatStepId.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromAnalysisWorkflow(value: AnalysisWorkflow?): String? = value?.name

    @TypeConverter
    fun toAnalysisWorkflow(value: String?): AnalysisWorkflow? =
        value?.let { runCatching { AnalysisWorkflow.valueOf(it) }.getOrNull() ?: AnalysisWorkflow.fromId(it) }

    @TypeConverter
    fun fromStringResource(value: StringResource?): String? = value?.key

    @TypeConverter
    fun toStringResource(value: String?): StringResource? = ResourceMapper.fromKey(value)

    @TypeConverter
    fun fromFaultStatus(value: FaultStatus): String = value.name

    @TypeConverter
    fun toFaultStatus(value: String): FaultStatus = FaultStatus.valueOf(value)
}
