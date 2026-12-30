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

@Entity
@Table(name = "eval_results")
class EvalResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "run_id", nullable = false)
    var run: EvalRun = EvalRun(),

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    var evalCase: EvalCase = EvalCase(),

    @Column(name = "actual_answer", nullable = false, columnDefinition = "TEXT")
    var actualAnswer: String = "",

    @Column(name = "latency_ms", nullable = false)
    var latencyMs: Long = 0,

    @Column(nullable = false)
    var faithfulness: Double = 0.0,

    @Column(name = "fact_recall", nullable = false)
    var factRecall: Double = 0.0,

    @Column(nullable = false)
    var relevance: Double = 0.0,

    @Column(nullable = false)
    var hallucinated: Boolean = false,

    @Column(columnDefinition = "TEXT")
    var reason: String? = null
)
