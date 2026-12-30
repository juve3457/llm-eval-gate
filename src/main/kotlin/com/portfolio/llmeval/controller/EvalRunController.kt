package com.portfolio.llmeval.controller

import com.portfolio.llmeval.dto.CreateEvalRunRequest
import com.portfolio.llmeval.dto.EvalRunDetailResponse
import com.portfolio.llmeval.dto.EvalRunResponse
import com.portfolio.llmeval.dto.RunComparisonResponse
import com.portfolio.llmeval.service.EvalRunService
import jakarta.validation.Valid
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/runs")
class EvalRunController(private val runService: EvalRunService) {

    @PostMapping
    @Operation(summary = "Execute an evaluation run")
    fun createRun(
        @Valid @RequestBody request: CreateEvalRunRequest
    ): ResponseEntity<EvalRunDetailResponse> {
        val response = runService.executeRun(request)
        return ResponseEntity.created(URI.create("/api/runs/${response.id}")).body(response)
    }

    @GetMapping
    @Operation(summary = "List evaluation runs")
    fun getRuns(): ResponseEntity<List<EvalRunResponse>> =
        ResponseEntity.ok(runService.getRuns())

    @GetMapping("/{runId}")
    @Operation(summary = "Get an evaluation run")
    fun getRun(@PathVariable runId: Long): ResponseEntity<EvalRunDetailResponse> =
        ResponseEntity.ok(runService.getRun(runId))

    @GetMapping("/compare")
    @Operation(summary = "Compare baseline and candidate runs")
    fun compareRuns(
        @RequestParam baselineId: Long,
        @RequestParam candidateId: Long
    ): ResponseEntity<RunComparisonResponse> =
        ResponseEntity.ok(runService.compareRuns(baselineId, candidateId))
}
