package com.resumelens.analysis;

import com.resumelens.analysis.dto.AnalysisRequest;
import com.resumelens.analysis.dto.AnalysisResponse;
import com.resumelens.analysis.dto.AnalysisSummary;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/analyses")
@CrossOrigin(origins = "http://localhost:5173")
public class AnalysisController {

    private final AnalysisService service;

    public AnalysisController(AnalysisService service) {
        this.service = service;
    }

    @PostMapping
    public AnalysisResponse create(@Valid @RequestBody AnalysisRequest request) {
        return service.analyze(request);
    }

    @GetMapping
    public List<AnalysisSummary> list() {
        return service.listAll();
    }

    @GetMapping("/{id}")
    public AnalysisResponse getById(@PathVariable UUID id) {
        return service.getById(id);
    }
}