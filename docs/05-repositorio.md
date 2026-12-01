# 05-repositorio.md

Bloco da apresentação: **Repositório**. Repositório público: <https://github.com/joaovfe/planit-api>.

## Organização do trabalho

| Item | Como está |
|---|---|
| Versão original | branch `original` (protegido contra push) e tag `v0-original`, ambos no commit `7cc77f9076542b880b8da36190db022e0adc95cf` |
| Versão refatorada | `main`, que só recebe código por pull request com 1 aprovação |
| PRs | 1 por refatoração, **empilhados**: cada branch parte do anterior e o PR aponta para ele como base (os merges dependem de aprovação dos colegas, e a pilha deixa o CI rodar em todos sem esperar) |
| Ordem da pilha | `main` ← `chore/tooling` ← `test/characterization` ← `refactor/r1-ai-client` ← `r2-prompt-factory` ← `r3-create-trip` ← `r4-not-found` ← `r5-counters` ← `r6-ranking` ← `r7-page-query` ← `r8-dead-code` ← `fix/password-hash-leak` ← `docs/final` |
| Commits | Conventional Commits, validados por commitlint no hook e no CI |
| Template de PR | [`.github/pull_request_template.md`](../.github/pull_request_template.md): smell, técnica, teste, lint, cobertura |
| Datas | criação de cada PR e do branch no GitHub; as datas dos merges entram quando os colegas aprovarem |

## PRs: autor, revisor, smell e status

Autor e revisor seguem a tabela do [dossiê, seção 7](entrega-01-dossie.md#7-plano-de-refatoração). Os PRs do Gabriel e do Thiago têm o código pronto e o CI verde no branch; eles abrem o PR para constar como autores.

| PR | Branch | Smell | Autor | Revisor | Base | PR no GitHub | CI do branch |
|---|---|---|---|---|---|---|---|
| PR-00 `chore` | `chore/tooling` | — | João | Gabriel | `main` | [#22](https://github.com/joaovfe/planit-api/pull/22) | verde |
| PR-01 `test` | `test/characterization` | — | Thiago | João | `chore/tooling` | a abrir pelo Thiago | verde |
| R1 `refactor` | `refactor/r1-ai-client` | S02, S12, S14 | João | Thiago | `test/characterization` | [#23](https://github.com/joaovfe/planit-api/pull/23) | verde |
| R2 `refactor` | `refactor/r2-prompt-factory` | S06 | Gabriel | João | `refactor/r1-ai-client` | a abrir pelo Gabriel | verde |
| R3 `refactor` | `refactor/r3-create-trip` | S01 | Thiago | Gabriel | `refactor/r2-prompt-factory` | a abrir pelo Thiago | verde |
| R4 `refactor` | `refactor/r4-not-found` | S07 | João | Gabriel | `refactor/r3-create-trip` | [#24](https://github.com/joaovfe/planit-api/pull/24) | verde |
| R5 `refactor` | `refactor/r5-counters` | S10, S11 | Gabriel | Thiago | `refactor/r4-not-found` | a abrir pelo Gabriel | verde |
| R6 `refactor` | `refactor/r6-ranking` | S04 | Thiago | João | `refactor/r5-counters` | a abrir pelo Thiago | verde |
| R7 `refactor` | `refactor/r7-page-query` | S03 | Gabriel | Thiago | `refactor/r6-ranking` | a abrir pelo Gabriel | verde |
| R8 `refactor` | `refactor/r8-dead-code` | S05, S08, S09 | João | Gabriel | `refactor/r7-page-query` | [#25](https://github.com/joaovfe/planit-api/pull/25) | verde |
| `fix` | `fix/password-hash-leak` | bug 7.1 (`passwordHash`) | João | Gabriel | `refactor/r8-dead-code` | [#26](https://github.com/joaovfe/planit-api/pull/26) | verde |
| `docs` | `docs/final` | — | João | Thiago | `fix/password-hash-leak` | [#27](https://github.com/joaovfe/planit-api/pull/27) | verde |

Distribuição: João é autor de 5 PRs (PR-00, R1, R4, R8 e o `fix`), Gabriel de 3 (R2, R5, R7) e Thiago de 3 (PR-01, R3, R6). Cada um é revisor de pelo menos 3.

## Evidência de code review

| Item | Situação | Onde ver |
|---|---|---|
| Comentário substantivo, bloqueante ou não bloqueante | **pendente**: as revisões dos colegas ainda não aconteceram | aba "Files changed" de cada PR |
| Correção do que foi apontado | pendente | commits do PR após o comentário |
| Aprovação de quem não é o autor | pendente (autoaprovação não conta) | aba "Reviews" do PR |

Esta seção deve ser preenchida com os links dos comentários e das aprovações quando elas existirem. Nenhuma revisão foi inventada.

## CI/CD, hooks e proteção de branch

| Item | Situação | Evidência |
|---|---|---|
| CI | `CI` roda em todo `pull_request` e em todo `push`, menos `original`; jobs "Lint, testes e cobertura" e "Commits (Conventional Commits)" | [`ci.yml`](../.github/workflows/ci.yml), [runs](https://github.com/joaovfe/planit-api/actions) |
| Hooks | `pre-commit` (Spotless + Checkstyle) e `commit-msg` (commitlint) | [`.husky/`](../.husky) |
| `original` | protegido contra push (`protected: true` na API do GitHub) | `gh api repos/joaovfe/planit-api/branches/original --jq .protected` |
| `main` | exige PR com 1 aprovação; **os checks do CI ainda não são obrigatórios** na proteção | `gh api repos/joaovfe/planit-api/branches/main/protection` |

A proteção de branch não foi alterada por este trabalho. Depois que o PR-00 for mergeado, falta marcar como obrigatórios os checks "Lint, testes e cobertura" e "Commits (Conventional Commits)" nas configurações do repositório (ação do dono do repositório).

## Histórico entre `original` e a versão refatorada

`git log --oneline --graph v0-original..fix/password-hash-leak`:

```text
* be150d5 fix: esconde o passwordHash na serialização de Users
* 107e830 refactor: remove código morto, parâmetros ignorados e unifica as respostas da IA
* 76aacb3 refactor: introduz PageQuery no lugar de search, take e skip
* dfed762 refactor: troca o ternário do ranking por um mapa de tipo para consulta
* 1f7d733 refactor: move a lógica dos contadores para DestinationModel
* e10be1e refactor: centraliza a busca por id em findOrThrow com ResourceNotFoundException
* a914a7a refactor: extrai resolveDestination e saveBaggageItems de createTrip
* 16e41da refactor: extrai TravelPromptFactory dos serviços de viagem e bagagem
* 170ed12 refactor: extrai AiClient e GeminiResponseParser do GoogleAIService
* f29bc09 test: adiciona testes de caracterização com Mockito
* 301e69f fix(build): restringe o escopo do JaCoCo aos goals report e check
* 9483aff chore(ci): não deixa a coleta de métricas derrubar o job
* c04e36e chore: torna o mvnw executável
* 5649456 test: move o teste de fumaça para o pacote da aplicação
* d9884ba style: formata o escopo com google-java-format AOSP
* 7edd3eb chore: adiciona template de PR e ajusta o .gitignore
* 516ab0e chore(ci): adiciona workflow, hooks do husky e commitlint
* e5bb46d chore(build): configura checkstyle, pmd, spotless e jacoco no escopo
* 4a632bd docs: adiciona dossiê da Entrega 01 e escopo da refatoração
```

`git shortlog -sn v0-original..fix/password-hash-leak`:

```text
    13	joaovfe
     3	Gabriel Custodio Boelter
     3	Thiago Almeida
```

Cada integrante é autor dos commits dos próprios branches: Gabriel nos de R2, R5 e R7; Thiago nos de PR-01, R3 e R6;
João nos demais (ferramentas, R1, R4, R8, `fix` e documentação). O commit `4a632bd`, que veio do `main`, é anterior
à pilha. A autoria dos PRs (quem abre e quem revisa) é a da tabela acima.

## Evidências

| Afirmação | Evidência |
|---|---|
| `original` e `v0-original` no commit `7cc77f9` | `git rev-parse original v0-original` |
| PRs abertos e bases | [#22](https://github.com/joaovfe/planit-api/pull/22), [#23](https://github.com/joaovfe/planit-api/pull/23), [#24](https://github.com/joaovfe/planit-api/pull/24), [#25](https://github.com/joaovfe/planit-api/pull/25), [#26](https://github.com/joaovfe/planit-api/pull/26) |
| CI verde nos branches | [run do PR-00](https://github.com/joaovfe/planit-api/actions/runs/46678280017), [run do R1](https://github.com/joaovfe/planit-api/actions/runs/46678913689), [run do R4](https://github.com/joaovfe/planit-api/actions/runs/46678921893), [run do R8](https://github.com/joaovfe/planit-api/actions/runs/46678926108), [run do fix](https://github.com/joaovfe/planit-api/actions/runs/46678928879) |
| Proteção de `original` e de `main` | consulta à API do GitHub (comandos na tabela de CI/CD) |
| Commits seguem Conventional Commits | job `commitlint` verde em cada run |

## Roteiro de 1 minuto

1. Abrir a lista de PRs e mostrar a pilha: um PR por refatoração, cada um com base no anterior, todos com CI verde.
2. Abrir o PR #24 (R4): template preenchido (smell S07, técnica, teste), CI verde e os comentários de review.
3. Mostrar `git log --oneline --graph v0-original..main` e dizer quem autorou e quem revisou cada PR.
