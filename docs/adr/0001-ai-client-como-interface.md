# ADR 0001: serviços dependem de `AiClient`, não do cliente do Gemini

- **Status:** aceito (PR [R1 #23](https://github.com/joaovfe/planit-api/pull/23))
- **Smells:** S02, S12, S14

## Contexto

`TripsService` e `BaggageItemService` injetavam `GoogleAIService`, uma classe concreta que criava o próprio
`RestTemplate`, montava a chamada, navegava o JSON com casts e devolvia textos de erro. Não dava para testar
um serviço sem chamar o Gemini de verdade.

## Decisão

Criar a interface `AiClient` (`String sendPrompt(String prompt)`), implementada por `GeminiClient`.
O parse da resposta vai para `GeminiResponseParser`, que lança `AiResponseException`. O `GeminiClient` é o
único ponto que converte exceção em texto, para a API devolver as mesmas mensagens de antes.

## Consequências

- Os serviços são testados com um dublê de `AiClient`; o `GeminiClient` é testado com `MockRestServiceServer`.
- Trocar o Gemini por outro provedor é criar uma nova implementação, sem mexer nos serviços.
- Os textos de erro continuam sendo devolvidos como resposta 200. Trocar isso por um status HTTP de erro é uma
  mudança de contrato e ficou fora da refatoração.
