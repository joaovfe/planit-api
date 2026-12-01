## Resumo

<!-- 1 a 3 frases: o que mudou e por quê. -->

## Refatoração

| Campo | Preenchimento |
|---|---|
| ID do smell | <!-- ex.: S07 (docs/01-analise-de-smells.md) --> |
| Técnica aplicada | <!-- nome no catálogo + grupo (ex.: Extract Method, Composição de métodos) --> |
| Antes → depois | <!-- trecho resumido ou link para o diff --> |
| Teste que protege | <!-- classe de teste que cobre o comportamento --> |
| Depende de | <!-- PR anterior da pilha, se houver --> |

## Checklist

- [ ] Comportamento preservado (nenhum bug da seção 7.1 do dossiê foi "corrigido" aqui)
- [ ] Smell identificado e técnica do catálogo citada acima
- [ ] Teste novo ou existente protege a mudança, e passou no CI
- [ ] Lint limpo: `spotless:check`, `checkstyle:check` e `pmd:check`
- [ ] Cobertura de linhas do escopo ≥ 50% (relatório no resumo do job do CI)
- [ ] Commits em Conventional Commits (o commitlint valida)
- [ ] Revisado por alguém que não é o autor
