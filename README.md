# LLM Evaluation & CI Regression Gate

## Overview & motivation

Production AI features need measurable quality gates, not only prompt demos. This project provides a Spring Boot API for golden datasets, model outputs, deterministic evaluation, regression comparison, and CI gate status. It helps teams detect answer drift, weak grounding, fact omissions, hallucinations, relevance regressions, and latency regressions before a model/prompt change reaches production.

## Tech stack

- Kotlin, Java 21, Gradle Kotlin DSL
- Spring Boot 4.2.1, Spring Data JPA, Validation
- PostgreSQL 16, Flyway
- Heuristic evaluation engine with pluggable `EvalJudge`
- Springdoc OpenAPI / Swagger UI
- JUnit 5 and Mockito
- GitHub Actions

## Architecture flow

1. Create a dataset.
2. Add golden cases with questions, reference context, and expected facts.
3. Submit model outputs for all cases to `POST /api/runs`.
4. The heuristic judge scores faithfulness, fact recall, relevance, and hallucination.
5. The run service aggregates metrics, computes P95 latency, and sets `PASSED` or `FAILED`.
6. Compare baseline/candidate runs through `GET /api/runs/compare`.
7. CI can fail when a live run is `FAILED` or comparison detects regression.

## Sample benchmark / comparison

| Model/prompt | Faithfulness | Fact Recall | Hallucination Rate | P95 Latency | Gate Status |
|---|---:|---:|---:|---:|---|
| `v1-naive` | 0.72 | 0.68 | 0.31 | 920 ms | FAILED |
| `v2-grounded` | 0.91 | 0.87 | 0.08 | 760 ms | PASSED |

## Quick start

```powershell
docker compose up -d
.\gradlew.bat bootRun
```

Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

The Compose service exposes PostgreSQL on `localhost:5437`, database `llm_eval_gate`, user/password `postgres`.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/datasets` | Create dataset |
| GET | `/api/datasets` | List datasets |
| GET | `/api/datasets/{datasetId}` | Get dataset |
| POST | `/api/datasets/{datasetId}/cases/bulk` | Add golden cases |
| GET | `/api/datasets/{datasetId}/cases` | List golden cases |
| POST | `/api/runs` | Execute evaluation run |
| GET | `/api/runs` | List runs |
| GET | `/api/runs/{runId}` | Get run detail |
| GET | `/api/runs/compare?baselineId=1&candidateId=2` | Compare runs |

## Windows-compatible `curl.exe` examples

Create a dataset:

```powershell
curl.exe -X POST "http://localhost:8080/api/datasets" -H "Content-Type: application/json" -d "{\"name\":\"support-golden\",\"description\":\"Support answers\"}"
```

Add golden cases:

```powershell
curl.exe -X POST "http://localhost:8080/api/datasets/1/cases/bulk" -H "Content-Type: application/json" -d "{\"cases\":[{\"question\":\"What is the capital of France?\",\"referenceContext\":\"Paris is the capital of France.\",\"expectedFacts\":[\"Paris\",\"capital of France\"]}]}"
```

Execute a run:

```powershell
curl.exe -X POST "http://localhost:8080/api/runs" -H "Content-Type: application/json" -d "{\"datasetId\":1,\"modelName\":\"gpt-demo\",\"promptVersion\":\"v2-grounded\",\"outputs\":[{\"caseId\":1,\"actualAnswer\":\"Paris is the capital of France.\",\"latencyMs\":420}]}"
```

Compare runs:

```powershell
curl.exe "http://localhost:8080/api/runs/compare?baselineId=1&candidateId=2"
```

## Tests

```powershell
.\gradlew.bat test
.\gradlew.bat build -x test
```

Unit tests use JUnit 5 and Mockito and do not require Docker or a live PostgreSQL instance.
