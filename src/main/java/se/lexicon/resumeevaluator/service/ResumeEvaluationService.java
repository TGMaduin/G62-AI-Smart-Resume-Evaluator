package se.lexicon.resumeevaluator.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import se.lexicon.resumeevaluator.dto.EvaluationRequest;
import se.lexicon.resumeevaluator.dto.EvaluationResponse;

@Service
public class ResumeEvaluationService {

    private final ChatClient chatClient;
    private final Resource evaluationTemplate;

    public ResumeEvaluationService(
            ChatClient.Builder builder,
            @Value("classpath:prompts/recruiter-system.st")
            Resource systemPrompt,
            @Value("classpath:prompts/resume-evaluation.st")
            Resource evaluationTemplate) {

        this.chatClient = builder
                .defaultSystem(systemPrompt)
                .build();

        this.evaluationTemplate = evaluationTemplate;
    }

    public EvaluationResponse evaluate(EvaluationRequest request) {

        return chatClient.prompt()
                .user(prompt -> prompt
                        .text(evaluationTemplate)
                        .param("resumeText", request.resumeText())
                        .param("jobDescriptionText", request.jobDescriptionText()))
                .call()
                .entity(EvaluationResponse.class);
    }
}