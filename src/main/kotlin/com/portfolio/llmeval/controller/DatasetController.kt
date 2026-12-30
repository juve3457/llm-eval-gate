package com.portfolio.llmeval.controller

import com.portfolio.llmeval.dto.BulkCreateCasesRequest
import com.portfolio.llmeval.dto.CaseResponse
import com.portfolio.llmeval.dto.CreateDatasetRequest
import com.portfolio.llmeval.dto.DatasetResponse
import com.portfolio.llmeval.service.DatasetService
import jakarta.validation.Valid
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/datasets")
class DatasetController(private val datasetService: DatasetService) {

    @PostMapping
    @Operation(summary = "Create an evaluation dataset")
    fun createDataset(
        @Valid @RequestBody request: CreateDatasetRequest
    ): ResponseEntity<DatasetResponse> {
        val response = datasetService.createDataset(request)
        return ResponseEntity.created(URI.create("/api/datasets/${response.id}")).body(response)
    }

    @GetMapping
    @Operation(summary = "List evaluation datasets")
    fun getDatasets(): ResponseEntity<List<DatasetResponse>> =
        ResponseEntity.ok(datasetService.getDatasets())

    @GetMapping("/{datasetId}")
    @Operation(summary = "Get a dataset")
    fun getDataset(@PathVariable datasetId: Long): ResponseEntity<DatasetResponse> =
        ResponseEntity.ok(datasetService.getDataset(datasetId))

    @PostMapping("/{datasetId}/cases/bulk")
    @Operation(summary = "Add golden cases in bulk")
    fun addCasesBulk(
        @PathVariable datasetId: Long,
        @Valid @RequestBody request: BulkCreateCasesRequest
    ): ResponseEntity<List<CaseResponse>> =
        ResponseEntity.status(201).body(datasetService.addCasesBulk(datasetId, request))

    @GetMapping("/{datasetId}/cases")
    @Operation(summary = "List golden cases for a dataset")
    fun getCases(@PathVariable datasetId: Long): ResponseEntity<List<CaseResponse>> =
        ResponseEntity.ok(datasetService.getCases(datasetId))
}
