package com.resumelens.analysis;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "analyses")
public class AnalysisEntity {

    @Id
    private UUID id;

    @Column(name = "input_hash", length = 64, nullable = false, unique = true)
    private String inputHash;

    @Column(name = "resume_text", columnDefinition = "text", nullable = false)
    private String resumeText;

    @Column(name = "job_description", columnDefinition = "text", nullable = false)
    private String jobDescription;

    @Column(name = "fit_score", nullable = false)
    private int fitScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "result_json", columnDefinition = "jsonb", nullable = false)
    private String resultJson;

    @Column(name = "model_name", length = 100, nullable = false)
    private String modelName;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected AnalysisEntity() {}

    public AnalysisEntity(UUID id, String inputHash, String resumeText, String jobDescription,
                          int fitScore, String resultJson, String modelName, OffsetDateTime createdAt) {
        this.id = id;
        this.inputHash = inputHash;
        this.resumeText = resumeText;
        this.jobDescription = jobDescription;
        this.fitScore = fitScore;
        this.resultJson = resultJson;
        this.modelName = modelName;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getInputHash() { return inputHash; }
    public String getResumeText() { return resumeText; }
    public String getJobDescription() { return jobDescription; }
    public int getFitScore() { return fitScore; }
    public String getResultJson() { return resultJson; }
    public String getModelName() { return modelName; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}