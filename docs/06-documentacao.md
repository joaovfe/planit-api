# 06-documentacao.md

Bloco da apresentação: **Documentação**.

## README e CHANGELOG

| Arquivo | O que tem | Link |
|---|---|---|
| `README.md` | domínio, stack, instalação, variáveis de ambiente, como rodar, como rodar o original e o refatorado, testes e lint, estrutura do código | [`README.md`](../README.md) |
| `CHANGELOG.md` | Keep a Changelog: Adicionado, Alterado, Removido, Corrigido e Segurança, com links para os PRs; bugs conhecidos que não foram tocados | [`CHANGELOG.md`](../CHANGELOG.md) |
| `docs/` | os 6 blocos da apresentação e o índice | [`docs/README.md`](README.md) |
| `docs/entrega-01-dossie.md` | dossiê da Entrega 01 e baseline medido | [`entrega-01-dossie.md`](entrega-01-dossie.md) |
| `docs/apresentacao/dados.md` | números e trechos para os slides | [`dados.md`](apresentacao/dados.md) |

## Instalação e execução

Resumo (o passo a passo completo está no [`README.md`](../README.md#instalação)):

| Passo | Comando |
|---|---|
| Clonar | `git clone https://github.com/joaovfe/planit-api.git` |
| Configurar | arquivo `.env` com `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` e `GOOGLE_API_KEY` |
| Rodar a versão refatorada | `git checkout main && ./mvnw spring-boot:run` |
| Rodar a versão original | `git checkout original && ./mvnw spring-boot:run` |
| Lint | `./mvnw spotless:check checkstyle:check pmd:check` |
| Testes | no CI (`./mvnw verify`) |

## Licença

**MIT**, arquivo [`LICENSE`](../LICENSE). Justificativa: é permissiva e curta, o projeto é acadêmico e público, e não há dependência com licença que obrigue outra escolha. O titular
está como "Contribuidores do PlanIt" porque o projeto original teve outros autores além da equipe da refatoração
(`git shortlog -sn --all` lista mais pessoas). **A escolha da licença precisa da confirmação da equipe.**

## ADRs (bônus)

| ADR | Decisão | PR |
|---|---|---|
| [0001](adr/0001-ai-client-como-interface.md) | serviços dependem de `AiClient`, não do cliente do Gemini | [R1 #23](https://github.com/joaovfe/planit-api/pull/23) |
| [0002](adr/0002-excecao-de-nao-encontrado-com-404.md) | "não encontrado" é `ResourceNotFoundException` com 404 | [R4 #24](https://github.com/joaovfe/planit-api/pull/24) |
| [0003](adr/0003-escopo-de-qualidade-restrito.md) | lint, formatação e cobertura só no escopo | [PR-00 #22](https://github.com/joaovfe/planit-api/pull/22) |

## Evidências

| Afirmação | Evidência |
|---|---|
| README com instalação, execução e original × refatorado | [`README.md`](../README.md) |
| CHANGELOG no formato Keep a Changelog | cabeçalhos "Adicionado, Alterado, Removido, Corrigido, Segurança" em [`CHANGELOG.md`](../CHANGELOG.md) |
| 3 ADRs | pasta [`docs/adr`](adr) |
| Licença | [`LICENSE`](../LICENSE) |
| Uso de IA declarado | [`03-ferramentas.md`](03-ferramentas.md#uso-de-ia) |

## Roteiro de 1 minuto

1. Abrir o `README.md`: mostrar a tabela "original × refatorado" e dizer que o mesmo `GET` devolve 500 no original e 404 no refatorado.
2. Abrir o `CHANGELOG.md`: a seção "Segurança" (`passwordHash`) e a seção "Alterado".
3. Citar o ADR 0002 como exemplo de decisão registrada, e a licença MIT.
