package com.portfolio.llmeval.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "eval_cases")
class EvalCase(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dataset_id", nullable = false)
    var dataset: EvalDataset = EvalDataset(),

    @Column(nullable = false, columnDefinition = "TEXT")
    var question: String = "",

    @Column(name = "reference_context", nullable = false, columnDefinition = "TEXT")
    var referenceContext: String = "",

    @Column(name = "expected_facts", nullable = false, columnDefinition = "TEXT")
    var expectedFacts: String = "",

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now()
)
