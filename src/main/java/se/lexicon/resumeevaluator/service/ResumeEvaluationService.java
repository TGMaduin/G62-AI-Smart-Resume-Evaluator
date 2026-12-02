package se.lexicon.resumeevaluator.service;

import jakarta.validation.Validator;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import se.lexicon.resumeevaluator.dto.EvaluationRequest;
import se.lexicon.resumeevaluator.dto.EvaluationResponse;
import se.lexicon.resumeevaluator.exception.EvaluationException;

@Service
public class ResumeEvaluationService {

    private final ChatClient chatClient;
    private final Resource evaluationTemplate;
    private final Validator validator;

    public ResumeEvaluationService(
            ChatClient.Builder builder,
            @Value("classpath:prompts/recruiter-system.st")
            Resource systemPrompt,
            @Value("classpath:prompts/resume-evaluation.st")
            Resource evaluationTemplate,
            Validator validator) {

        this.chatClient = builder
                .defaultSystem(systemPrompt)
                .build();

        this.evaluationTemplate = evaluationTemplate;
        this.validator = validator;
    }

    public EvaluationResponse evaluate(EvaluationRequest request) {

        EvaluationResponse response;

        try {
            response = chatClient.prompt()
                    .user(prompt -> prompt
                            .text(evaluationTemplate)
                            .param("resumeText", request.resumeText())
                            .param("jobDescriptionText",
                                    request.jobDescriptionText()))
                    .call()
                    .entity(EvaluationResponse.class);

        } catch (RuntimeException exception) {
            throw new EvaluationException(
                    "Failed to evaluate resume using AI",
                    exception);
        }

        if (response == null ||
                !validator.validate(response).isEmpty()) {

            throw new EvaluationException(
                    "AI returned an invalid evaluation");
        }

        return response;
    }
}