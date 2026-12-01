# Dados para a apresentação

Todos os números abaixo foram medidos; a fonte de cada um está na coluna "Como foi medido". "Antes" é o commit
`7cc77f9` (tag `v0-original`); "depois" é o branch `fix/password-hash-leak` (R1 a R8 e o fix), e o CI do run
[46678759033](https://github.com/joaovfe/planit-api/actions/runs/46678759033). Escopo: os 22 arquivos de
[`escopo.txt`](../escopo.txt) mais o pacote novo `common`.

## 1. Tabela antes → depois

| Métrica | Antes | Depois | Como foi medido |
|---|---|---|---|
| Linhas de código no escopo (cloc) | 731 | **868** | `cloc --list-file` ([`scripts/scope-files.sh`](../../scripts/scope-files.sh)); 773 só com a formatação do PR-00 |
| Arquivos / classes no escopo | 22 | **29** | mesma lista |
| Avisos Checkstyle, `google_checks.xml` original (2 espaços) | 491 | **436** | `checkstyle:checkstyle` sobre os arquivos do escopo; 382 dos 436 são só indentação de 4 espaços contra 2 |
| Avisos Checkstyle, configuração do projeto (4 espaços) | 279 | **0** | mesma ferramenta com `config/checkstyle/checkstyle.xml`; 0 é exigido pelo CI |
| Avisos PMD (ruleset padrão) | 5 | **0** | `pmd:pmd` 3.26.0, filtrado pelo escopo |
| Testes | 1, com erro | **96, 0 falhas** | passo de testes do CI |
| Cobertura de linhas | 0% (0 de 261) | **99,4% (306 de 308)** | JaCoCo 0.8.12 no CI (artefato `jacoco-report`) |
| Cobertura de branches | 0% (0 de 28) | **96,7% (29 de 30)** | JaCoCo 0.8.12 no CI |
| Complexidade ciclomática média | 1,3 | **1,3** (1,33) | lizard 1.17.13 |
| Complexidade ciclomática máxima | 4 (`GoogleAIService.sendPrompt`) | **10** (`GeminiResponseParser.extractText`) | lizard |
| Maior método (NLOC) | 32 (`GoogleAIService.sendPrompt`) | **21** (`TripsService.generateSuggestion`) | lizard |
| Métodos no escopo | 52 | **73** | lizard |
| Smells eliminados / remanescentes | 0 / 14 | **13 / 1** (S13) | [`01-analise-de-smells.md`](../01-analise-de-smells.md) |

Leitura honesta dos números que não melhoraram:

- **LOC subiu (731 → 868).** O formatador AOSP quebra linhas longas (+42 só de formatação) e as refatorações criaram 7
  classes pequenas (interface, parser, fábrica, `common`). Menos código por método, mais arquivos.
- **Complexidade máxima subiu (4 → 10).** A checagem defensiva do formato do Gemini saiu do meio de um método de
  32 linhas e foi para `GeminiResponseParser.extractText`, que tem 13 linhas e 6 testes. A complexidade ficou
  concentrada num lugar pequeno e coberto, em vez de espalhada.
- **Avisos do Checkstyle com a configuração original só caíram de 491 para 436**, porque o formato AOSP usa 4 espaços
  e a configuração do Google usa 2. Com a configuração do projeto (4 espaços) o número vai de 279 a 0.

## 2. Os 5 principais smells (antes → depois)

### S07 Shotgun Surgery, técnica Extract Method + Replace Exception ([R4 #24](https://github.com/joaovfe/planit-api/pull/24))

```java
// antes (12 vezes, em 3 serviços)
DestinationModel trip = destinationRepository.findById(id)
    .orElseThrow(() -> new IllegalArgumentException("Viagem não encontrada"));

// depois
DestinationModel trip = findOrThrow(destinationRepository, id, "Viagem não encontrada");
// EntityLookup: repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(message));
```

### S02 + S12 + S14 Long Method, Message Chains e classe concreta, técnica Extract Interface + Extract Class ([R1 #23](https://github.com/joaovfe/planit-api/pull/23))

```java
// antes: GoogleAIService.sendPrompt (32 linhas)
private final RestTemplate restTemplate = new RestTemplate();
Map candidate = ((java.util.List<Map>) responseBody.get("candidates")).get(0);
Map content = (Map) candidate.get("content");
Map part = ((java.util.List<Map>) content.get("parts")).get(0);
return part.get("text").toString();

// depois: GeminiClient implements AiClient + GeminiResponseParser
Map<?, ?> candidate = asMap(firstOf(body.get("candidates")));
Map<?, ?> content = asMap(candidate.get("content"));
Map<?, ?> part = asMap(firstOf(content.get("parts")));
```

### S06 Divergent Change, técnica Extract Class ([R2](https://github.com/joaovfe/planit-api/tree/refactor/r2-prompt-factory))

```java
// antes (dentro de TripsService)
String prompt = String.format("Você é um assistente especializado em viagens. ...",
    country.getName(), climate.getName(), season.getName(), destinationsText.toString());

// depois
String prompt = promptFactory.destinationSuggestion(
    country.getName(), climate.getName(), season.getName(), matchingDestinations);
```

### S04 Switch Statements, técnica Replace Conditional with Polymorphism ([R6](https://github.com/joaovfe/planit-api/tree/refactor/r6-ranking))

```java
// antes
(visualizationType == EVisualizationType.FAVORITE)
    ? destinationRepository.findAllWithFavoriteCountRanking()
    : destinationRepository.findAllWithViewCountRanking();

// depois
rankingQueries.put(FAVORITE, destinationRepository::findAllWithFavoriteCountRanking);
rankingQueries.getOrDefault(visualizationType, rankingQueries.get(VIEW)).get();
```

### S10 + S11 Duplicate Code e Feature Envy, técnica Move Method ([R5](https://github.com/joaovfe/planit-api/tree/refactor/r5-counters))

```java
// antes (3 cópias em DestinationService)
destination.setFavoriteCount(
    destination.getFavoriteCount() != null ? destination.getFavoriteCount() + 1 : 1);

// depois (DestinationModel)
destination.incrementFavoriteCount();
```

## 3. Diagramas antes e depois

Antes:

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

Depois:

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

Fan-in, fan-out e instabilidade por pacote estão em [`04-arquitetura-e-dependencias.md`](../04-arquitetura-e-dependencias.md#métricas-de-acoplamento-por-pacote).

## 4. PRs

| PR | Branch | Smell | Técnica | Autor → revisor | Link | CI do branch |
|---|---|---|---|---|---|---|
| PR-00 | `chore/tooling` | — | ferramentas, CI, hooks, template | João → Gabriel | [#22](https://github.com/joaovfe/planit-api/pull/22) | verde |
| PR-01 | `test/characterization` | — | testes de caracterização | Thiago → João | a abrir pelo Thiago | verde |
| R1 | `refactor/r1-ai-client` | S02, S12, S14 | Extract Interface, Extract Class, Replace Error Code with Exception | João → Thiago | [#23](https://github.com/joaovfe/planit-api/pull/23) | verde |
| R2 | `refactor/r2-prompt-factory` | S06 | Extract Class | Gabriel → João | a abrir pelo Gabriel | verde |
| R3 | `refactor/r3-create-trip` | S01 | Extract Method | Thiago → Gabriel | a abrir pelo Thiago | verde |
| R4 | `refactor/r4-not-found` | S07 | Extract Method, Replace Exception | João → Gabriel | [#24](https://github.com/joaovfe/planit-api/pull/24) | verde |
| R5 | `refactor/r5-counters` | S10, S11 | Move Method, Consolidate Duplicate Conditional Fragments | Gabriel → Thiago | a abrir pelo Gabriel | verde |
| R6 | `refactor/r6-ranking` | S04 | Replace Conditional with Polymorphism | Thiago → João | a abrir pelo Thiago | verde |
| R7 | `refactor/r7-page-query` | S03 | Introduce Parameter Object | Gabriel → Thiago | a abrir pelo Gabriel | verde |
| R8 | `refactor/r8-dead-code` | S05, S08, S09 | Remove Dead Code, Remove Parameter, Extract Superclass | João → Gabriel | [#25](https://github.com/joaovfe/planit-api/pull/25) | verde |
| fix | `fix/password-hash-leak` | bug 7.1 | `@JsonIgnore` em `passwordHash` | João → Gabriel | [#26](https://github.com/joaovfe/planit-api/pull/26) | verde |
| docs | `docs/final` | — | README, CHANGELOG, `docs/` | João → Thiago | [#27](https://github.com/joaovfe/planit-api/pull/27) | verde |

Grupos do catálogo cobertos: composição de métodos (R3, R4), movimentação de recursos (R1, R2, R5), simplificação de
condicionais (R5, R6), simplificação de chamadas (R1, R4, R7, R8), organização de dados (R7) e generalização (R1, R8): 6 de 6.

## 5. Pipeline de ferramentas, do hook ao CI

1. **`git commit`:** o Husky roda o `pre-commit` (Spotless confere o formato e Checkstyle confere o estilo no escopo).
2. **`commit-msg`:** o commitlint recusa mensagens fora do Conventional Commits.
3. **`git push`:** o CI dispara no push de qualquer branch (menos `original`) e em todo pull request, em JDK 17.
4. **Lint no CI:** Spotless, Checkstyle e PMD repetem as verificações do hook e falham o job se houver violação.
5. **Testes e cobertura no CI:** `./mvnw verify` roda 96 testes e o JaCoCo exige 50% de linhas no escopo.
6. **Relatórios:** a cobertura vai para o resumo do job, o JaCoCo sobe como artefato, cloc e lizard medem o escopo.
7. **commitlint no CI:** o job `commitlint` valida todas as mensagens do branch contra o `main`.
8. **Revisão:** o template de PR cobra smell, técnica, teste, lint e cobertura, e o `main` exige 1 aprovação.

## 6. Roteiro de demonstração: os mesmos endpoints no `original` e no `main`

Preparar: PostgreSQL com o schema `planit`, `.env` com as variáveis do [`README.md`](../../README.md#instalação),
um usuário cadastrado. Rodar o `original` na porta 8000 e o `main` na 8001 (`SERVER_PORT=8001`).

| # | Chamada | `original` | `main` | O que dizer |
|---|---|---|---|---|
| 1 | `POST /auth/login` e depois `GET /viagens?search=&take=5&skip=0` | cada usuário da viagem vem com `passwordHash` | sem `passwordHash` | o `fix` do PR #26 |
| 2 | `GET /destino/999999` | HTTP 500 | HTTP 404, mesma mensagem | R4: "não encontrado" centralizado em `findOrThrow` |
| 3 | `GET /destino/ranking?visualizationType=FAVORITE` | ranking por favoritos | igual | R6 mudou o código por dentro, a resposta é a mesma |
| 4 | `GET /viagens/baggage-items/{id}` | `{"description": "..."}` | igual | R1, R2 e R8 mexeram na IA e o JSON não mudou |

O item 2 vem do comportamento padrão do Spring para exceção não tratada (500) e do `ResponseStatusException` (404); não foi
exercitado contra um banco real neste ambiente, e deve ser conferido antes da aula.
