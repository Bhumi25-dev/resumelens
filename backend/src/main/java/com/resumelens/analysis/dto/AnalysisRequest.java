package com.resumelens.analysis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalysisRequest(
        @NotBlank(message = "resumeText is required")
        @Size(max = 30000, message = "resumeText exceeds 30000 characters")
        String resumeText,

        @NotBlank(message = "jobDescription is required")
        @Size(max = 20000, message = "jobDescription exceeds 20000 characters")
        String jobDescription
) {}