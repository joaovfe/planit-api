# ADR 0003: lint, formatação e cobertura só no escopo da refatoração

- **Status:** aceito (PR [PR-00 #22](https://github.com/joaovfe/planit-api/pull/22))

## Contexto

O projeto inteiro tem 2.315 linhas de Java, acima do limite de 800 da disciplina. O escopo aprovado tem 22
arquivos (731 linhas no original). O Checkstyle sobre o projeto inteiro dava 1.355 avisos, 491 no escopo.

## Decisão

Checkstyle, PMD, Spotless e JaCoCo olham só o escopo (`docs/escopo.txt` mais o pacote novo `common`), por
`includes` no `pom.xml`. Os checks falham o CI quando há violação. A cobertura mínima é de 50% de linhas.

## Consequências

- O CI fica verde sem exigir que `auth`, `security`, `users` e o restante sejam reformatados.
- A cobertura de 99,4% mede o escopo, não o sistema inteiro; isso está dito nos docs.
- O pacote `common` entrou no escopo porque nasceu das refatorações R4 e R7. Os pacotes fora do escopo
  (e o ciclo `configuration ↔ security` que já existia) continuam como estavam.
