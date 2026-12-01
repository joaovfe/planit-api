# Changelog

Todas as mudanças relevantes deste projeto ficam aqui.
O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/).

## [Não lançado]

### Segurança

- `GET /viagens` e demais respostas que serializam `Users` não devolvem mais o `passwordHash`
  (campo marcado com `@JsonIgnore`). Antes, o hash da senha do dono da viagem e dos participantes
  saía no JSON.
