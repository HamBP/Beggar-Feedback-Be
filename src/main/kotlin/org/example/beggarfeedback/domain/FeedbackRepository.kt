package org.example.beggarfeedback.domain

import org.springframework.data.jpa.repository.JpaRepository

interface FeedbackRepository : JpaRepository<FeedbackLog, Long>
