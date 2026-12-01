# 04-arquitetura-e-dependencias.md

Bloco da apresentação: **Arquitetura e dependências**. O projeto é uma API Spring Boot em camadas simples: `Controller → Service → Repository → Model`. A refatoração não troca de arquitetura; ela corrige onde a camada de serviço dependia de classe concreta, misturava responsabilidades ou repetia regra.

## Diagrama antes (commit original `7cc77f9`)

```mermaid
flowchart LR
  subgraph trips
    TC[TripsController] --> TS[TripsService]
  end
  subgraph baggage
    BS[BaggageItemService]
  end
  subgraph GoogleAI
    GS["GoogleAIService<br/>(classe concreta, new RestTemplate, parse com casts)"]
  end
  subgraph destination
    DS["DestinationService<br/>(EntityManager sem uso, ternário do ranking,<br/>contadores da entidade)"]
  end
  TC --> BS
  TS -->|"monta o prompt e<br/>chama a classe concreta"| GS
  BS -->|"monta o prompt e<br/>chama a classe concreta"| GS
  TS -->|"12x orElseThrow<br/>IllegalArgumentException"| Repos[(Repositories)]
  BS --> Repos
  DS --> Repos
  GS -->|HTTP| Gemini[(API Gemini)]
```

## Diagrama depois (`fix/password-hash-leak`, com R1 a R8)

```mermaid
flowchart LR
  subgraph trips
    TC[TripsController] --> TS[TripsService]
  end
  subgraph baggage
    BS[BaggageItemService]
  end
  subgraph GoogleAI
    AI{{"AiClient (interface)"}}
    GC[GeminiClient] -.implementa.-> AI
    GC --> GP[GeminiResponseParser]
    PF[TravelPromptFactory]
  end
  subgraph common
    EL["EntityLookup.findOrThrow"]
    NF[ResourceNotFoundException]
    PQ["PageQuery(search, take, skip)"]
    EL --> NF
  end
  subgraph destination
    DS["DestinationService<br/>(mapa tipo → consulta)"]
  end
  TC --> BS
  TS --> AI
  BS --> AI
  TS --> PF
  BS --> PF
  TS --> EL
  BS --> EL
  DS --> EL
  TC --> PQ
  TS --> PQ
  TS --> Repos[(Repositories)]
  BS --> Repos
  DS --> Repos
  DM["DestinationModel<br/>(contadores)"]
  DS --> DM
  GC -->|HTTP| Gemini[(API Gemini)]
```

## O que mudou na estrutura

| Mudança | Antes | Depois | PR |
|---|---|---|---|
| Direção da dependência da IA | os serviços dependiam de `GoogleAIService`, classe concreta | os serviços dependem de `AiClient` (interface); `GeminiClient` é um detalhe | [R1 #23](https://github.com/joaovfe/planit-api/pull/23) |
| Injeção de dependências | `new RestTemplate()` dentro do serviço | `RestTemplateBuilder` e chave injetados pelo construtor; construtor de teste recebe o `RestTemplate` | [R1 #23](https://github.com/joaovfe/planit-api/pull/23) |
| Responsabilidades dos serviços | `TripsService` e `BaggageItemService` montavam prompts | `TravelPromptFactory` concentra o texto dos prompts | [R2](https://github.com/joaovfe/planit-api/tree/refactor/r2-prompt-factory) |
| Tratamento de "não encontrado" | `IllegalArgumentException` e `RuntimeException` em 12 pontos | `ResourceNotFoundException` (404) via `EntityLookup.findOrThrow` no novo pacote `common` | [R4 #24](https://github.com/joaovfe/planit-api/pull/24) |
| Regra dos contadores | no serviço | na entidade `DestinationModel` | [R5](https://github.com/joaovfe/planit-api/tree/refactor/r5-counters) |
| Parâmetros de listagem | três parâmetros soltos | `PageQuery` em `common` | [R7](https://github.com/joaovfe/planit-api/tree/refactor/r7-page-query) |

## Direção das dependências, ciclos e camadas

| Verificação | Resultado | Como foi medido |
|---|---|---|
| Dependências entre pacotes do escopo | sempre de cima para baixo: `trips → baggage → GoogleAI`, e todos para `common`, `models`, `repositories` | imports de `src/main/java`, script [`package-metrics.py`](../scripts/package-metrics.py) |
| Dependências circulares no escopo | **nenhuma** | busca de ciclos no grafo de imports |
| Dependências circulares fora do escopo | 1, já existente: `configuration ↔ security` | mesma busca; fora do escopo, não foi tocada |
| Separação de camadas | controllers só chamam serviços; serviços só chamam repositórios, `AiClient`, fábrica e `common` | leitura dos imports |
| Camada de domínio | `common` não depende de nenhum pacote do projeto (fan-out 0) | tabela abaixo |

## Métricas de acoplamento por pacote

Fan-in (Ca): quantos pacotes do projeto dependem do pacote. Fan-out (Ce): de quantos o pacote depende. Instabilidade I = Ce / (Ca + Ce); perto de 0 é estável, perto de 1 é instável.

### Antes (original)

| Pacote | Fan-in | Fan-out | I |
|---|---|---|---|
| `GoogleAI` | 2 | 0 | 0,00 |
| `GoogleAI.dtos` | 1 | 0 | 0,00 |
| `baggage` | 1 | 5 | 0,83 |
| `baggage.dtos` | 2 | 0 | 0,00 |
| `destination` | 0 | 5 | 1,00 |
| `destination.dtos` | 3 | 1 | 0,25 |
| `trips` | 0 | 7 | 1,00 |
| `trips.dtos` | 2 | 1 | 0,33 |
| `common` | não existia | | |
| `repositories` | 13 | 2 | 0,13 |

### Depois (R1 a R8)

| Pacote | Fan-in | Fan-out | I |
|---|---|---|---|
| `GoogleAI` | 2 | 1 | 0,33 |
| `GoogleAI.dtos` | 2 | 0 | 0,00 |
| `baggage` | 1 | 5 | 0,83 |
| `baggage.dtos` | 2 | 1 | 0,33 |
| `destination` | 0 | 6 | 1,00 |
| `destination.dtos` | 1 | 1 | 0,50 |
| `trips` | 0 | 8 | 1,00 |
| `trips.dtos` | 2 | 1 | 0,33 |
| `common` | 3 | 0 | 0,00 |
| `repositories` | 13 | 1 | 0,07 |

Leitura honesta: o fan-out de `trips` (7 → 8) e `destination` (5 → 6) **subiu em 1**, porque agora usam `common`. O ganho não está no número de pacotes, e sim no alvo da dependência: `common` é estável (I = 0, não depende de nada) e `GoogleAI` deixou de ser consumido como classe concreta, passando a ser consumido pela interface `AiClient`. `repositories` ficou mais estável (I 0,13 → 0,07). `trips` e `destination` continuam instáveis (I = 1), o que é esperado: ninguém depende deles além do framework.

## Impacto na testabilidade

| Antes | Depois |
|---|---|
| Para testar `generateSuggestion` era preciso chamar o Gemini de verdade | os serviços recebem um dublê de `AiClient` e o `GeminiClient` é testado com `MockRestServiceServer` |
| O prompt só podia ser verificado pela resposta da IA | `TravelPromptFactory` é testada sozinha, e os serviços comparam o prompt inteiro |
| Cada "não encontrado" era um ramo próprio | um ramo só em `EntityLookup`, testado uma vez |

## Evidências

| Afirmação | Evidência |
|---|---|
| Tabela de fan-in, fan-out e I | `python3 scripts/package-metrics.py` na árvore da tag `v0-original` e na do branch `fix/password-hash-leak` |
| Serviços dependem de `AiClient` | [`TripsService`](../src/main/java/com/planit/api/trips/TripsService.java) e [`BaggageItemService`](../src/main/java/com/planit/api/baggage/BaggageItemService.java) |
| Ciclo `configuration ↔ security` pré-existente | imports de [`SecurityConfiguration`](../src/main/java/com/planit/api/configuration/SecurityConfiguration.java) e do filtro em `security/` |
| PRs das mudanças | [R1 #23](https://github.com/joaovfe/planit-api/pull/23), [R4 #24](https://github.com/joaovfe/planit-api/pull/24), [R8 #25](https://github.com/joaovfe/planit-api/pull/25); R2, R5, R7 na [tabela de PRs](05-repositorio.md) |

## Roteiro de 1 minuto

1. Mostrar os dois diagramas lado a lado: "antes, o serviço conhecia o cliente concreto do Gemini; depois, conhece só a interface".
2. Mostrar a tabela de fan-in/fan-out e dizer que o fan-out de dois pacotes subiu em 1 por causa de `common`, que é estável (I = 0).
3. Fechar com a testabilidade: o Gemini agora é simulado nos testes.
