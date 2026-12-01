package com.planit.api.GoogleAI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

/**
 * Testes de caracterização do {@link GoogleAIService} com o Gemini simulado por
 * MockRestServiceServer.
 */
class GoogleAIServiceTest {

    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/"
                    + "gemini-2.0-flash:generateContent?key=chave-de-teste";

    private GoogleAIService service;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        service = new GoogleAIService();
        ReflectionTestUtils.setField(service, "googleApiKey", "chave-de-teste");
        RestTemplate restTemplate =
                (RestTemplate) ReflectionTestUtils.getField(service, "restTemplate");
        server = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void sendPromptPostsThePromptAndReturnsTheFirstCandidateText() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.contents[0].parts[0].text").value("Olá, Gemini"))
                .andRespond(
                        withSuccess(
                                "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Viaje!\"}]}}]}",
                                MediaType.APPLICATION_JSON));

        assertThat(service.sendPrompt("Olá, Gemini")).isEqualTo("Viaje!");
        server.verify();
    }

    @Test
    void sendPromptReturnsAFallbackWhenTheResponseHasNoCandidates() {
        server.expect(requestTo(URL))
                .andRespond(withSuccess("{\"other\":1}", MediaType.APPLICATION_JSON));

        assertThat(service.sendPrompt("x")).isEqualTo("Sem resposta útil da IA.");
    }

    @Test
    void sendPromptReturnsAnErrorMessageWhenTheHttpCallFails() {
        server.expect(requestTo(URL)).andRespond(withServerError());

        assertThat(service.sendPrompt("x")).isEqualTo("Erro ao chamar a API do Google AI.");
    }

    @Test
    void sendPromptReturnsAnErrorMessageWhenTheCandidateListIsEmpty() {
        server.expect(requestTo(URL))
                .andRespond(withSuccess("{\"candidates\":[]}", MediaType.APPLICATION_JSON));

        assertThat(service.sendPrompt("x")).isEqualTo("Erro ao chamar a API do Google AI.");
    }
}
