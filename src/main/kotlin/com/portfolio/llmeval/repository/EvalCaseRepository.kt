package com.portfolio.llmeval.repository

import com.portfolio.llmeval.domain.EvalCase
import org.springframework.data.jpa.repository.JpaRepository

interface EvalCaseRepository : JpaRepository<EvalCase, Long> {
    fun findAllByDatasetIdOrderByIdAsc(datasetId: Long): List<EvalCase>
    fun countByDatasetId(datasetId: Long): Long
}
