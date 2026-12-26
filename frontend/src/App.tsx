import { useEffect, useState } from "react";
import { createAnalysis, getAnalysis, listAnalyses } from "./api";
import type { AnalysisResponse, AnalysisSummary } from "./types";
import "./App.css";

function scoreClass(score: number): string {
  if (score >= 75) return "score-high";
  if (score >= 50) return "score-mid";
  return "score-low";
}

export default function App() {
  const [resumeText, setResumeText] = useState("");
  const [jobDescription, setJobDescription] = useState("");
  const [analysis, setAnalysis] = useState<AnalysisResponse | null>(null);
  const [history, setHistory] = useState<AnalysisSummary[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function refreshHistory() {
    try {
      const items = await listAnalyses();
      setHistory(items);
    } catch {
      // backend may still be starting
    }
  }

  useEffect(() => {
    refreshHistory();
  }, []);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    if (!resumeText.trim() || !jobDescription.trim()) {
      setError("Please paste both a resume and a job description.");
      return;
    }
    setLoading(true);
    try {
      const resp = await createAnalysis(resumeText, jobDescription);
      setAnalysis(resp);
      await refreshHistory();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Something went wrong.");
    } finally {
      setLoading(false);
    }
  }

  async function handleSelectHistory(id: string) {
    setError(null);
    setLoading(true);
    try {
      const resp = await getAnalysis(id);
      setAnalysis(resp);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load analysis.");
    } finally {
      setLoading(false);
    }
  }

  return (
      <div className="layout">
        <aside className="sidebar">
          <div className="brand">
            <span className="brand-dot" />
            <h1>ResumeLens</h1>
          </div>
          <p className="subtitle">Structured, explainable candidate-job fit.</p>

          <div className="history-header">
            <h2>History</h2>
            <span>{history.length}</span>
          </div>

          <div className="history-list">
            {history.length === 0 ? (
                <p className="muted small">No saved analyses yet.</p>
            ) : (
                history.map((item) => (
                    <button
                        key={item.id}
                        type="button"
                        className={`history-item ${analysis?.id === item.id ? "active" : ""}`}
                        onClick={() => handleSelectHistory(item.id)}
                    >
                      <div className="history-top">
                  <span className={`score-pill ${scoreClass(item.fitScore)}`}>
                    {item.fitScore}/100
                  </span>
                        <span className="muted small">
                    {new Date(item.createdAt).toLocaleDateString()}
                  </span>
                      </div>
                      <p className="history-preview">{item.jdPreview}</p>
                    </button>
                ))
            )}
          </div>
        </aside>

        <main className="main">
          <form className="card form-card" onSubmit={handleSubmit}>
            <div className="form-grid">
              <label>
                <span>Resume / Entry Sheet Text</span>
                <textarea
                    rows={7}
                    value={resumeText}
                    onChange={(e) => setResumeText(e.target.value)}
                    placeholder="Paste synthetic/anonymized resume text..."
                />
              </label>
              <label>
                <span>Job Description</span>
                <textarea
                    rows={7}
                    value={jobDescription}
                    onChange={(e) => setJobDescription(e.target.value)}
                    placeholder="Paste target job description..."
                />
              </label>
            </div>
            <div className="form-actions">
            <span className="muted small">
              Demo tip: use synthetic resumes only (text is sent to an LLM API).
            </span>
              <button className="btn-primary" type="submit" disabled={loading}>
                {loading ? "Analyzing..." : "Analyze Fit"}
              </button>
            </div>
            {error && <div className="error-banner">{error}</div>}
          </form>

          {analysis && (
              <section className="results">
                <div className="card score-card">
                  <div>
                    <div className="meta-row">
                      <span className="badge">{analysis.modelName}</span>
                      {analysis.cached && <span className="badge badge-cached">Cached</span>}
                    </div>
                    <h2>Fit Assessment</h2>
                    <p className="rationale">{analysis.result.rationale}</p>
                  </div>
                  <div className={`score-circle ${scoreClass(analysis.result.fitScore)}`}>
                    <strong>{analysis.result.fitScore}</strong>
                    <span>/ 100</span>
                  </div>
                </div>

                <div className="two-col">
                  <div className="card">
                    <h3>Matched Skills ({analysis.result.matched.length})</h3>
                    <div className="chips">
                      {analysis.result.matched.map((s) => (
                          <span key={s} className="chip chip-match">{s}</span>
                      ))}
                      {analysis.result.matched.length === 0 && <span className="muted small">None</span>}
                    </div>
                  </div>
                  <div className="card">
                    <h3>Missing Skills ({analysis.result.missing.length})</h3>
                    <div className="chips">
                      {analysis.result.missing.map((s) => (
                          <span key={s} className="chip chip-miss">{s}</span>
                      ))}
                      {analysis.result.missing.length === 0 && <span className="muted small">None</span>}
                    </div>
                  </div>
                </div>

                <div className="card">
                  <h3>Extracted &amp; Normalized Skills ({analysis.result.skills.length})</h3>
                  <ul className="skill-list">
                    {analysis.result.skills.map((s, i) => (
                        <li key={`${s.name}-${i}`}>
                          <strong>{s.name}</strong>
                          <span className="muted"> — “{s.evidence}”</span>
                        </li>
                    ))}
                  </ul>
                </div>

                <div className="two-col">
                  <div className="card">
                    <h3>3 Strengths</h3>
                    {analysis.result.strengths.map((item, i) => (
                        <div className="insight" key={i}>
                          <strong>{item.point}</strong>
                          <p className="evidence">“{item.evidence}”</p>
                        </div>
                    ))}
                  </div>
                  <div className="card">
                    <h3>3 Risks / Gaps</h3>
                    {analysis.result.risks.map((item, i) => (
                        <div className="insight" key={i}>
                          <strong>{item.point}</strong>
                          <p className="evidence">“{item.evidence}”</p>
                        </div>
                    ))}
                  </div>
                </div>

                <div className="card">
                  <h3>5 Tailored Interview Questions</h3>
                  <ol className="questions">
                    {analysis.result.interviewQuestions.map((q, i) => (
                        <li key={i}>{q}</li>
                    ))}
                  </ol>
                </div>
              </section>
          )}
        </main>
      </div>
  );
}