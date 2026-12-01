# ADR 0002: "não encontrado" é `ResourceNotFoundException` com HTTP 404

- **Status:** aceito (PR [R4 #24](https://github.com/joaovfe/planit-api/pull/24))
- **Smell:** S07

## Contexto

O padrão "buscar por id ou lançar" aparecia 12 vezes em três serviços, com `IllegalArgumentException` e
`RuntimeException`. Como nenhuma das duas tem tratamento próprio no Spring, o cliente recebia HTTP 500 para um
recurso que simplesmente não existe.

## Decisão

Um método único, `EntityLookup.findOrThrow(repository, id, mensagem)`, que lança `ResourceNotFoundException`.
A exceção estende `ResponseStatusException` com status 404, então não foi preciso criar um `@ControllerAdvice`.
As mensagens ficaram idênticas, inclusive a "Viagem não encontrada" ao excluir destino (bug 7.1, não corrigido).

## Consequências

- Mudar o tratamento de "não encontrado" é editar um arquivo.
- **Mudança observável, de propósito:** o status passa de 500 para 404. Está no CHANGELOG.
- A busca de usuário por e-mail em `generateSuggestion` já lançava 404 e não usa `findOrThrow`, porque não é busca por id.
