package se.lexicon.resumeevaluator.controller;

import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import se.lexicon.resumeevaluator.dto.EvaluationRequest;
import se.lexicon.resumeevaluator.dto.EvaluationResponse;
import se.lexicon.resumeevaluator.exception.InvalidDocumentException;
import se.lexicon.resumeevaluator.service.PdfExtractionService;
import se.lexicon.resumeevaluator.service.ResumeEvaluationService;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeEvaluationService evaluationService;
    private final PdfExtractionService pdfExtractionService;
    private final Validator validator;

    public ResumeController(
            ResumeEvaluationService evaluationService,
            PdfExtractionService pdfExtractionService,
            Validator validator) {

        this.evaluationService = evaluationService;
        this.pdfExtractionService = pdfExtractionService;
        this.validator = validator;
    }

    @PostMapping("/evaluate")
    public EvaluationResponse evaluate(
            @Valid @RequestBody EvaluationRequest request) {

        return evaluationService.evaluate(request);
    }

    @PostMapping(
            value = "/evaluate/pdf",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EvaluationResponse evaluatePdf(
            @RequestParam(required = false)
            MultipartFile resumeFile,

            @RequestParam(required = false)
            MultipartFile jobDescriptionFile,

            @RequestParam(required = false)
            String resumeText,

            @RequestParam(required = false)
            String jobDescriptionText) {

        String resume = resolveText(resumeFile, resumeText);

        String jobDescription = resolveText(
                jobDescriptionFile,
                jobDescriptionText);

        EvaluationRequest request = new EvaluationRequest(
                resume,
                jobDescription);

        var violations = validator.validate(request);

        if (!violations.isEmpty()) {
            throw new InvalidDocumentException(
                    violations.iterator().next().getMessage());
        }

        return evaluationService.evaluate(request);
    }

    private String resolveText(
            MultipartFile file,
            String text) {

        if (file != null && !file.isEmpty()) {
            return pdfExtractionService.extractText(file);
        }

        return text;
    }
}