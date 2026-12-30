CREATE TABLE eval_datasets (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    description VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE eval_cases (
    id BIGSERIAL PRIMARY KEY,
    dataset_id BIGINT NOT NULL REFERENCES eval_datasets(id) ON DELETE CASCADE,
    question TEXT NOT NULL,
    reference_context TEXT NOT NULL,
    expected_facts TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE eval_runs (
    id BIGSERIAL PRIMARY KEY,
    dataset_id BIGINT NOT NULL REFERENCES eval_datasets(id) ON DELETE CASCADE,
    model_name VARCHAR(100) NOT NULL,
    prompt_version VARCHAR(100) NOT NULL,
    gate_status VARCHAR(20) NOT NULL CHECK (gate_status IN ('PASSED', 'FAILED')),
    total_cases INT NOT NULL,
    avg_faithfulness DOUBLE PRECISION NOT NULL,
    avg_fact_recall DOUBLE PRECISION NOT NULL,
    avg_relevance DOUBLE PRECISION NOT NULL,
    hallucination_rate DOUBLE PRECISION NOT NULL,
    p95_latency_ms BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE eval_results (
    id BIGSERIAL PRIMARY KEY,
    run_id BIGINT NOT NULL REFERENCES eval_runs(id) ON DELETE CASCADE,
    case_id BIGINT NOT NULL REFERENCES eval_cases(id) ON DELETE CASCADE,
    actual_answer TEXT NOT NULL,
    latency_ms BIGINT NOT NULL,
    faithfulness DOUBLE PRECISION NOT NULL,
    fact_recall DOUBLE PRECISION NOT NULL,
    relevance DOUBLE PRECISION NOT NULL,
    hallucinated BOOLEAN NOT NULL,
    reason TEXT
);
