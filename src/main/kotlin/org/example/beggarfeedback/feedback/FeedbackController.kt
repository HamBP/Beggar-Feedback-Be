package org.example.beggarfeedback.feedback

import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class FeedbackController(private val feedbackService: FeedbackService) {

    @PostMapping(
        "/rationalize",
        consumes = [MediaType.TEXT_PLAIN_VALUE, MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.TEXT_PLAIN_VALUE],
    )
    fun rationalize(@RequestBody input: String): String =
        feedbackService.rationalize(input.trim())

    @PostMapping(
        "/feedback",
        consumes = [MediaType.TEXT_PLAIN_VALUE, MediaType.APPLICATION_JSON_VALUE],
        produces = [MediaType.TEXT_PLAIN_VALUE],
    )
    fun feedback(@RequestBody input: String): String =
        feedbackService.feedback(input.trim())
}
