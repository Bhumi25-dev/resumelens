package com.resumelens.analysis.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import java.util.List;

public record AnalysisResult(
        @NotNull @Valid List<SkillItem> skills,
        @NotNull List<@NotBlank String> matched,
        @NotNull List<@NotBlank String> missing,
        @NotNull @Size(min = 3, max = 3) @Valid List<InsightItem> strengths,
        @NotNull @Size(min = 3, max = 3) @Valid List<InsightItem> risks,
        @NotNull @Size(min = 5, max = 5) List<@NotBlank String> interviewQuestions,
        @NotNull @Min(0) @Max(100) Integer fitScore,
        @NotBlank String rationale
) {
    public record SkillItem(
            @NotBlank String name,
            @NotBlank String evidence
    ) {}

    public record InsightItem(
            @NotBlank String point,
            @NotBlank String evidence
    ) {}
}