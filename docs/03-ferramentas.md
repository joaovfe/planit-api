# 03-ferramentas.md

Bloco da apresentação: **Ferramentas**. Tudo entrou no PR-00 ([#22](https://github.com/joaovfe/planit-api/pull/22)) e roda em duas etapas: na máquina (hooks) e no CI.

## Ferramentas, versões e onde estão configuradas

| Finalidade | Ferramenta | Versão | Arquivo de configuração | Onde roda | Evidência de uso |
|---|---|---|---|---|---|
| Linter | Checkstyle, `google_checks.xml` ajustado para 4 espaços | plugin 3.6.0, Checkstyle 10.21.4 | [`config/checkstyle/checkstyle.xml`](../config/checkstyle/checkstyle.xml), [`suppressions.xml`](../config/checkstyle/suppressions.xml), [`pom.xml`](../pom.xml) | hook `pre-commit` e CI | passo "Checkstyle" do [CI](https://github.com/joaovfe/planit-api/actions/runs/46678759033): 0 violações no escopo |
| Linter complementar | PMD | plugin 3.26.0, PMD 7.7.0 | [`pom.xml`](../pom.xml) (ruleset padrão do plugin) | CI | passo "PMD" do mesmo run: 0 violações no escopo |
| Formatador | Spotless + google-java-format, estilo AOSP | plugin 2.44.4, gjf 1.25.2 | [`pom.xml`](../pom.xml) | hook `pre-commit` e CI (`spotless:check`) | commit `style:` do [PR-00](https://github.com/joaovfe/planit-api/pull/22) reformatou o escopo |
| Testes | JUnit 5, Mockito, AssertJ, MockRestServiceServer | JUnit 5.11.4, Mockito 5.14.2, AssertJ 3.26.3 (Spring Boot 3.4.5) | `src/test/java` | CI | 96 testes no [run](https://github.com/joaovfe/planit-api/actions/runs/46678759033) |
| Cobertura | JaCoCo, `check` de 50% de linhas no escopo | 0.8.12 | [`pom.xml`](../pom.xml), [`lombok.config`](../lombok.config) (ignora código gerado) | CI | artefato `jacoco-report` e resumo do job |
| Complexidade e tamanho | lizard e cloc | lizard 1.17.13, cloc 2.12 (local) e 2.06 (CI) | [`scripts/metrics.sh`](../scripts/metrics.sh), [`scripts/scope-files.sh`](../scripts/scope-files.sh) | CI (resumo do job) e relatório antes/depois | seção "Métricas do escopo" do resumo do job |
| Acoplamento | script próprio de fan-in, fan-out e instabilidade | Python 3 | [`scripts/package-metrics.py`](../scripts/package-metrics.py) | local | tabela em [`04-arquitetura-e-dependencias.md`](04-arquitetura-e-dependencias.md) |
| CI | GitHub Actions, JDK 17 (Temurin) | `actions/checkout@v4`, `setup-java@v4`, `upload-artifact@v4` | [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) | todo `pull_request` e todo `push`, menos `original` | [runs](https://github.com/joaovfe/planit-api/actions) |
| Hooks | Husky: `pre-commit` (Spotless + Checkstyle) e `commit-msg` (commitlint) | 9.1.7 | [`.husky/`](../.husky), [`package.json`](../package.json) | máquina local, `npm install` ativa | arquivos em `.husky/` |
| Validação de commits | commitlint, `@commitlint/config-conventional` | 19.8.1 | [`commitlint.config.js`](../commitlint.config.js) | hook `commit-msg` e job "Commits (Conventional Commits)" do CI | job `commitlint` verde nos PRs |
| Revisão | template de PR com checklist (smell, técnica, teste, lint, cobertura) | — | [`.github/pull_request_template.md`](../.github/pull_request_template.md) | GitHub | corpo dos PRs [#23](https://github.com/joaovfe/planit-api/pull/23), [#24](https://github.com/joaovfe/planit-api/pull/24), [#25](https://github.com/joaovfe/planit-api/pull/25) |

O linter está integrado em **duas** etapas (hook `pre-commit` e CI), como o projeto exige. O Checkstyle e o Spotless só olham o escopo (`includes` no `pom.xml`), para o resto do sistema não entrar na conta.

### Decisões de configuração

| Decisão | Motivo |
|---|---|
| Indentação de 4 espaços no Checkstyle | o projeto já usava 4 espaços; o Google Style usa 2 e geraria 292 avisos de indentação só por isso |
| Javadoc obrigatório desligado (`MissingJavadocMethod`, `MissingJavadocType`) | o escopo é pequeno e a documentação mora em `docs/`; Javadoc ficou onde agrega |
| Pacote `GoogleAI` mantido | o nome é do projeto original e está em `docs/escopo.txt`; só a regra `PackageName` é suprimida para ele |
| `jacoco.line.minimum` em `0.00` no PR-00 e `0.50` no PR de testes | o PR-00 ainda não tem testes; o mínimo sobe quando eles entram |

## Uso de IA

| Item | Detalhe |
|---|---|
| Modelo | Claude (Anthropic), via Claude Code: Sonnet 5.5 nas tarefas de execução e de refatoração |
| Tarefas em que foi usado | diagnóstico inicial (medições, catálogo de smells e plano da Entrega 01); configuração de Checkstyle, PMD, Spotless, JaCoCo, CI, Husky e commitlint; escrita dos testes de caracterização; as refatorações R1 a R8 e o `fix` do `passwordHash`; medições antes/depois; rascunho desta documentação |
| Como o código gerado foi revisado | 1) cada refatoração é um PR pequeno com um teste que descreve o comportamento atual e que roda no CI, sem execução local; 2) o linter e o Spotless barram estilo; 3) o diff de cada PR precisa de aprovação de um integrante que não é o autor, com comentários classificados como bloqueantes ou não (estado atual das revisões em [`05-repositorio.md`](05-repositorio.md)); 4) os números das tabelas foram medidos por ferramenta, nenhum foi estimado |
| Limitações encontradas | a IA não rodou os testes (regra do projeto), então dois testes escritos por ela falharam no primeiro CI (stubbing aninhado do Mockito em `DestinationServiceTest`) e foram corrigidos; o filtro de classes do JaCoCo estava no nível errado e a cobertura saiu 0% até ser movido para os goals `report` e `check`; a IA escolheu `Extract Superclass` em vez de unir as duas classes do S05, para não mudar os nomes `message` e `description` do JSON; precisa de revisão humana para decidir mudanças de contrato (404 no lugar de 500) |

## Evidências

| Afirmação | Evidência |
|---|---|
| Ferramentas e versões | [`pom.xml`](../pom.xml), [`package.json`](../package.json), [`package-lock.json`](../package-lock.json) |
| Linter em duas etapas | [`.husky/pre-commit`](../.husky/pre-commit) e passos Spotless, Checkstyle e PMD do [`ci.yml`](../.github/workflows/ci.yml) |
| commitlint no hook e no CI | [`.husky/commit-msg`](../.husky/commit-msg) e job `commitlint` do [`ci.yml`](../.github/workflows/ci.yml) |
| 0 violações no escopo | passos Checkstyle e PMD do [run 46678759033](https://github.com/joaovfe/planit-api/actions/runs/46678759033) |
| Falhas da IA registradas | primeiro run do branch de testes (stubbing aninhado) e commit [`fix(build)`](https://github.com/joaovfe/planit-api/pull/22) do JaCoCo |

## Roteiro de 1 minuto

1. Mostrar o fluxo: `git commit` dispara Husky (Spotless + Checkstyle, depois commitlint) e o `push` dispara o CI.
2. Abrir um run do CI: lint, 96 testes, cobertura no resumo e o artefato do JaCoCo.
3. Dizer, sem rodeio, que a IA (Claude) escreveu o código, mostrar os dois erros dela que o CI pegou e como cada PR foi revisado por outra pessoa.
