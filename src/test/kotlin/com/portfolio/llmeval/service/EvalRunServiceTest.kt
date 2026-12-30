package com.portfolio.llmeval.service

import com.portfolio.llmeval.domain.EvalCase
import com.portfolio.llmeval.domain.EvalDataset
import com.portfolio.llmeval.domain.EvalResult
import com.portfolio.llmeval.domain.EvalRun
import com.portfolio.llmeval.domain.GateStatus
import com.portfolio.llmeval.dto.CreateEvalRunRequest
import com.portfolio.llmeval.dto.ModelOutputItem
import com.portfolio.llmeval.eval.EvalJudge
import com.portfolio.llmeval.eval.EvalScore
import com.portfolio.llmeval.repository.EvalCaseRepository
import com.portfolio.llmeval.repository.EvalDatasetRepository
import com.portfolio.llmeval.repository.EvalResultRepository
import com.portfolio.llmeval.repository.EvalRunRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyList
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import tools.jackson.databind.json.JsonMapper
import java.time.Instant
import java.util.Optional

class EvalRunServiceTest {

    private lateinit var datasetRepository: EvalDatasetRepository
    private lateinit var caseRepository: EvalCaseRepository
    private lateinit var runRepository: EvalRunRepository
    private lateinit var resultRepository: EvalResultRepository
    private lateinit var judge: EvalJudge
    private lateinit var service: EvalRunService

    @BeforeEach
    fun setUp() {
        datasetRepository = mock(EvalDatasetRepository::class.java)
        caseRepository = mock(EvalCaseRepository::class.java)
        runRepository = mock(EvalRunRepository::class.java)
        resultRepository = mock(EvalResultRepository::class.java)
        judge = mock(EvalJudge::class.java)
        service = EvalRunService(
            datasetRepository,
            caseRepository,
            runRepository,
            resultRepository,
            judge,
            JsonMapper.builder().build(),
            0.85,
            0.80,
            0.15
        )
        `when`(runRepository.save(any(EvalRun::class.java))).thenAnswer { invocation ->
            invocation.getArgument<EvalRun>(0).apply { id = 1L }
        }
        `when`(resultRepository.saveAll(anyList<EvalResult>())).thenAnswer { invocation ->
            invocation.getArgument<Iterable<EvalResult>>(0).mapIndexed { index, result ->
                result.apply { id = index.toLong() + 1 }
            }
        }
    }

    @Test
    fun `passing run meets thresholds`() {
        val dataset = dataset()
        val evalCase = evalCase(dataset)
        `when`(datasetRepository.findById(10L)).thenReturn(Optional.of(dataset))
        `when`(caseRepository.findAllByDatasetIdOrderByIdAsc(10L))
            .thenReturn(listOf(evalCase))
        `when`(judge.evaluate("Question?", "Context", listOf("Paris"), "Answer"))
            .thenReturn(EvalScore(0.90, 0.90, 0.80, false, "good"))

        val response = service.executeRun(request())

        assertEquals(GateStatus.PASSED, response.gateStatus)
        assertEquals(0.90, response.avgFaithfulness)
        assertEquals(0.90, response.avgFactRecall)
    }

    @Test
    fun `failing run triggers failed gate`() {
        val dataset = dataset()
        val evalCase = evalCase(dataset)
        `when`(datasetRepository.findById(10L)).thenReturn(Optional.of(dataset))
        `when`(caseRepository.findAllByDatasetIdOrderByIdAsc(10L))
            .thenReturn(listOf(evalCase))
        `when`(judge.evaluate("Question?", "Context", listOf("Paris"), "Answer"))
            .thenReturn(EvalScore(0.60, 0.50, 0.80, true, "bad"))

        val response = service.executeRun(request())

        assertEquals(GateStatus.FAILED, response.gateStatus)
        assertEquals(1.0, response.hallucinationRate)
    }

    @Test
    fun `compare runs computes exact deltas and detects regression`() {
        val dataset = dataset()
        val baseline = run(dataset, 1L, GateStatus.PASSED, 0.90, 0.80, 0.70, 0.10, 100)
        val candidate = run(dataset, 2L, GateStatus.FAILED, 0.82, 0.85, 0.75, 0.20, 140)
        `when`(runRepository.findById(1L)).thenReturn(Optional.of(baseline))
        `when`(runRepository.findById(2L)).thenReturn(Optional.of(candidate))

        val comparison = service.compareRuns(1L, 2L)

        assertEquals(-0.08, comparison.deltaFaithfulness)
        assertEquals(0.05, comparison.deltaFactRecall)
        assertEquals(0.05, comparison.deltaRelevance)
        assertEquals(0.10, comparison.deltaHallucinationRate)
        assertEquals(40L, comparison.deltaP95LatencyMs)
        assertTrue(comparison.regressionDetected)
        assertFalse(comparison.baseline.gateStatus == GateStatus.FAILED)
    }

    private fun request(): CreateEvalRunRequest =
        CreateEvalRunRequest(
            datasetId = 10L,
            modelName = "test-model",
            promptVersion = "v1",
            outputs = listOf(ModelOutputItem(100L, "Answer", 120L))
        )

    private fun dataset(): EvalDataset =
        EvalDataset(id = 10L, name = "Dataset", createdAt = Instant.parse("2026-01-01T00:00:00Z"))

    private fun evalCase(dataset: EvalDataset): EvalCase =
        EvalCase(
            id = 100L,
            dataset = dataset,
            question = "Question?",
            referenceContext = "Context",
            expectedFacts = "[\"Paris\"]"
        )

    private fun run(
        dataset: EvalDataset,
        id: Long,
        status: GateStatus,
        faithfulness: Double,
        factRecall: Double,
        relevance: Double,
        hallucinationRate: Double,
        p95LatencyMs: Long
    ): EvalRun =
        EvalRun(
            id = id,
            dataset = dataset,
            modelName = "model",
            promptVersion = "v1",
            gateStatus = status,
            totalCases = 1,
            avgFaithfulness = faithfulness,
            avgFactRecall = factRecall,
            avgRelevance = relevance,
            hallucinationRate = hallucinationRate,
            p95LatencyMs = p95LatencyMs,
            createdAt = Instant.parse("2026-01-01T00:00:00Z")
        )
}
