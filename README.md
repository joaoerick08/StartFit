# FitStart

Aplicativo web de controle de treinos para iniciantes. Permite montar rotinas, registrar cada treino (séries, repetições e cargas) e consultar o histórico.

Projeto acadêmico de Análise e Desenvolvimento de Sistemas (disciplina Projeto Integrador).

- **Equipe:** João Erick Moura da Silva
- **Professor:** Jeremias Serafim Araujo

## Acesso à aplicação implantada

| Item | Endereço |
|---|---|
| Aplicação (front-end) | `https://SEU-FRONT.vercel.app` *(preencher após a implantação)* |
| API (back-end) | `https://SUA-API.onrender.com` (teste em `/health`) |

> Na hospedagem gratuita do Render a API "dorme" após alguns minutos sem uso; o primeiro acesso pode levar cerca de 1 minuto. Abra `/health` antes da demonstração.

## Documentação

- [`Manual_do_Usuário.pdf`](Manual_do_Usuário.pdf): como usar o sistema.
- [`Relatório_de_Utilização_de_IA.pdf`](Relatório_de_Utilização_de_IA.pdf): uso crítico da IA em todo o ciclo.
- [`TestCasePlan.md`](TestCasePlan.md) e [`docs/EvidenciasDeTestes.md`](docs/EvidenciasDeTestes.md): plano de testes e evidências.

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

## Instalação e execução

### Opção A: tudo com Docker (mais simples)

Pré-requisito: Docker com Compose.

```
docker compose up -d --build
```

Abra `http://localhost:5173`. API em `http://localhost:8080` (teste em `/health`). Para parar: `docker compose down` (acrescente `-v` para apagar os dados do banco).

### Opção B: desenvolvimento sem contêineres para API e front

Pré-requisitos: Java 21, Maven, Node.js 20 ou superior e PostgreSQL (pode ser só o banco via Docker: `docker compose up -d db`).

**1. Banco de dados.** Com PostgreSQL local, crie o usuário e o banco, um comando por vez:

```sql
CREATE USER fitstart WITH PASSWORD 'fitstart';
CREATE DATABASE fitstart OWNER fitstart;
```

**2. Back-end** (pasta `backend`): `mvn spring-boot:run`. Sobe em `http://localhost:8080`. As tabelas e a biblioteca de exercícios são criadas na inicialização a partir de `src/main/resources/db/` (scripts idempotentes).

**3. Front-end** (pasta `frontend`): `npm install` e `npm run dev`. Sobe em `http://localhost:5173`.

## Implantação em produção

Arquitetura adotada, toda em planos gratuitos: **Supabase** (PostgreSQL) + **Render** (API em Docker) + **Vercel** (front-end estático).

```
Navegador --> Vercel (React) --HTTPS--> Render (Spring Boot) --JDBC/SSL--> Supabase (PostgreSQL)
```

**1. Banco (Supabase).** Crie um projeto em supabase.com. Em *Connect*, copie os dados do **Session pooler** (porta 5432): host `aws-0-<região>.pooler.supabase.com`, usuário `postgres.<project-ref>` e a senha definida na criação. Monte `DB_URL=jdbc:postgresql://<host>:5432/postgres?sslmode=require`. Não é preciso criar tabelas: a API as cria no primeiro start.

**2. API (Render).** Em *New > Blueprint*, aponte para este repositório (usa o `render.yaml`) ou crie um *Web Service* com *Root Directory* `backend` e runtime Docker. Defina as variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`, `CORS_ORIGIN` (endereço do front na Vercel, sem barra final) e `JWT_SECRET` (o Blueprint gera um valor aleatório). *Health Check Path*: `/health`.

**3. Front-end (Vercel).** *Add New Project*, importe o repositório, *Root Directory* `frontend`, preset Vite. Defina `VITE_API_URL` com o endereço da API no Render e faça o deploy. O `vercel.json` já trata as rotas do React Router.

**4. Ligação final.** Com o endereço da Vercel em mãos, volte ao Render e ajuste `CORS_ORIGIN`. Depois valide (checklist abaixo).

### Checklist de validação da implantação

1. `GET <API>/health` responde 200.
2. `GET <API>/rotinas` sem token responde 401.
3. No front: criar conta, entrar, criar rotina, iniciar e finalizar treino, ver o histórico.
4. Sair e entrar de novo: os dados continuam (persistência no Supabase).

## Variáveis de ambiente


| Variável | Descrição | Valor padrão (desenvolvimento) |
|---|---|---|
| DB_URL | URL JDBC do PostgreSQL | jdbc:postgresql://localhost:5432/fitstart |
| DB_USER | Usuário do banco | fitstart |
| DB_PASSWORD | Senha do banco | fitstart |
| JWT_SECRET | Chave para assinar os tokens JWT (mínimo 32 caracteres) | (definir antes de usar em produção) |
| CORS_ORIGIN | Endereço(s) do front-end autorizado(s), separados por vírgula | http://localhost:5173 |
| PORT | Porta da API (definida pelo Render) | 8080 |
| DB_POOL_SIZE | Conexões simultâneas com o banco | 5 |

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


## Manutenção

- **Atualizar a aplicação:** `git push` na `main`. Render e Vercel refazem o deploy automaticamente.
- **Logs:** painel do Render (aba *Logs*) para a API; painel da Vercel para o front.
- **Girar o segredo JWT:** altere `JWT_SECRET` no Render. Todos os usuários precisarão entrar de novo.
- **Backup do banco:** Supabase, em *Database > Backups*, ou `pg_dump` usando a mesma conexão do pooler.
- **Alterar o esquema:** edite `backend/src/main/resources/db/01_schema.sql` mantendo os comandos idempotentes (`IF NOT EXISTS`). O JPA roda com `ddl-auto=validate`: se entidade e tabela divergirem, a API não sobe.
- **Novos exercícios:** inclua em `db/02_exercicios.sql` (carga idempotente).
- **Problemas comuns:** erro de CORS no navegador = `CORS_ORIGIN` diferente do endereço real do front; API não sobe com erro de conexão = revise `DB_URL` (precisa do `sslmode=require` e do usuário `postgres.<ref>` no pooler); primeira chamada lenta = a API gratuita estava dormindo.

## Padrões de desenvolvimento

- **Git:** branch `main` protegida; trabalho em branches `feature/nome-da-funcionalidade` e integração por Pull Request com revisão.
- **Commits:** mensagens claras no padrão `feat:`, `fix:` e `docs:`.
- **Camadas (back-end):** Controller chama Service, e Service chama Repository, sem pular níveis; DTOs na borda da API.
- **Nomes:** classes em PascalCase, métodos e atributos em camelCase, tabelas e colunas em snake_case.
- **Segredos:** sempre em variáveis de ambiente, nunca no repositório.

## Aviso

O FitStart não substitui o acompanhamento de um profissional de educação física. A biblioteca de exercícios inicial deve ser revisada com fonte confiável.