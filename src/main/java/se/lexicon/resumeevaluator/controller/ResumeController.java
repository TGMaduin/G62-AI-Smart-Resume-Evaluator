package se.lexicon.resumeevaluator.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.lexicon.resumeevaluator.dto.EvaluationRequest;
import se.lexicon.resumeevaluator.dto.EvaluationResponse;
import se.lexicon.resumeevaluator.service.ResumeEvaluationService;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeEvaluationService evaluationService;

    public ResumeController(ResumeEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/evaluate")
    public EvaluationResponse evaluate(
            @Valid @RequestBody EvaluationRequest request) {

        return evaluationService.evaluate(request);
    }
}