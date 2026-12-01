package com.planit.api.GoogleAI;

import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/** {@link AiClient} que conversa com o Google Gemini ({@code gemini-2.0-flash}). */
@Service
@Slf4j
public class GeminiClient implements AiClient {

    static final String NO_USEFUL_ANSWER = "Sem resposta útil da IA.";
    static final String CALL_FAILED = "Erro ao chamar a API do Google AI.";

    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/"
                    + "gemini-2.0-flash:generateContent";

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final GeminiResponseParser parser;

    @Autowired
    public GeminiClient(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${google.api.key}") String apiKey,
            GeminiResponseParser parser) {
        this(restTemplateBuilder.build(), apiKey, parser);
    }

    GeminiClient(RestTemplate restTemplate, String apiKey, GeminiResponseParser parser) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.parser = parser;
    }

    @Override
    public String sendPrompt(String prompt) {
        try {
            return parser.extractText(post(prompt));
        } catch (EmptyAiResponseException e) {
            return NO_USEFUL_ANSWER;
        } catch (RuntimeException e) {
            log.error("Falha ao chamar a API do Google AI", e);
            return CALL_FAILED;
        }
    }

    private Map<String, Object> post(String prompt) {
        Map<String, Object> requestBody =
                Map.of(
                        "contents",
                        new Object[] {Map.of("parts", new Object[] {Map.of("text", prompt)})});
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        return restTemplate
                .exchange(
                        ENDPOINT + "?key=" + apiKey,
                        HttpMethod.POST,
                        new HttpEntity<>(requestBody, headers),
                        new ParameterizedTypeReference<Map<String, Object>>() {})
                .getBody();
    }
}
