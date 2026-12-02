# FitStart

Aplicativo web de controle de treinos para iniciantes. Permite montar rotinas, registrar cada treino (séries, repetições e cargas) e consultar o histórico.

Projeto acadêmico de Análise e Desenvolvimento de Sistemas (disciplina Projeto Intregador).

- **Equipe:** João Erick Moura da Silva
- **Professor:** Jeremias Serafim Araujo

## Escopo do MVP

Cadastro e login, biblioteca de exercícios, criação e edição de rotinas, registro de treino e histórico de treinos. Os requisitos completos estão na pasta `docs/`.

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Front-end | React, Vite, React Router, Tailwind CSS, axios |
| Back-end | Java 21, Spring Boot 3, Spring Security, Spring Data JPA, JWT |
| Banco de dados | PostgreSQL |
| Testes | JUnit e Mockito |

## Estrutura

```
fitstart/
|-- docs/                 # artefatos das macro entregas (PDF)
|-- backend/              # API Spring Boot
|-- frontend/             # aplicação React + Vite
`-- .env.example          # variáveis de ambiente de exemplo
```

## Como executar

Pré-requisitos: Java 21, Maven, Node.js 20 ou superior e PostgreSQL instalado e em execução.

**1. Banco de dados**

Com o PostgreSQL em execução, crie o usuário e o banco do projeto (no pgAdmin, em *Query Tool*, ou no `psql`), um comando por vez:

```sql
CREATE USER fitstart WITH PASSWORD 'fitstart';
CREATE DATABASE fitstart OWNER fitstart;
```

Esses valores são os padrões do projeto (veja *Variáveis de ambiente*). Para usar outros, defina `DB_URL`, `DB_USER` e `DB_PASSWORD`.

**2. Back-end** (pasta `backend`)

```
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. Teste em `http://localhost:8080/health`.
As tabelas e a biblioteca de exercícios são criadas na inicialização a partir de `src/main/resources/db/`.

**3. Front-end** (pasta `frontend`)

```
npm install
npm run dev
```

O front-end sobe em `http://localhost:5173`.

## Variáveis de ambiente

| Variável | Descrição | Valor padrão (desenvolvimento) |
|---|---|---|
| DB_URL | URL JDBC do PostgreSQL | jdbc:postgresql://localhost:5432/fitstart |
| DB_USER | Usuário do banco | fitstart |
| DB_PASSWORD | Senha do banco | fitstart |
| JWT_SECRET | Chave para assinar os tokens JWT | (definir antes de usar em produção) |
| CORS_ORIGIN | Endereço do front-end autorizado | http://localhost:5173 |

No front-end, a variável `VITE_API_URL` define o endereço da API (padrão `http://localhost:8080`).

## Testes

```
cd backend  && mvn test      # JUnit 5 + Mockito (services e JWT)
cd frontend && npm test      # Vitest + Testing Library
```

O plano e os casos de teste estão em [`TestCasePlan.md`](TestCasePlan.md); os resultados e defeitos encontrados, em [`docs/EvidenciasDeTestes.md`](docs/EvidenciasDeTestes.md). O uso de IA no desenvolvimento está documentado em [`Registro_de_Utilização_da_IA.pdf`](Registro_de_Utilização_da_IA.pdf).

## Endpoints principais

| Método | Rota | Descrição |
|---|---|---|
| POST | `/auth/register`, `/auth/login` | Cadastro e login (devolvem o token JWT) |
| GET | `/exercicios?grupo=` | Biblioteca de exercícios |
| GET, POST | `/rotinas` | Listar e criar rotinas |
| GET, PUT, DELETE | `/rotinas/{id}` | Consultar, editar e excluir rotina |
| POST | `/treinos` | Iniciar treino a partir de uma rotina |
| GET | `/treinos/em-andamento` | Treino aberto (204 se não houver) |
| PUT | `/treinos/series/{id}` | Registrar repetições, carga e conclusão da série |
| POST | `/treinos/{id}/finalizar` | Finalizar o treino |
| GET | `/treinos`, `/treinos/{id}` | Histórico e detalhe |

Todas as rotas, exceto `/health` e `/auth/**`, exigem `Authorization: Bearer <token>`.

## Padrões de desenvolvimento

- **Git:** branch `main` protegida; trabalho em branches `feature/nome-da-funcionalidade` e integração por Pull Request com revisão.
- **Commits:** mensagens claras no padrão `feat:`, `fix:` e `docs:`.
- **Camadas (back-end):** Controller chama Service, e Service chama Repository, sem pular níveis; DTOs na borda da API.
- **Nomes:** classes em PascalCase, métodos e atributos em camelCase, tabelas e colunas em snake_case.
- **Segredos:** sempre em variáveis de ambiente, nunca no repositório.

## Aviso

O FitStart não substitui o acompanhamento de um profissional de educação física. A biblioteca de exercícios inicial deve ser revisada com fonte confiável.