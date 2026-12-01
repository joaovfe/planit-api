# Documentação da refatoração do PlanIt

Cada arquivo abaixo corresponde a um bloco da apresentação de 10 minutos e termina com as seções **Evidências** e **Roteiro de 1 minuto**.

| Arquivo | Bloco da apresentação | O que mostra |
|---|---|---|
| [`01-analise-de-smells.md`](01-analise-de-smells.md) | Análise de smells | 14 smells, 13 eliminados; os 5 principais com antes e depois |
| [`02-cobertura-de-testes.md`](02-cobertura-de-testes.md) | Cobertura de testes | 96 testes, 99,4% de linhas, testes × refatorações |
| [`03-ferramentas.md`](03-ferramentas.md) | Ferramentas | linter, formatador, hooks, CI, commitlint e uso de IA |
| [`04-arquitetura-e-dependencias.md`](04-arquitetura-e-dependencias.md) | Arquitetura e dependências | diagramas antes e depois, fan-in, fan-out e instabilidade |
| [`05-repositorio.md`](05-repositorio.md) | Repositório | PRs, revisores, CI, proteção de branch e `git log` |
| [`06-documentacao.md`](06-documentacao.md) | Documentação | README, CHANGELOG, licença e ADRs |

Os blocos "Contexto", "Demonstração do projeto refatorado" e "Fechamento" da apresentação usam o
[`entrega-01-dossie.md`](entrega-01-dossie.md) e o [`apresentacao/dados.md`](apresentacao/dados.md).

## Outros arquivos

| Arquivo | Conteúdo |
|---|---|
| [`entrega-01-dossie.md`](entrega-01-dossie.md) | Entrega 01: dossiê, baseline e plano de refatoração |
| [`escopo.txt`](escopo.txt) | lista dos 22 arquivos do escopo (medida no commit original) |
| [`apresentacao/dados.md`](apresentacao/dados.md) | números, trechos e roteiro de demonstração para os slides |
| [`adr/`](adr) | decisões de arquitetura e de refatoração |

## Evidências

| Afirmação | Evidência |
|---|---|
| Os 6 arquivos existem | este diretório |
| Todos os números vêm de medição | cada arquivo cita o comando, o run do CI ou o script usado |

## Roteiro de 1 minuto

Abrir esta página, percorrer a tabela na ordem dos blocos da apresentação e dizer em uma frase o que cada arquivo prova.
