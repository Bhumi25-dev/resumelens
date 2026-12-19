# ResumeLens

> Turns unstructured resumes and entry sheets into structured, explainable insights about candidate-job fit, using an LLM with validated output.

## Problem & Who It's For
Candidates and recruiters spend significant time manually comparing resumes against job descriptions, often missing skill gaps or relying on vague impressions. ResumeLens helps job seekers (and reviewers) quickly understand how well a resume matches a target role—with quoted evidence, actionable risks, and tailored interview questions.

## Demo & Live URL
- **Demo video:** _TODO (2-minute walkthrough)_
- **Live URL:** _TODO_

## Architecture
```text
React + TypeScript (or Android) client
        │  REST / JSON
        ▼
Spring Boot API  ──►  LlmClient (interface)  ──►  Groq / OpenAI-compatible API
        │
        ▼
Postgres (Docker)
```

## Key Design Decisions
- **Structured output + server-side validation:** _TODO_
- **Prompt-injection mitigation:** _TODO_
- **Provider independence (`LlmClient`):** _TODO_
- **Caching / idempotency & retries:** _TODO_

## Evaluation Results (Skill Extraction)
Evaluated on 10 hand-labeled synthetic resume/JD pairs.

| Prompt Version | Precision | Recall | Notes |
|---|---|---|---|
| v1 (baseline) | _TODO_ | _TODO_ | _TODO_ |
| v2 (improved) | _TODO_ | _TODO_ | _TODO_ |

## Privacy & Ethics Note
- All sample resumes in this repo and demo are **synthetic/anonymized**.
- Resume text is sent to a third-party LLM API; avoid uploading sensitive PII without user consent.
- Automated fit scoring carries bias and fairness risks and is intended as a decision-support tool, **not** a hiring decision maker.

## Limitations & What's Next
- _TODO (e.g., RAG over a roles dataset, bias audits, PDF parsing, async queue for slow LLM calls)_

## How to Run Locally
_TODO (target: `docker compose up` + `.env`)_
