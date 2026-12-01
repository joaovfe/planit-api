# 01-analise-de-smells.md

Bloco da apresentação: **Análise de smells**. Escopo: 22 arquivos do núcleo de viagens e recomendação ([`escopo.txt`](escopo.txt)), 731 linhas de código no commit original `7cc77f9` (tag `v0-original`). O catálogo completo, com arquivo e linha, está no [dossiê da Entrega 01](entrega-01-dossie.md#6-catálogo-inicial-de-smells).

## Resultado: 13 de 14 smells eliminados

| Situação | Quantidade | IDs |
|---|---|---|
| Eliminados | 13 | S01, S02, S03, S04, S05, S06, S07, S08, S09, S10, S11, S12, S14 |
| Remanescentes | 1 | S13 |

S13 (DTOs que carregam entidades JPA) ficou de fora de propósito: corrigir muda o contrato JSON da API, e o dossiê já o marcava como candidato extra. As 5 categorias do catálogo foram cobertas.

## Todos os smells

| ID | Smell | Categoria | Arquivo:linha (original) | Impacto | Técnica aplicada | PR | Situação |
|---|---|---|---|---|---|---|---|
| S01 | Long Method | Inchaços | `trips/TripsService.java:42-77` | `createTrip` fazia três tarefas | Extract Method | [R3](https://github.com/joaovfe/planit-api/tree/refactor/r3-create-trip) | eliminado |
| S02 | Long Method | Inchaços | `GoogleAI/GoogleAIService.java:22-61` | URL, corpo, HTTP e parse num método | Extract Class, Extract Interface | [R1 #23](https://github.com/joaovfe/planit-api/pull/23) | eliminado |
| S03 | Data Clumps | Inchaços | `trips/TripsController.java:46-49`, `TripsService.java:79` | `search`, `take`, `skip` sempre juntos | Introduce Parameter Object | [R7](https://github.com/joaovfe/planit-api/tree/refactor/r7-page-query) | eliminado |
| S04 | Switch Statements | Abusos de OO | `destination/DestinationService.java:145-147` | ranking escolhido por ternário | Replace Conditional with Polymorphism (mapa) | [R6](https://github.com/joaovfe/planit-api/tree/refactor/r6-ranking) | eliminado |
| S05 | Alternative Classes with Different Interfaces | Abusos de OO | `TripSuggestionDto.java:10`, `BaggageItemDto.java:10` | duas classes idênticas | Extract Superclass | [R8 #25](https://github.com/joaovfe/planit-api/pull/25) | eliminado |
| S06 | Divergent Change | Impedidores de mudança | `trips/TripsService.java:33-181` | CRUD e texto de prompt na mesma classe | Extract Class | [R2](https://github.com/joaovfe/planit-api/tree/refactor/r2-prompt-factory) | eliminado |
| S07 | Shotgun Surgery | Impedidores de mudança | 12 pontos em 3 serviços | "buscar ou lançar" repetido 12 vezes | Extract Method, Replace Exception | [R4 #24](https://github.com/joaovfe/planit-api/pull/24) | eliminado |
| S08 | Dead Code | Dispensáveis | `UpdateTripDto`, `DestinationRequestDto`, `EntityManager`, 2 repositórios | nunca usados | Remove Dead Code | [R8 #25](https://github.com/joaovfe/planit-api/pull/25) | eliminado |
| S09 | Speculative Generality | Dispensáveis | `CreateBaggageItemDto.java:4-7` | 4 campos recebidos e ignorados | Remove Parameter | [R8 #25](https://github.com/joaovfe/planit-api/pull/25) | eliminado |
| S10 | Duplicate Code | Dispensáveis | `DestinationService.java:86,110-112,136` | contador repetido 3 vezes | Consolidate Duplicate Conditional Fragments | [R5](https://github.com/joaovfe/planit-api/tree/refactor/r5-counters) | eliminado |
| S11 | Feature Envy | Acopladores | `DestinationService.java:85-87,110-112,136-137` | serviço mexia nos contadores da entidade | Move Method | [R5](https://github.com/joaovfe/planit-api/tree/refactor/r5-counters) | eliminado |
| S12 | Message Chains | Acopladores | `GoogleAIService.java:49-52` | `candidates[0].content.parts[0].text` com casts | Extract Class (`GeminiResponseParser`) | [R1 #23](https://github.com/joaovfe/planit-api/pull/23) | eliminado |
| S13 | Inappropriate Intimacy | Acopladores | `CreateTripDto.java:11-16`, `TripListDto.java:15-17` | DTOs carregam entidades JPA | — | — | **remanescente** |
| S14 | Dependência de implementação concreta | Acopladores | `TripsService.java:39`, `BaggageItemService.java:28`, `GoogleAIService.java:20` | `new RestTemplate()` e serviço concreto injetado | Extract Interface | [R1 #23](https://github.com/joaovfe/planit-api/pull/23) | eliminado |

## Os 5 principais smells

### 1. S07 Shotgun Surgery (Impedidores de mudança), técnica Extract Method + Replace Exception, PR [R4 #24](https://github.com/joaovfe/planit-api/pull/24)

Antes (repetido 12 vezes, aqui em `DestinationService`):

```java
DestinationModel trip = destinationRepository.findById(id)
    .orElseThrow(() -> new IllegalArgumentException("Viagem não encontrada"));
```

Depois (um lugar só, `common/EntityLookup.java`):

```java
DestinationModel trip = findOrThrow(destinationRepository, id, "Viagem não encontrada");

public static <T> T findOrThrow(CrudRepository<T, Long> repository, Long id, String message) {
    return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(message));
}
```

Teste que protege: `EntityLookupTest` e os testes de `TripsService`, `DestinationService` e `BaggageItemService` (esperam `ResourceNotFoundException` com as mesmas mensagens). Efeito observável de propósito: "não encontrado" passa de HTTP 500 para 404.

### 2. S02 + S12 + S14 Long Method, Message Chains e dependência concreta (Inchaços e Acopladores), técnica Extract Interface + Extract Class, PR [R1 #23](https://github.com/joaovfe/planit-api/pull/23)

Antes (`GoogleAIService.sendPrompt`, 32 linhas, o maior método do escopo):

```java
private final RestTemplate restTemplate = new RestTemplate();
// ...
Map candidate = ((java.util.List<Map>) responseBody.get("candidates")).get(0);
Map content = (Map) candidate.get("content");
Map part = ((java.util.List<Map>) content.get("parts")).get(0);
return part.get("text").toString();
// ...
return "Erro ao chamar a API do Google AI.";   // erro como texto
```

Depois (`GeminiResponseParser` + `GeminiClient implements AiClient`):

```java
Map<?, ?> candidate = asMap(firstOf(body.get("candidates")));
Map<?, ?> content = asMap(candidate.get("content"));
Map<?, ?> part = asMap(firstOf(content.get("parts")));
// falha com AiResponseException; GeminiClient é o único que converte em texto
```

Teste que protege: `GeminiClientTest` (HTTP simulado com `MockRestServiceServer`: sucesso, sem candidatos, erro 500, lista vazia) e `GeminiResponseParserTest`.

### 3. S06 Divergent Change (Impedidores de mudança), técnica Extract Class, PR [R2](https://github.com/joaovfe/planit-api/tree/refactor/r2-prompt-factory)

Antes (dentro de `TripsService.generateSuggestion`):

```java
String prompt = String.format(
    "Você é um assistente especializado em viagens. O usuário tem interesse em visitar %s, ...",
    country.getName(), climate.getName(), season.getName(), destinationsText.toString());
```

Depois:

```java
String prompt = promptFactory.destinationSuggestion(
    country.getName(), climate.getName(), season.getName(), matchingDestinations);
```

Teste que protege: `TripsServiceTest` e `BaggageItemServiceTest` comparam o prompt inteiro, caractere por caractere; `TravelPromptFactoryTest` fixa os mesmos textos.

### 4. S04 Switch Statements (Abusos de OO), técnica Replace Conditional with Polymorphism, PR [R6](https://github.com/joaovfe/planit-api/tree/refactor/r6-ranking)

Antes:

```java
(visualizationType == EVisualizationType.FAVORITE)
    ? destinationRepository.findAllWithFavoriteCountRanking()
    : destinationRepository.findAllWithViewCountRanking();
```

Depois:

```java
rankingQueries.put(VIEW, destinationRepository::findAllWithViewCountRanking);
rankingQueries.put(FAVORITE, destinationRepository::findAllWithFavoriteCountRanking);
// ...
rankingQueries.getOrDefault(visualizationType, rankingQueries.get(VIEW)).get();
```

Teste que protege: `DestinationServiceTest.rankingByFavorite…`, `rankingByView…` e `rankingWithoutTypeFallsBackToTheViewQuery`.

### 5. S10 + S11 Duplicate Code e Feature Envy (Dispensáveis e Acopladores), técnica Move Method, PR [R5](https://github.com/joaovfe/planit-api/tree/refactor/r5-counters)

Antes (3 cópias em `DestinationService`):

```java
destination.setFavoriteCount(
    destination.getFavoriteCount() != null ? destination.getFavoriteCount() + 1 : 1);
```

Depois (na entidade `DestinationModel`):

```java
destination.incrementFavoriteCount();

public void decrementFavoriteCount() {
    int current = favoriteCount != null ? favoriteCount : 0;
    favoriteCount = Math.max(0, current - 1);
}
```

Teste que protege: `DestinationServiceTest` (contador nulo, com valor, nunca abaixo de zero) e `DestinationModelTest`.

## Evidências

| Afirmação | Evidência |
|---|---|
| Catálogo inicial dos 14 smells e medições do original | [`docs/entrega-01-dossie.md`](entrega-01-dossie.md), seções 3, 4 e 6 |
| 731 linhas no original, 22 arquivos | `cloc --list-file=docs/escopo.txt` no checkout da tag `v0-original` |
| PR de cada técnica | tabela acima; lista completa em [`05-repositorio.md`](05-repositorio.md) |
| Testes que protegem cada PR | [`02-cobertura-de-testes.md`](02-cobertura-de-testes.md), tabela "teste × refatoração" |
| Smell remanescente S13 | `CreateTripDto` e `TripListDto` ainda usam `Users` e `DestinationModel` |

## Roteiro de 1 minuto

1. Mostrar a tabela dos 14 smells e dizer: "13 eliminados, 1 deixado de propósito (S13, muda o contrato da API)".
2. Abrir o diff do R4: 12 `orElseThrow` viram uma chamada de `findOrThrow`.
3. Abrir o diff do R1: o método de 32 linhas com casts vira interface, cliente e parser.
4. Citar R2, R5 e R6 em uma frase cada e apontar o teste que travou o comportamento.
