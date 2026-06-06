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
    fun process(input: String): String {
        val log = feedbackRepository.save(FeedbackLog(inputText = input))

        val output = openAiService.transform(input)

        log.outputText = output
        feedbackRepository.save(log)

        return output
    }
}
