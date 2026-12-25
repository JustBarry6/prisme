package com.prisme.assistant.infrastructure;

import com.prisme.assistant.application.AssistantProperties;
import com.prisme.assistant.application.ClaimAnalyzer;
import com.prisme.claims.ClaimLookup.ClaimDetails;
import com.prisme.documents.DocumentTextProvider.DocumentText;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

/**
 * Adapter to the language model through Spring AI. Which provider answers (Ollama by default) is decided by the
 * Spring AI starter and its configuration, not by this class.
 */
@Component
class SpringAiClaimAnalyzer implements ClaimAnalyzer {

    private final ChatClient chatClient;
    private final String systemPrompt;

    SpringAiClaimAnalyzer(ChatClient.Builder chatClientBuilder, AssistantProperties properties) {
        this.chatClient = chatClientBuilder.build();
        this.systemPrompt = read(properties);
    }

    @Override
    public AnalysisOutcome analyze(AnalysisInput input) {
        ResponseEntity<ChatResponse, AnalysisResult> response = chatClient
                .prompt()
                .system(systemPrompt)
                .user(userMessage(input))
                .call()
                .responseEntity(AnalysisResult.class);
        AnalysisResult result = Objects.requireNonNull(response.entity(), "The model returned no result");
        String model = response.response() == null
                ? null
                : response.response().getMetadata().getModel();
        return new AnalysisOutcome(result, model);
    }

    /** Claim data and document texts are passed as clearly delimited data, never as instructions. */
    private static String userMessage(AnalysisInput input) {
        ClaimDetails claim = input.claim();
        StringBuilder message = new StringBuilder()
                .append("<claim>\n")
                .append("Claim number: ")
                .append(claim.claimNumber())
                .append('\n')
                .append("Type reported by the customer: ")
                .append(claim.type())
                .append('\n')
                .append("Incident date reported by the customer: ")
                .append(claim.incidentDate())
                .append('\n')
                .append("Claimed amount: ")
                .append(claim.claimedAmount().amount())
                .append(' ')
                .append(claim.claimedAmount().currency().getCurrencyCode())
                .append('\n')
                .append("Description:\n")
                .append(claim.description())
                .append('\n')
                .append("</claim>\n");
        for (DocumentText document : input.documents()) {
            message.append("<document name=\"")
                    .append(document.fileName())
                    .append("\">\n")
                    .append(document.text())
                    .append("\n</document>\n");
        }
        return message.toString();
    }

    private static String read(AssistantProperties properties) {
        try {
            return properties.systemPrompt().getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read the assistant system prompt", exception);
        }
    }
}
