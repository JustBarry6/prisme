package com.prisme.assistant.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.prisme.assistant.application.AssistantProperties;
import com.prisme.assistant.application.ClaimAnalyzer.AnalysisInput;
import com.prisme.assistant.application.ClaimAnalyzer.AnalysisOutcome;
import com.prisme.claims.ClaimLookup.ClaimDetails;
import com.prisme.claims.ClaimType;
import com.prisme.documents.DocumentTextProvider.DocumentText;
import com.prisme.shared.domain.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class SpringAiClaimAnalyzerTest {

    private static final String ANSWER = """
            {"summary": "Fuite d’eau.", "incidentDate": "2026-12-23", "amount": 1820.00,
             "damageType": "joint de douche", "suggestedCategory": "WATER_DAMAGE"}""";

    private final RecordingChatModel model = new RecordingChatModel();
    private final SpringAiClaimAnalyzer analyzer = new SpringAiClaimAnalyzer(
            ChatClient.builder(model),
            new AssistantProperties(new ClassPathResource("prompts/claim-analysis-system.st")));

    @Test
    void theProviderEnforcesTheCompleteAnswerFormat() {
        AnalysisOutcome outcome = analyzer.analyze(new AnalysisInput(claim(), List.of()));

        assertThat(outcome.result().suggestedCategory()).isEqualTo(ClaimType.WATER_DAMAGE);
        JsonNode schema =
                JsonMapper.shared().readTree(((OllamaChatOptions) model.lastPrompt.getOptions()).getOutputSchema());
        assertThat(schema.at("/required")).hasSize(5);
        assertThat(schema.at("/properties/suggestedCategory/enum")).hasSize(ClaimType.values().length);
    }

    @Test
    void keepsTheAmountOnlyWhenADocumentCanContainIt() {
        AnalysisOutcome withoutDocument = analyzer.analyze(new AnalysisInput(claim(), List.of()));
        AnalysisOutcome withDocument =
                analyzer.analyze(new AnalysisInput(claim(), List.of(new DocumentText("devis.pdf", "Total : 1 820 €"))));

        assertThat(withoutDocument.result().amount()).isNull();
        assertThat(withDocument.result().amount()).isEqualByComparingTo("1820");
    }

    @Test
    void tellsTheModelWhenNoDocumentIsAttached() {
        analyzer.analyze(new AnalysisInput(claim(), List.of()));

        assertThat(model.lastPrompt.getUserMessage().getText()).contains("No document is attached to this claim.");
    }

    private static ClaimDetails claim() {
        return new ClaimDetails(
                UUID.randomUUID(),
                "CLM-2026-000001",
                UUID.randomUUID(),
                ClaimType.WATER_DAMAGE,
                LocalDate.of(2026, 12, 23),
                "Le joint de la douche a lâché.",
                new Money(BigDecimal.TEN, Currency.getInstance("EUR")));
    }

    private static final class RecordingChatModel implements ChatModel {

        private Prompt lastPrompt;

        @Override
        public ChatResponse call(Prompt prompt) {
            lastPrompt = prompt;
            return new ChatResponse(List.of(new Generation(new AssistantMessage(ANSWER))));
        }

        @Override
        public ChatOptions getOptions() {
            return OllamaChatOptions.builder().model("test-model").build();
        }
    }
}
