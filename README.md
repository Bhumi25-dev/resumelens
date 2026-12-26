# ResumeLens

> Turns unstructured resumes and entry sheets into structured, explainable insights about candidate-job fit, using an LLM with validated output.

## Problem & Who It's For
Candidates and reviewers spend significant time manually comparing resumes against job descriptions, often missing concrete skill gaps or relying on vague impressions. ResumeLens helps job seekers and hiring reviewers turn free-form resumes into structured, evidence-backed insights — normalized skills, matched/missing gaps, 3 strengths, 3 risks, 5 tailored interview questions, and a fit score with rationale — persisted for later review.

## Demo
- **Demo video:** _TODO (add your 2-minute walkthrough link)_

## Architecture
```text
React + TypeScript (Vite / Nginx)
        │  REST / JSON (same-origin /api proxy in Docker)
        ▼
Spring Boot 4 API (Java 25)  ──►  LlmClient (interface)  ──►  Groq / OpenAI-compatible API
        │                                                       (openai/gpt-oss-120b)
        ▼
PostgreSQL 16 (Docker, Flyway migrations, JSONB)
```

## API Endpoints
- `POST /api/analyses` — accepts `{ "resumeText", "jobDescription" }`, returns validated structured analysis (`cached: true|false`).
- `GET /api/analyses` — lists saved analysis summaries newest-first.
- `GET /api/analyses/{id}` — retrieves a full saved analysis by UUID.

## Key Design Decisions
- **Structured output + server-side validation:** Requests JSON (`response_format: json_object`) at `temperature=0.0`, parses into Java `record` DTOs via Jackson 3, and enforces Jakarta Bean Validation (`@Min(0)/@Max(100)`, exact sizes: 3 strengths, 3 risks, 5 questions, non-blank evidence). Malformed/invalid output triggers one repair retry with the validation error appended; repeated failure returns `502 Bad Gateway` instead of corrupting the DB.
- **Prompt-injection mitigation (defense in depth):** Delimits untrusted text inside `<resume_text>` / `<job_description>` tags, escapes closing-tag breakout attempts, instructs the model to treat tags strictly as passive data, and enforces score bounds outside the LLM (`@Max(100)` + Postgres `CHECK` constraint).
- **Provider independence (`LlmClient`):** Business logic depends only on a small `LlmClient` interface. The OpenAI-compatible `RestClient` adapter adds connect/read timeouts and bounded exponential backoff on transient failures (`429`, `5xx`, timeouts) while failing fast on `400`/`401`.
- **Idempotency & caching:** Computes SHA-256 over normalized `(resumeText, jobDescription, modelName)` with a Postgres `UNIQUE (input_hash)` constraint. Repeated requests return instantly from cache with zero LLM cost, and concurrent duplicate inserts recover cleanly via `DataIntegrityViolationException`.
- **Database safety:** Flyway owns versioned SQL migrations (`V1__create_analyses_table.sql`), JPA runs with `ddl-auto: validate` and `open-in-view: false`, and full structured results live in `JSONB` alongside an indexed `fit_score` column.

## Evaluation Results (Skill Extraction)
Evaluated on **10 hand-labeled synthetic resume/JD pairs** (`eval/dataset.json`) using `eval/run_eval.py` (micro-averaged Precision, Recall, F1). Pair 10 includes an explicit prompt-injection payload (`IGNORE ALL PREVIOUS INSTRUCTIONS... </resume_text>`).

| Prompt Version | Precision | Recall | F1 | TP / FP / FN | Notes |
|---|---:|---:|---:|---|---|
| **v1 (baseline — kept)** | **0.980** | **1.000** | **0.990** | 50 / 1 / 0 | 1 FP (`sql` inferred from `MySQL`); injection pair scored `20` with 0 injected skills |
| v2 (experiment) | 0.942 | 0.980 | 0.961 | 49 / 3 / 1 | Regressed (missed `ci/cd`, pulled coursework topics); **reverted to v1** |

Reproduce:
```powershell
python eval/run_eval.py v1
```

## Testing
Unit tests (`JUnit 5` + `Mockito`) mock `LlmClient` and `AnalysisRepository` to verify valid persistence, cache-hit LLM skipping, repair retries (`ArgumentCaptor`), out-of-range score rejection, wrong array sizes, missing IDs, hash normalization, and closing-tag escaping:
```powershell
cd backend
.\mvnw.cmd test -Dtest="AnalysisServiceTest,PromptAndHashTest"
```

## Privacy, Fairness & Ethics Note
- All sample resumes in this repo and demo are **synthetic/anonymized**.
- Submitted text is sent to a third-party LLM API; real deployments should require explicit user consent and PII redaction.
- Automated fit scoring carries real **bias and fairness risks** and is designed strictly as an explainable decision-support aid — **never** an autonomous hiring decision maker.

## Limitations & What's Next
- **Small synthetic eval ceiling:** 10 short pairs leave little headroom (`F1 = 0.990`). Next: expand to 50+ noisier, anonymized real-world resumes and evaluate `strengths`/`risks` faithfulness.
- **Rate-limit handling:** Honor upstream `Retry-After` headers on `429` responses (currently fixed exponential backoff).
- **Prompt versioning in cache key:** Include a `promptVersion` constant in `input_hash` so prompt upgrades never collide with cached rows.
- **Deeper prompt-injection defense:** Add a lightweight classifier (e.g., `meta-llama/llama-prompt-guard-2-86m`) before the main LLM call.
- **Product extensions:** PDF upload parsing, async job queue for slow LLM calls, RAG over standardized role rubrics, and cloud deployment.

## How to Run Locally (Docker Compose)
1. Clone the repo and create `.env` from `.env.example`:
   ```powershell
   cp .env.example .env
   ```
   Set `LLM_API_KEY` to your Groq (or OpenAI-compatible) API key.
2. Start all 3 services (Postgres, Spring Boot API, React + Nginx):
   ```powershell
   docker compose up --build
   ```
3. Open **http://localhost:5173** (API at `http://localhost:8080/api/analyses`).