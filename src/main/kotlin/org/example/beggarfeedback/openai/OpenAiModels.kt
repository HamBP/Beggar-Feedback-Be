package org.example.beggarfeedback.openai

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty

// --- Request ---

data class OpenAiRequest(
    val model: String,
    val input: List<InputMessage>,
    val text: TextConfig = TextConfig(),
    val reasoning: ReasoningConfig = ReasoningConfig(),
    val tools: List<Any> = emptyList(),
    val store: Boolean = true,
    val include: List<String> = listOf(
        "reasoning.encrypted_content",
        "web_search_call.action.sources"
    ),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class InputMessage(
    val role: String,
    val content: List<ContentPart>,
    val id: String? = null,
)

data class ContentPart(
    val type: String,
    val text: String,
)

data class TextConfig(
    val format: FormatConfig = FormatConfig(),
    val verbosity: String = "medium",
)

data class FormatConfig(val type: String = "text")

data class ReasoningConfig(
    val effort: String = "medium",
    val summary: String = "auto",
)

// --- Response ---

data class OpenAiResponse(
    val id: String?,
    val output: List<OutputItem>?,
)

data class OutputItem(
    val type: String?,
    val role: String?,
    val content: List<OutputContent>?,
)

data class OutputContent(
    val type: String?,
    val text: String?,
)
