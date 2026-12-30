package com.portfolio.llmeval.repository

import com.portfolio.llmeval.domain.EvalRun
import org.springframework.data.jpa.repository.JpaRepository

interface EvalRunRepository : JpaRepository<EvalRun, Long> {
    fun findAllByOrderByCreatedAtDesc(): List<EvalRun>
}
