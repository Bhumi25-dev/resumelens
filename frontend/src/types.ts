export interface SkillItem {
    name: string;
    evidence: string;
}

export interface InsightItem {
    point: string;
    evidence: string;
}

export interface AnalysisResult {
    skills: SkillItem[];
    matched: string[];
    missing: string[];
    strengths: InsightItem[];
    risks: InsightItem[];
    interviewQuestions: string[];
    fitScore: number;
    rationale: string;
}

export interface AnalysisResponse {
    id: string;
    modelName: string;
    cached: boolean;
    createdAt: string;
    result: AnalysisResult;
}

export interface AnalysisSummary {
    id: string;
    fitScore: number;
    modelName: string;
    resumePreview: string;
    jdPreview: string;
    createdAt: string;
}