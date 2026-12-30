package com.portfolio.llmeval.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "eval_runs")
class EvalRun(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dataset_id", nullable = false)
    var dataset: EvalDataset = EvalDataset(),

    @Column(name = "model_name", nullable = false, length = 100)
    var modelName: String = "",

    @Column(name = "prompt_version", nullable = false, length = 100)
    var promptVersion: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "gate_status", nullable = false, length = 20)
    var gateStatus: GateStatus = GateStatus.PASSED,

    @Column(name = "total_cases", nullable = false)
    var totalCases: Int = 0,

    @Column(name = "avg_faithfulness", nullable = false)
    var avgFaithfulness: Double = 0.0,

    @Column(name = "avg_fact_recall", nullable = false)
    var avgFactRecall: Double = 0.0,

    @Column(name = "avg_relevance", nullable = false)
    var avgRelevance: Double = 0.0,

    @Column(name = "hallucination_rate", nullable = false)
    var hallucinationRate: Double = 0.0,

    @Column(name = "p95_latency_ms", nullable = false)
    var p95LatencyMs: Long = 0,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now()
)
