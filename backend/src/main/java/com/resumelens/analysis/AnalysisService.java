package com.resumelens.analysis;

import com.resumelens.analysis.dto.*;
import com.resumelens.llm.LlmClient;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);
    private static final int MAX_VALIDATION_ATTEMPTS = 2;

    private final AnalysisRepository repository;
    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public AnalysisService(AnalysisRepository repository,
                           LlmClient llmClient,
                           ObjectMapper objectMapper,
                           Validator validator) {
        this.repository = repository;
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    public AnalysisResponse analyze(AnalysisRequest request) {
        String modelName = llmClient.modelName();
        String hash = HashUtil.sha256(request.resumeText(), request.jobDescription(), modelName);

        Optional<AnalysisEntity> cached = repository.findByInputHash(hash);
        if (cached.isPresent()) {
            return toResponse(cached.get(), true);
        }

        AnalysisResult result = callAndValidate(request.resumeText(), request.jobDescription());
        String canonicalJson = writeJson(result);

        AnalysisEntity entity = new AnalysisEntity(
                UUID.randomUUID(),
                hash,
                request.resumeText(),
                request.jobDescription(),
                result.fitScore(),
                canonicalJson,
                modelName,
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        try {
            AnalysisEntity saved = repository.save(entity);
            return new AnalysisResponse(saved.getId(), saved.getModelName(), false, saved.getCreatedAt(), result);
        } catch (DataIntegrityViolationException ex) {
            return repository.findByInputHash(hash)
                    .map(existing -> toResponse(existing, true))
                    .orElseThrow(() -> ex);
        }
    }

    public List<AnalysisSummary> listAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .map(e -> new AnalysisSummary(
                        e.getId(),
                        e.getFitScore(),
                        e.getModelName(),
                        preview(e.getResumeText()),
                        preview(e.getJobDescription()),
                        e.getCreatedAt()
                ))
                .toList();
    }

    public AnalysisResponse getById(UUID id) {
        AnalysisEntity entity = repository.findById(id)
                .orElseThrow(() -> new AnalysisNotFoundException(id));
        return toResponse(entity, false);
    }

    private AnalysisResult callAndValidate(String resumeText, String jobDescription) {
        String systemPrompt = PromptBuilder.systemPrompt();
        String baseUserPrompt = PromptBuilder.userPrompt(resumeText, jobDescription);
        String userPrompt = baseUserPrompt;
        String lastError = null;

        for (int attempt = 1; attempt <= MAX_VALIDATION_ATTEMPTS; attempt++) {
            String raw = llmClient.completeJson(systemPrompt, userPrompt);
            try {
                AnalysisResult parsed = objectMapper.readValue(raw, AnalysisResult.class);
                Set<ConstraintViolation<AnalysisResult>> violations = validator.validate(parsed);
                if (violations.isEmpty()) {
                    return parsed;
                }
                lastError = violations.stream()
                        .map(v -> v.getPropertyPath() + " " + v.getMessage())
                        .collect(Collectors.joining("; "));
            } catch (JacksonException e) {
                lastError = "Invalid JSON: " + e.getOriginalMessage();
            }

            log.warn("LLM output validation failed (attempt {}/{}): {}", attempt, MAX_VALIDATION_ATTEMPTS, lastError);
            userPrompt = PromptBuilder.repairPrompt(baseUserPrompt, lastError);
        }

        throw new InvalidLlmOutputException("LLM failed to return valid analysis JSON: " + lastError);
    }

    private AnalysisResponse toResponse(AnalysisEntity entity, boolean cached) {
        try {
            AnalysisResult result = objectMapper.readValue(entity.getResultJson(), AnalysisResult.class);
            return new AnalysisResponse(entity.getId(), entity.getModelName(), cached, entity.getCreatedAt(), result);
        } catch (JacksonException e) {
            throw new IllegalStateException("Corrupt stored analysis JSON for id " + entity.getId(), e);
        }
    }

    private String writeJson(AnalysisResult result) {
        try {
            return objectMapper.writeValueAsString(result);
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to serialize analysis result", e);
        }
    }

    private String preview(String text) {
        String flat = text.replaceAll("\\s+", " ").trim();
        return flat.length() <= 100 ? flat : flat.substring(0, 100) + "...";
    }
}