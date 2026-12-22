package com.resumelens.analysis.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AnalysisResponse(
        UUID id,
        String modelName,
        boolean cached,
        OffsetDateTime createdAt,
        AnalysisResult result
) {}