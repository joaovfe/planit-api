# PlanIt API

API de planejamento e recomendação de viagens. O usuário cadastra preferências (país, clima e estação), recebe
sugestões de destino geradas por IA (Google Gemini), planeja viagens com participantes e lista de bagagem, favorita
destinos e vê um ranking dos mais vistos e favoritados.

Este repositório é o **projeto final de Clean Code (2026.2)**: o núcleo de viagens e recomendação foi refatorado
por Pull Requests, com testes, linter e CI. A documentação da refatoração está em [`docs/`](docs/README.md) e o
histórico de mudanças em [`CHANGELOG.md`](CHANGELOG.md).

| | |
|---|---|
| Equipe | João Vitor Figueiredo Espindola, Gabriel Boelter, Thiago Almeida |
| Stack | Java 17, Spring Boot 3.4.5 (Web, Security, Data JPA), PostgreSQL, Lombok, JJWT, Google Gemini |
| Versão original (congelada) | branch `original` e tag `v0-original`, commit `7cc77f9` |
| Versão refatorada | branch `main` |
| Licença | [MIT](LICENSE) |

## Pré-requisitos

- JDK 17 e PostgreSQL (o schema `planit` e as tabelas precisam existir; o repositório não tem migrations)
- Uma chave da API do Google AI (Gemini)
- Node 20 ou superior, só se for usar os hooks de commit (opcional)

## Instalação

```bash
git clone https://github.com/joaovfe/planit-api.git
cd planit-api
touch .env   # preencha com as variáveis da tabela abaixo
```

Variáveis lidas por `src/main/resources/application.yaml` (podem ir no `.env` na raiz, que a aplicação carrega
quando `ENV` não está definido ou é `local`):

| Variável | Para quê |
|---|---|
| `DATABASE_URL` | URL JDBC, por exemplo `jdbc:postgresql://localhost:5432/planit` |
| `DATABASE_USERNAME`, `DATABASE_PASSWORD` | credenciais do PostgreSQL |
| `GOOGLE_API_KEY` | chave do Gemini |
| `SERVER_PORT` | opcional, o padrão é `8000` |

## Execução

```bash
./mvnw spring-boot:run          # Linux e macOS
mvnw.cmd spring-boot:run        # Windows
```

A API sobe em `http://localhost:8000`. Com Docker: `docker build -t planit-api . && docker run --env-file .env -p 8000:8000 planit-api`.

## Como rodar o original e o refatorado

As duas versões usam o mesmo banco e as mesmas variáveis. Rode uma de cada vez (ou em portas diferentes com `SERVER_PORT`).

```bash
# Versão original
git checkout original          # ou: git checkout v0-original
./mvnw spring-boot:run

# Versão refatorada
git checkout main
./mvnw spring-boot:run
```

Demonstração com os mesmos endpoints nas duas versões (precisa de login: `POST /auth/login` com `{"email","password"}`
devolve o token; use `Authorization: Bearer <token>`):

| Chamada | No `original` | No `main` |
|---|---|---|
| `GET /destino/ranking?visualizationType=FAVORITE` | ranking por favoritos | igual |
| `GET /viagens?search=&take=5&skip=0` | lista de viagens; o usuário vem com `passwordHash` | igual, **sem** `passwordHash` |
| `GET /destino/999999` (id inexistente) | HTTP 500 | HTTP 404 com a mesma mensagem |
| `GET /viagens/baggage-items/{id}` | sugestão de bagagem do Gemini (`description`) | igual |

## Testes e qualidade

Os testes unitários rodam no CI (GitHub Actions), a cada push e PR. Localmente só se compila e se roda o lint:

```bash
./mvnw -q -DskipTests compile                       # compilar
./mvnw spotless:check checkstyle:check pmd:check    # lint do escopo
./mvnw spotless:apply                               # formatar
```

No CI: `./mvnw verify` roda os testes (JUnit 5 e Mockito), gera o relatório do JaCoCo e exige 50% de linhas no
escopo. O resultado está no resumo do job e no artefato `jacoco-report`.

Hooks de commit (opcional): `npm install` instala o Husky. O `pre-commit` roda Spotless e Checkstyle e o
`commit-msg` valida a mensagem com commitlint (Conventional Commits).

## Estrutura do código

```text
src/main/java/com/planit/api/
  trips/        viagens (controller, service, dtos)
  destination/  destinos, favoritos e ranking
  baggage/      itens de bagagem
  GoogleAI/     AiClient, GeminiClient, GeminiResponseParser, TravelPromptFactory
  common/       EntityLookup, ResourceNotFoundException, PageQuery
  repositories/ repositórios JPA
```

Fora do escopo da refatoração: `auth`, `security`, `configuration`, `users`, `roles`, `reviews`, `comments`,
`country`, `climate`, `season`, `about`, `enums` e `models`.

## Documentação

| Documento | Conteúdo |
|---|---|
| [`docs/README.md`](docs/README.md) | índice e blocos da apresentação |
| [`docs/entrega-01-dossie.md`](docs/entrega-01-dossie.md) | dossiê e baseline medido |
| [`docs/adr/`](docs/adr) | decisões de arquitetura e de refatoração |
| [`docs/apresentacao/dados.md`](docs/apresentacao/dados.md) | números e trechos para os slides |
| [`CHANGELOG.md`](CHANGELOG.md) | mudanças, no formato Keep a Changelog |
