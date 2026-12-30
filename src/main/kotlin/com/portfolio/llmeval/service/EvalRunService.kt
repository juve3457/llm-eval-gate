package com.portfolio.llmeval.service

import com.portfolio.llmeval.domain.EvalResult
import com.portfolio.llmeval.domain.EvalRun
import com.portfolio.llmeval.domain.GateStatus
import com.portfolio.llmeval.dto.CreateEvalRunRequest
import com.portfolio.llmeval.dto.EvalResultResponse
import com.portfolio.llmeval.dto.EvalRunDetailResponse
import com.portfolio.llmeval.dto.EvalRunResponse
import com.portfolio.llmeval.dto.RunComparisonResponse
import com.portfolio.llmeval.eval.EvalJudge
import com.portfolio.llmeval.exception.DatasetNotFoundException
import com.portfolio.llmeval.exception.RunNotFoundException
import com.portfolio.llmeval.repository.EvalCaseRepository
import com.portfolio.llmeval.repository.EvalDatasetRepository
import com.portfolio.llmeval.repository.EvalResultRepository
import com.portfolio.llmeval.repository.EvalRunRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import kotlin.math.ceil
import kotlin.math.round

@Service
class EvalRunService(
    private val datasetRepository: EvalDatasetRepository,
    private val caseRepository: EvalCaseRepository,
    private val runRepository: EvalRunRepository,
    private val resultRepository: EvalResultRepository,
    private val evalJudge: EvalJudge,
    private val objectMapper: ObjectMapper,
    @Value("\${app.eval.min-faithfulness:0.85}")
    private val minFaithfulness: Double,
    @Value("\${app.eval.min-fact-recall:0.80}")
    private val minFactRecall: Double,
    @Value("\${app.eval.max-hallucination-rate:0.15}")
    private val maxHallucinationRate: Double
) {

    @Transactional
    fun executeRun(request: CreateEvalRunRequest): EvalRunDetailResponse {
        if (request.outputs.isEmpty()) {
            throw IllegalArgumentException("outputs must not be empty")
        }
        val dataset = datasetRepository.findById(request.datasetId)
            .orElseThrow { DatasetNotFoundException(request.datasetId) }
        val casesById = caseRepository.findAllByDatasetIdOrderByIdAsc(request.datasetId)
            .associateBy { it.id ?: error("Case id is missing") }

        val evaluations = request.outputs.map { output ->
            val evalCase = casesById[output.caseId]
                ?: throw IllegalArgumentException(
                    "Case ${output.caseId} does not belong to dataset ${request.datasetId}"
                )
            val expectedFacts = objectMapper.readValue(
                evalCase.expectedFacts,
                Array<String>::class.java
            ).toList()
            val score = evalJudge.evaluate(
                evalCase.question,
                evalCase.referenceContext,
                expectedFacts,
                output.actualAnswer
            )
            Evaluation(evalCase, output.actualAnswer, output.latencyMs, score)
        }

        val totalCases = evaluations.size
        val avgFaithfulness = roundToFour(
            evaluations.sumOf { it.score.faithfulness } / totalCases
        )
        val avgFactRecall = roundToFour(
            evaluations.sumOf { it.score.factRecall } / totalCases
        )
        val avgRelevance = roundToFour(
            evaluations.sumOf { it.score.relevance } / totalCases
        )
        val hallucinationRate = roundToFour(
            evaluations.count { it.score.hallucinated }.toDouble() / totalCases
        )
        val sortedLatencies = evaluations.map { it.latencyMs }.sorted()
        val p95Index = (ceil(0.95 * sortedLatencies.size).toInt() - 1)
            .coerceIn(0, sortedLatencies.lastIndex)
        val p95LatencyMs = sortedLatencies[p95Index]
        val gateStatus = if (
            avgFaithfulness >= minFaithfulness &&
            avgFactRecall >= minFactRecall &&
            hallucinationRate <= maxHallucinationRate
        ) {
            GateStatus.PASSED
        } else {
            GateStatus.FAILED
        }

        val run = runRepository.save(
            EvalRun(
                dataset = dataset,
                modelName = request.modelName,
                promptVersion = request.promptVersion,
                gateStatus = gateStatus,
                totalCases = totalCases,
                avgFaithfulness = avgFaithfulness,
                avgFactRecall = avgFactRecall,
                avgRelevance = avgRelevance,
                hallucinationRate = hallucinationRate,
                p95LatencyMs = p95LatencyMs
            )
        )
        val results = evaluations.map { evaluation ->
            EvalResult(
                run = run,
                evalCase = evaluation.evalCase,
                actualAnswer = evaluation.actualAnswer,
                latencyMs = evaluation.latencyMs,
                faithfulness = evaluation.score.faithfulness,
                factRecall = evaluation.score.factRecall,
                relevance = evaluation.score.relevance,
                hallucinated = evaluation.score.hallucinated,
                reason = evaluation.score.reason
            )
        }
        val savedResults = resultRepository.saveAll(results)
        return run.toDetailResponse(savedResults.map(::toResultResponse))
    }

    @Transactional(readOnly = true)
    fun getRuns(): List<EvalRunResponse> =
        runRepository.findAllByOrderByCreatedAtDesc().map(::toRunResponse)

    @Transactional(readOnly = true)
    fun getRun(runId: Long): EvalRunDetailResponse {
        val run = runRepository.findById(runId)
            .orElseThrow { RunNotFoundException(runId) }
        val results = resultRepository.findAllByRunIdOrderByIdAsc(runId)
            .map(::toResultResponse)
        return run.toDetailResponse(results)
    }

    @Transactional(readOnly = true)
    fun compareRuns(baselineId: Long, candidateId: Long): RunComparisonResponse {
        val baseline = runRepository.findById(baselineId)
            .orElseThrow { RunNotFoundException(baselineId) }
        val candidate = runRepository.findById(candidateId)
            .orElseThrow { RunNotFoundException(candidateId) }
        val baselineResponse = toRunResponse(baseline)
        val candidateResponse = toRunResponse(candidate)
        val deltaFaithfulness = roundToFour(
            candidate.avgFaithfulness - baseline.avgFaithfulness
        )
        val deltaFactRecall = roundToFour(
            candidate.avgFactRecall - baseline.avgFactRecall
        )
        val deltaRelevance = roundToFour(
            candidate.avgRelevance - baseline.avgRelevance
        )
        val deltaHallucinationRate = roundToFour(
            candidate.hallucinationRate - baseline.hallucinationRate
        )
        val regressionDetected =
            candidate.gateStatus == GateStatus.FAILED ||
                deltaHallucinationRate > 0.05 ||
                deltaFaithfulness < -0.05
        return RunComparisonResponse(
            baseline = baselineResponse,
            candidate = candidateResponse,
            deltaFaithfulness = deltaFaithfulness,
            deltaFactRecall = deltaFactRecall,
            deltaRelevance = deltaRelevance,
            deltaHallucinationRate = deltaHallucinationRate,
            deltaP95LatencyMs = candidate.p95LatencyMs - baseline.p95LatencyMs,
            regressionDetected = regressionDetected
        )
    }

    private fun EvalRun.toDetailResponse(results: List<EvalResultResponse>): EvalRunDetailResponse =
        EvalRunDetailResponse(
            id = id ?: error("Run id is missing"),
            datasetId = dataset.id ?: error("Dataset id is missing"),
            datasetName = dataset.name,
            modelName = modelName,
            promptVersion = promptVersion,
            gateStatus = gateStatus,
            totalCases = totalCases,
            avgFaithfulness = avgFaithfulness,
            avgFactRecall = avgFactRecall,
            avgRelevance = avgRelevance,
            hallucinationRate = hallucinationRate,
            p95LatencyMs = p95LatencyMs,
            createdAt = createdAt,
            results = results
        )

    private fun toRunResponse(run: EvalRun): EvalRunResponse =
        EvalRunResponse(
            id = run.id ?: error("Run id is missing"),
            datasetId = run.dataset.id ?: error("Dataset id is missing"),
            datasetName = run.dataset.name,
            modelName = run.modelName,
            promptVersion = run.promptVersion,
            gateStatus = run.gateStatus,
            totalCases = run.totalCases,
            avgFaithfulness = run.avgFaithfulness,
            avgFactRecall = run.avgFactRecall,
            avgRelevance = run.avgRelevance,
            hallucinationRate = run.hallucinationRate,
            p95LatencyMs = run.p95LatencyMs,
            createdAt = run.createdAt
        )

    private fun toResultResponse(result: EvalResult): EvalResultResponse =
        EvalResultResponse(
            id = result.id ?: error("Result id is missing"),
            caseId = result.evalCase.id ?: error("Case id is missing"),
            question = result.evalCase.question,
            actualAnswer = result.actualAnswer,
            latencyMs = result.latencyMs,
            faithfulness = result.faithfulness,
            factRecall = result.factRecall,
            relevance = result.relevance,
            hallucinated = result.hallucinated,
            reason = result.reason
        )

    private fun roundToFour(value: Double): Double =
        round(value * 10_000) / 10_000

    private data class Evaluation(
        val evalCase: com.portfolio.llmeval.domain.EvalCase,
        val actualAnswer: String,
        val latencyMs: Long,
        val score: com.portfolio.llmeval.eval.EvalScore
    )
}
