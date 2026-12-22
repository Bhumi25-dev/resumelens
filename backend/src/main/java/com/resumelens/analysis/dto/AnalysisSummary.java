package com.resumelens.analysis.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AnalysisSummary(
        UUID id,
        int fitScore,
        String modelName,
        String resumePreview,
        String jdPreview,
        OffsetDateTime createdAt
) {}