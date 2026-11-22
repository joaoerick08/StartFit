# Plano e Casos de Teste - FitStart

**Disciplina:** Programar em Linguagem Interpretada | **Macro Entrega 3** | **Equipe:** João Erick Moura da Silva

## 1. Objetivo e escopo

Validar as funcionalidades do MVP (RF01, RF03 a RF08): cadastro e login, biblioteca de exercícios, rotinas, registro de treino e histórico. Os testes cobrem regras de negócio, validações, isolamento de dados entre usuários e o comportamento das telas.

## 2. Estratégia

| Nível | Ferramenta | Onde | O que valida |
|---|---|---|---|
| Unidade (back-end) | JUnit 5 + Mockito | `backend/src/test` | Regras dos services e do JWT, sem banco |
| Unidade e componente (front-end) | Vitest + Testing Library | `frontend/src/**/*.test.*` | Validações, utilitários e telas com a API simulada |
| Aceitação manual | Navegador + API real | Seção 5 | Fluxo completo com PostgreSQL |

**Como executar:** `cd backend && mvn test` e `cd frontend && npm test`.

**Critérios de aceite da entrega:** todos os testes automatizados passando; fluxo manual (seção 5) executado sem falhas; defeitos encontrados registrados em `docs/EvidenciasDeTestes.md` com a correção.

## 3. Casos de teste automatizados

### RF01 - Cadastro e login

| ID | Cenário | Resultado esperado | Teste automatizado |
|---|---|---|---|
| CT-01 | Cadastrar com dados válidos | Usuário criado; senha gravada com hash BCrypt; e-mail em minúsculas; token JWT devolvido | `AuthServiceTest.deveRegistrarUsuarioComSenhaCriptografadaEEmailNormalizado` |
| CT-02 | Cadastrar com e-mail já existente | 409 e nada é gravado | `AuthServiceTest.deveRecusarEmailJaCadastrado` |
| CT-03 | Login correto | Token cujo assunto é o id do usuário | `AuthServiceTest.deveEntrarComCredenciaisCorretas` |
| CT-04 | Login com senha errada | 401 | `AuthServiceTest.deveRecusarSenhaIncorreta` |
| CT-05 | Login com e-mail inexistente | 401 com a mesma mensagem da senha errada (não revela se o e-mail existe) | `AuthServiceTest.deveRecusarEmailInexistente...` |
| CT-06 | Token válido | Id do usuário extraído | `JwtServiceTest.deveGerarTokenEExtrairOIdDoUsuario` |
| CT-07 | Token adulterado, de outra chave ou expirado | `JwtException` | `JwtServiceTest` (3 testes) |
| CT-08 | Formulário de login/cadastro com dados inválidos | Mensagens de erro e nenhuma chamada à API | `validacao.test.js` (4), `Login.test.jsx` |
| CT-09 | Login bem-sucedido na tela | Token salvo no navegador | `Login.test.jsx` |
| CT-10 | Login recusado na tela | Mensagem da API exibida; nada salvo | `Login.test.jsx` |

### RF04 e RF05 - Rotinas

| ID | Cenário | Resultado esperado | Teste automatizado |
|---|---|---|---|
| CT-11 | Criar rotina com 2 exercícios | Itens numerados 1 e 2; nome sem espaços nas pontas | `RotinaServiceTest.deveCriarRotinaNumerandoOsItensEmOrdem` |
| CT-12 | Criar rotina com exercício inexistente | 400 e nada é salvo | `RotinaServiceTest.deveRecusarExercicioInexistente` |
| CT-13 | Consultar rotina de outro usuário | 404 | `RotinaServiceTest.naoDeveEntregarRotinaDeOutroUsuario` |
| CT-14 | Editar rotina | Itens antigos substituídos pelos novos | `RotinaServiceTest.atualizarDeveSubstituirTodosOsItens` |
| CT-15 | Excluir rotina | Apenas a rotina do próprio usuário é removida | `RotinaServiceTest.excluirDeveRemoverApenasRotinaDoProprioUsuario` |
| CT-16 | Validar formulário de rotina (nome, exercício, séries, repetições, carga) | Mensagem de erro adequada ou formulário válido | `rotina.test.js` (6) |

### RF06 a RF08 - Treino e histórico

| ID | Cenário | Resultado esperado | Teste automatizado |
|---|---|---|---|
| CT-17 | Iniciar treino de rotina com 3 séries | 3 séries pendentes, repetições e carga da rotina | `TreinoServiceTest.iniciarDeveCriarUmaSerie...` |
| CT-18 | Iniciar treino em exercício já feito antes | Carga inicial = última carga concluída | `TreinoServiceTest.iniciarDeveSugerirAUltimaCargaUsadaNoExercicio` |
| CT-19 | Iniciar com outro treino aberto | 409 | `TreinoServiceTest.iniciarDeveRecusarQuandoJaHaTreinoEmAndamento` |
| CT-20 | Iniciar com rotina de outro usuário | 404 | `TreinoServiceTest.iniciarDeveRecusarRotinaDeOutroUsuario` |
| CT-21 | Registrar repetições, carga e conclusão | Valores gravados | `TreinoServiceTest.atualizarSerieDeveGravar...` |
| CT-22 | Alterar série de treino finalizado | 409 | `TreinoServiceTest.atualizarSerieDeveRecusarTreinoJaFinalizado` |
| CT-23 | Finalizar sem nenhuma série concluída | 400 e treino continua aberto | `TreinoServiceTest.finalizarDeveExigirAoMenosUmaSerieConcluida` |
| CT-24 | Finalizar com série concluída | Data de término registrada | `TreinoServiceTest.finalizarDeveRegistrarADataQuandoHaSerieConcluida` |
| CT-25 | Finalizar treino já finalizado | 409 | `TreinoServiceTest.finalizarDeveRecusarTreinoJaFinalizado` |
| CT-26 | Histórico | Conta séries concluídas e total; rotina excluída aparece como "Rotina removida" | `TreinoServiceTest.historicoDeve...` |
| CT-27 | Tela de treino sem treino aberto | Lista as rotinas para iniciar | `Treino.test.jsx` |
| CT-28 | Marcar série como concluída na tela | PUT enviado à API e contador atualizado | `Treino.test.jsx` |
| CT-29 | Finalizar sem séries concluídas na tela | Mensagem da API exibida | `Treino.test.jsx` |
| CT-30 | Agrupar séries, contar concluídas, formatar data e duração | Valores corretos | `treino.test.js` (7) |

## 4. Casos que dependem do banco e da API reais (manuais)

| ID | Cenário | Passos | Resultado esperado |
|---|---|---|---|
| CM-01 | Rota protegida sem token | `GET /rotinas` sem cabeçalho | 401 |
| CM-02 | Token inválido | `GET /rotinas` com `Authorization: Bearer abc` | 401 |
| CM-03 | Isolamento entre usuários | Usuário A cria rotina; usuário B consulta `/rotinas/{id}` de A | 404 |
| CM-04 | Validação de entrada | `POST /auth/register` com e-mail inválido e senha de 3 caracteres | 400 com mensagem por campo |
| CM-05 | Esquema do banco x entidades | Subir a API com `ddl-auto=validate` | Sobe sem erro de esquema |
| CM-06 | Exclusão de rotina com histórico | Finalizar treino, excluir a rotina, abrir Histórico | Treino permanece como "Rotina removida" |
| CM-07 | CORS | Front em `localhost:5173` chamando a API | Sem erro de CORS |

## 5. Roteiro de aceitação manual (ponta a ponta)

1. Subir banco, API e front conforme o README.
2. Criar conta; sair; entrar novamente.
3. Em Rotinas, criar "Treino A" com 3 exercícios; editar o nome; conferir a lista.
4. Em Treino, iniciar o "Treino A"; alterar carga e repetições; marcar séries; tentar finalizar sem marcar nenhuma (deve recusar); marcar e finalizar.
5. Em Histórico, abrir o treino e conferir os valores.
6. Iniciar o mesmo treino de novo e conferir que a carga sugerida é a última usada.
7. Executar CM-01 a CM-07.

## 6. Resultados

Os resultados de cada execução, os defeitos identificados e as correções ficam em `docs/EvidenciasDeTestes.md`.
