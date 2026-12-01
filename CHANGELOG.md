# Changelog

Todas as mudanças relevantes deste projeto ficam aqui.
O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e as mensagens de commit
seguem o [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/).

## [Não lançado]

Refatoração do núcleo de viagens e recomendação (projeto final de Clean Code). Detalhes e evidências em
[`docs/`](docs/README.md).

### Adicionado

- Ferramentas de qualidade: Checkstyle, PMD, Spotless (google-java-format AOSP) e JaCoCo, restritos ao
  escopo da refatoração ([PR #22](https://github.com/joaovfe/planit-api/pull/22)).
- CI no GitHub Actions (JDK 17) em todo `pull_request` e `push`, menos no branch `original`: lint, testes,
  cobertura, artefato do JaCoCo e commitlint.
- Hooks do Husky (`pre-commit` e `commit-msg`) e commitlint com Conventional Commits.
- Template de pull request com checklist de smell, técnica, teste, lint e cobertura.
- 96 testes com JUnit 5 e Mockito; cobertura de 99,4% de linhas no escopo.
- `AiClient` (interface) e `GeminiClient`, `GeminiResponseParser`, `TravelPromptFactory` ([R1 #23](https://github.com/joaovfe/planit-api/pull/23) e R2).
- Pacote `common` com `EntityLookup`, `ResourceNotFoundException` e `PageQuery`.
- README, CHANGELOG, `docs/` com a análise da refatoração, ADRs e licença MIT.

### Alterado

- `createTrip` passa a só orquestrar; a lógica foi para `resolveDestination` e `saveBaggageItems` (R3).
- "Não encontrado" responde **HTTP 404** em vez de 500, com as mesmas mensagens ([R4 #24](https://github.com/joaovfe/planit-api/pull/24)).
- Os contadores de visualização e favoritos passaram para `DestinationModel` (R5).
- O ranking escolhe a consulta por um mapa de tipo, e não mais por ternário (R6).
- A listagem de viagens recebe um `PageQuery`; os parâmetros HTTP são os mesmos (R7).
- `TripSuggestionDto` e `BaggageItemDto` estendem `AiTextResponse`; o JSON continua com `message` e `description` (R8).
- O escopo foi reformatado com google-java-format (AOSP); o workflow de publicação passou de JDK 11 para 17.
- `mvnw` agora é executável no Git.

### Removido

- `UpdateTripDto`, `DestinationRequestDto`, o `EntityManager` do `DestinationService` e os repositórios de clima
  e estação do `BaggageItemService` ([R8 #25](https://github.com/joaovfe/planit-api/pull/25)).
- Os campos `name`, `category`, `climatePreferenceId` e `seasonId` de `CreateBaggageItemDto`, que eram recebidos e ignorados.
- `GoogleAIService` (substituído por `AiClient` e `GeminiClient`).
- `target/classes/application.yaml` deixou de ser versionado.

### Corrigido

- O `ApiApplicationTests` estava no pacote errado (`com.planit.planit`) e quebrava; virou um teste de fumaça em `com.planit.api`.

### Segurança

- `GET /viagens` e demais respostas que serializam `Users` não devolvem mais o `passwordHash`
  (campo com `@JsonIgnore`). Antes, o hash da senha do dono da viagem e dos participantes saía no JSON
  ([fix #26](https://github.com/joaovfe/planit-api/pull/26)).

### Bugs conhecidos, não corrigidos nesta refatoração

Refatorar preserva comportamento. Estes seguem como estavam e estão descritos nos testes:
`createdAt` recebe `endDate` em `getTripById`; `total` da listagem é o tamanho da página; a exclusão de
destino responde "Viagem não encontrada".

## [v0-original] - 2025-06-27

Versão original, congelada no commit `7cc77f9` (branch `original` e tag `v0-original`).

[Não lançado]: https://github.com/joaovfe/planit-api/compare/v0-original...main
[v0-original]: https://github.com/joaovfe/planit-api/releases/tag/v0-original
