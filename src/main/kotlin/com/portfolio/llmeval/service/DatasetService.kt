package com.portfolio.llmeval.service

import com.portfolio.llmeval.domain.EvalCase
import com.portfolio.llmeval.domain.EvalDataset
import com.portfolio.llmeval.dto.BulkCreateCasesRequest
import com.portfolio.llmeval.dto.CaseResponse
import com.portfolio.llmeval.dto.CreateDatasetRequest
import com.portfolio.llmeval.dto.DatasetResponse
import com.portfolio.llmeval.exception.DatasetNotFoundException
import com.portfolio.llmeval.exception.DuplicateDatasetNameException
import com.portfolio.llmeval.repository.EvalCaseRepository
import com.portfolio.llmeval.repository.EvalDatasetRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper

@Service
class DatasetService(
    private val datasetRepository: EvalDatasetRepository,
    private val caseRepository: EvalCaseRepository,
    private val objectMapper: ObjectMapper
) {

    @Transactional
    fun createDataset(request: CreateDatasetRequest): DatasetResponse {
        val name = request.name.trim()
        if (datasetRepository.existsByName(name)) {
            throw DuplicateDatasetNameException(name)
        }
        val dataset = datasetRepository.save(
            EvalDataset(
                name = name,
                description = request.description
            )
        )
        return dataset.toResponse(caseCount = 0)
    }

    @Transactional(readOnly = true)
    fun getDatasets(): List<DatasetResponse> =
        datasetRepository.findAllByOrderByCreatedAtDesc().map { dataset ->
            dataset.toResponse(caseRepository.countByDatasetId(dataset.id ?: error("Dataset id is missing")).toInt())
        }

    @Transactional(readOnly = true)
    fun getDataset(datasetId: Long): DatasetResponse {
        val dataset = datasetRepository.findById(datasetId)
            .orElseThrow { DatasetNotFoundException(datasetId) }
        return dataset.toResponse(caseRepository.countByDatasetId(datasetId).toInt())
    }

    @Transactional
    fun addCasesBulk(datasetId: Long, request: BulkCreateCasesRequest): List<CaseResponse> {
        val dataset = datasetRepository.findById(datasetId)
            .orElseThrow { DatasetNotFoundException(datasetId) }
        val cases = request.cases.map { createRequest ->
            val normalizedFacts = createRequest.expectedFacts
                .map(String::trim)
                .filter(String::isNotBlank)
            EvalCase(
                dataset = dataset,
                question = createRequest.question,
                referenceContext = createRequest.referenceContext,
                expectedFacts = objectMapper.writeValueAsString(normalizedFacts)
            )
        }
        return caseRepository.saveAll(cases).map(::toCaseResponse)
    }

    @Transactional(readOnly = true)
    fun getCases(datasetId: Long): List<CaseResponse> {
        if (!datasetRepository.existsById(datasetId)) {
            throw DatasetNotFoundException(datasetId)
        }
        return caseRepository.findAllByDatasetIdOrderByIdAsc(datasetId)
            .map(::toCaseResponse)
    }

    private fun EvalDataset.toResponse(caseCount: Int): DatasetResponse =
        DatasetResponse(
            id = id ?: error("Dataset id is missing"),
            name = name,
            description = description,
            caseCount = caseCount,
            createdAt = createdAt
        )

    private fun toCaseResponse(evalCase: EvalCase): CaseResponse =
        CaseResponse(
            id = evalCase.id ?: error("Case id is missing"),
            datasetId = evalCase.dataset.id ?: error("Dataset id is missing"),
            question = evalCase.question,
            referenceContext = evalCase.referenceContext,
            expectedFacts = objectMapper.readValue(
                evalCase.expectedFacts,
                Array<String>::class.java
            ).toList(),
            createdAt = evalCase.createdAt
        )
}
