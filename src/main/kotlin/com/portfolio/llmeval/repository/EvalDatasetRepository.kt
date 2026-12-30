package com.portfolio.llmeval.repository

import com.portfolio.llmeval.domain.EvalDataset
import org.springframework.data.jpa.repository.JpaRepository

interface EvalDatasetRepository : JpaRepository<EvalDataset, Long> {
    fun existsByName(name: String): Boolean
    fun findAllByOrderByCreatedAtDesc(): List<EvalDataset>
}
