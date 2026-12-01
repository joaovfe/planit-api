# 02-cobertura-de-testes.md

Bloco da apresentação: **Cobertura de testes**. Todos os números abaixo vêm do CI (GitHub Actions), do run de push do branch `fix/password-hash-leak`, que tem todas as refatorações: [run 46678759033](https://github.com/joaovfe/planit-api/actions/runs/46678759033). Os testes nunca rodam na máquina local; só push, PR e CI.

## Framework e comando

| Item | Valor |
|---|---|
| Framework | JUnit 5, Mockito (com `MockitoExtension`), AssertJ e `MockRestServiceServer` (via `spring-boot-starter-test`) |
| Cobertura | JaCoCo 0.8.12, restrita ao escopo (22 arquivos originais + pacote `common`) |
| Comando (no CI) | `./mvnw -B -ntp verify` |
| Barreira | `jacoco:check` exige 50% de linhas no escopo (`jacoco.line.minimum` no [`pom.xml`](../pom.xml)) |
| Relatório | artefato `jacoco-report` do run e tabela no resumo do job |

Os testes usam dublês para repositórios e para o `AiClient`, então rodam sem PostgreSQL e sem chamar o Gemini. O `ApiApplicationTests` não sobe o contexto do Spring pelo mesmo motivo.

## Número de testes e cobertura

| Métrica | Original | Refatorado (CI) |
|---|---|---|
| Testes | 1 (com erro) | **96, 0 falhas** |
| Linhas cobertas no escopo | 0 de 261 (0%) | **306 de 308 (99,4%)** |
| Branches cobertos no escopo | 0 de 28 (0%) | **29 de 30 (96,7%)** |
| Métodos cobertos | n/d | 84 de 85 (98,8%) |

Meta do projeto: cerca de 50%. O mínimo exigido pelo CI é 50% de linhas; o resultado ficou bem acima porque o escopo é pequeno e quase tudo é regra de serviço e DTO.

## Cobertura por pacote (linhas, branches)

| Pacote | Linhas | Branches |
|---|---|---|
| `GoogleAI` | 50 de 52 | 13 de 14 |
| `GoogleAI.dtos` | 7 de 7 | — |
| `baggage` | 34 de 34 | — |
| `baggage.dtos` | 4 de 4 | — |
| `common` | 6 de 6 | 4 de 4 |
| `destination` | 94 de 94 | 6 de 6 |
| `destination.dtos` | 3 de 3 | — |
| `trips` | 106 de 106 | 6 de 6 |
| `trips.dtos` | 2 de 2 | — |

## Testes por classe

| Classe de teste | Testes | Cobre |
|---|---|---|
| `trips/TripsServiceTest` | 15 | CRUD de viagem, listagem paginada, sugestão por IA |
| `trips/TripsControllerTest` | 7 | respostas HTTP de `/viagens` |
| `destination/DestinationServiceTest` | 22 | CRUD, contadores, favoritar e desfavoritar, ranking |
| `destination/DestinationControllerTest` | 8 | respostas HTTP de `/destino` |
| `baggage/BaggageItemServiceTest` | 10 | CRUD de itens e sugestão por IA |
| `baggage/BaggageItemControllerTest` | 5 | respostas HTTP de `/bagagem` |
| `GoogleAI/GeminiClientTest` | 4 | chamada HTTP ao Gemini (simulada) |
| `GoogleAI/GeminiResponseParserTest` | 6 | extração do texto e formatos inválidos |
| `GoogleAI/TravelPromptFactoryTest` | 3 | texto dos dois prompts |
| `GoogleAI/AiTextResponseJsonTest` | 2 | JSON `message` e `description` |
| `common/EntityLookupTest` | 2 | `findOrThrow` e 404 |
| `common/PageQueryTest` | 3 | busca e conversão skip → página |
| `models/DestinationModelTest` | 6 | contadores da entidade |
| `models/UsersJsonTest` | 2 | `passwordHash` fora do JSON |
| `ApiApplicationTests` | 1 | classe da aplicação |
| **Total** | **96** | |

## Teste × refatoração que ele protege

| PR | Refatoração | Testes que protegem |
|---|---|---|
| [PR-01](https://github.com/joaovfe/planit-api/tree/test/characterization) | rede de segurança | testes de serviço, controller e cliente HTTP, escritos sobre o código original |
| [R1 #23](https://github.com/joaovfe/planit-api/pull/23) | `AiClient`, `GeminiResponseParser` | `GeminiClientTest`, `GeminiResponseParserTest`, mocks de `AiClient` nos serviços |
| [R2](https://github.com/joaovfe/planit-api/tree/refactor/r2-prompt-factory) | `TravelPromptFactory` | `TripsServiceTest.generateSuggestion…` e `BaggageItemServiceTest.suggestBaggageItems…` (prompt inteiro), `TravelPromptFactoryTest` |
| [R3](https://github.com/joaovfe/planit-api/tree/refactor/r3-create-trip) | `resolveDestination`, `saveBaggageItems` | `TripsServiceTest.createTrip…`, incluindo a ordem das gravações (`InOrder`) |
| [R4 #24](https://github.com/joaovfe/planit-api/pull/24) | `findOrThrow`, `ResourceNotFoundException` | `EntityLookupTest` e as asserções de exceção dos três serviços |
| [R5](https://github.com/joaovfe/planit-api/tree/refactor/r5-counters) | contadores em `DestinationModel` | `DestinationServiceTest` (favoritar, desfavoritar, visualizar), `DestinationModelTest` |
| [R6](https://github.com/joaovfe/planit-api/tree/refactor/r6-ranking) | mapa de ranking | `DestinationServiceTest.ranking…` (3 casos) |
| [R7](https://github.com/joaovfe/planit-api/tree/refactor/r7-page-query) | `PageQuery` | `TripsServiceTest.listTrips…` (3 casos), `PageQueryTest` |
| [R8 #25](https://github.com/joaovfe/planit-api/pull/25) | código morto, `AiTextResponse` | `AiTextResponseJsonTest` (JSON inalterado) e os testes existentes |
| [fix #26](https://github.com/joaovfe/planit-api/pull/26) | `passwordHash` fora do JSON | `UsersJsonTest` |

## O que não está coberto e por quê

| Item | Motivo |
|---|---|
| 2 linhas do construtor público de `GeminiClient` (monta o `RestTemplate` pelo `RestTemplateBuilder`) | só roda com o contexto do Spring, que exige PostgreSQL e chave do Gemini |
| 1 branch de `GeminiResponseParser` | um formato de resposta que a API do Gemini não devolve na prática |
| Pacotes fora do escopo (`auth`, `security`, `users`, `reviews`, `comments`…) | fora do escopo aprovado ([dossiê](entrega-01-dossie.md#9-riscos-limitações-e-o-que-não-será-refatorado)) |
| Repositórios JPA e as consultas nativas do ranking | são interfaces; a consulta SQL só é validada com banco real |
| Contexto completo do Spring, filtros de segurança, JWT | não há banco no CI; fica como risco declarado |

## Evidências

| Afirmação | Evidência |
|---|---|
| 96 testes, 0 falhas | log do passo "Testes, JaCoCo e verificação de cobertura" do [run 46678759033](https://github.com/joaovfe/planit-api/actions/runs/46678759033) |
| 99,4% de linhas, 96,7% de branches | artefato `jacoco-report` do mesmo run (`jacoco.csv`); resumo calculado por [`scripts/coverage-summary.sh`](../scripts/coverage-summary.sh) |
| Original: 1 teste com erro, 0% | [dossiê, seção 4](entrega-01-dossie.md#4-baseline-medido-commit-original) |
| Barreira de 50% no CI | `jacoco.line.minimum` no [`pom.xml`](../pom.xml) e o passo `verify` do [workflow](../.github/workflows/ci.yml) |
| Bugs da seção 7.1 descritos nos testes sem correção | comentários em `TripsServiceTest` e `DestinationServiceTest` |

## Roteiro de 1 minuto

1. Abrir o resumo do job do CI: 96 testes, 99,4% de linhas, 96,7% de branches.
2. Mostrar `GeminiClientTest`: o Gemini é simulado com `MockRestServiceServer`, então o teste roda sem rede.
3. Mostrar `TripsServiceTest.generateSuggestion…`: compara o prompt inteiro, e é isso que protege o R2.
4. Dizer o que não está coberto: banco real e contexto do Spring.
