package com.portfolio.llmeval.repository

import com.portfolio.llmeval.domain.EvalResult
import org.springframework.data.jpa.repository.JpaRepository

interface EvalResultRepository : JpaRepository<EvalResult, Long> {
    fun findAllByRunIdOrderByIdAsc(runId: Long): List<EvalResult>
}
