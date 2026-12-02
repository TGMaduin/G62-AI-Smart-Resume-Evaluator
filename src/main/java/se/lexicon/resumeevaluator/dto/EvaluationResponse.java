package se.lexicon.resumeevaluator.dto;

import java.util.List;

public record EvaluationResponse(
        int matchScore,
        String summary,
        List<String> strengths,
        List<String> missingSkills,
        List<String> recommendations
) {}