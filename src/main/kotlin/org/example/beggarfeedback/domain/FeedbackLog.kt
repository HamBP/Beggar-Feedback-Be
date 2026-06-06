package org.example.beggarfeedback.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "feedback_log")
class FeedbackLog(
    @Column(columnDefinition = "TEXT", nullable = false)
    val inputText: String,

    @Column(columnDefinition = "TEXT")
    var outputText: String? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
)
