package se.lexicon.resumeevaluator.dto;

import jakarta.validation.constraints.NotBlank;

public record EvaluationRequest(

        @NotBlank(message = "Resume text is required")
        String resumeText,

        @NotBlank(message = "Job description is required")
        String jobDescriptionText

) {}