import type { AnalysisResponse, AnalysisSummary } from "./types";

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

async function parseError(res: Response): Promise<string> {
    try {
        const data = await res.json();
        if (data?.error) return String(data.error);
    } catch {
        // ignore non-JSON errors
    }
    return `Request failed (${res.status})`;
}

export async function createAnalysis(
    resumeText: string,
    jobDescription: string
): Promise<AnalysisResponse> {
    const res = await fetch(`${BASE_URL}/api/analyses`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ resumeText, jobDescription }),
    });
    if (!res.ok) throw new Error(await parseError(res));
    return res.json();
}

export async function listAnalyses(): Promise<AnalysisSummary[]> {
    const res = await fetch(`${BASE_URL}/api/analyses`);
    if (!res.ok) throw new Error(await parseError(res));
    return res.json();
}

export async function getAnalysis(id: string): Promise<AnalysisResponse> {
    const res = await fetch(`${BASE_URL}/api/analyses/${id}`);
    if (!res.ok) throw new Error(await parseError(res));
    return res.json();
}