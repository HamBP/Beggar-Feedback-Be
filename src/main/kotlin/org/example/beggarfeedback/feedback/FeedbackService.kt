package org.example.beggarfeedback.feedback

import org.example.beggarfeedback.domain.FeedbackLog
import org.example.beggarfeedback.domain.FeedbackRepository
import org.example.beggarfeedback.openai.OpenAiService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FeedbackService(
    private val feedbackRepository: FeedbackRepository,
    private val openAiService: OpenAiService,
) {
    @Transactional
    fun rationalize(input: String): String = process(input, openAiService::rationalize)

    @Transactional
    fun feedback(input: String): String = process(input, openAiService::feedback)

    private fun process(input: String, call: (String) -> String): String {
        val log = feedbackRepository.save(FeedbackLog(inputText = input))
        val output = call(input)
        log.outputText = output
        feedbackRepository.save(log)
        return output
    }
}
