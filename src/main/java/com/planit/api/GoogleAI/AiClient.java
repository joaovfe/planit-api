package com.planit.api.GoogleAI;

/** Contrato de um cliente de IA generativa: recebe um prompt e devolve o texto da resposta. */
public interface AiClient {

    String sendPrompt(String prompt);
}
