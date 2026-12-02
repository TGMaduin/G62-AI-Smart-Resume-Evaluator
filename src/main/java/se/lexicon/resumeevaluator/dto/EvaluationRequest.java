package se.lexicon.resumeevaluator.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EvaluationRequest(

        @NotBlank(message = "Resume text is required")
        @Size(max = 20000, message = "Resume text is too long")
        String resumeText,

        @NotBlank(message = "Job description is required")
        @Size(max = 20000, message = "Job description is too long")
        String jobDescriptionText

) {}