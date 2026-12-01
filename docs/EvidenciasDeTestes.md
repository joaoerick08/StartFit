# Evidências de Testes - FitStart

## 1. Execução dos testes automatizados

| Suíte | Comando | Resultado | Situação |
|---|---|---|---|
| Front-end (Vitest) | `cd frontend && npm test` | 5 arquivos, **23 testes passaram**, 0 falhas (saída completa em `docs/saida-testes-frontend.txt`) | Executado |
| Front-end (build) | `cd frontend && npm run build` | Build concluído sem erros | Executado |
| Back-end (JUnit + Mockito) | `cd backend && mvn test` | 25 testes escritos (24 novos + `HealthControllerTest`) | **Executado** |25 testes passaram, 0 falhas
| Aceitação manual | Roteiro das seções 4 e 5 do `TestCasePlan.md` | - | **Pendente de execução** |

```
 Results:
[INFO] 
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
```

## 2. Defeitos identificados e correções

| # | Defeito ou risco | Como foi identificado | Correção |
|---|---|---|---|
| D-01 | Instalar o Vitest mais recente falhava com `ERESOLVE` (exige Vite mais novo que o `^5` do projeto) | Erro no `npm install` | Fixadas versões compatíveis (`vitest@^2.1.9`); testes passaram |
| D-02 | Com apenas o filtro JWT, requisição sem token receberia **403** em vez de 401 (comportamento padrão do Spring Security sem entry point) | Revisão do código gerado | Adicionado `authenticationEntryPoint` que responde 401; o front trata 401 redirecionando ao login |
| D-03 | Se `JwtAuthFilter` fosse um `@Component`, o Spring Boot o registraria também como filtro global, executando-o duas vezes | Revisão do código gerado | Filtro instanciado dentro da `SecurityConfig`, sem anotação de componente |
| D-04 | Mensagens diferentes para "e-mail inexistente" e "senha errada" permitiriam descobrir e-mails cadastrados | Revisão de segurança | Mesma mensagem e mesmo status (401) nos dois casos; coberto por CT-05 |
| D-05 | Consultas por id sem filtrar o dono permitiriam acessar dados de outros usuários | Revisão de segurança | Todos os repositórios consultam por `id` + `usuarioId`; coberto por CT-13, CT-20 |

## 3. Riscos conhecidos, ainda não corrigidos

| # | Risco | Observação |
|---|---|---|
| R-01 | Segredo JWT com valor padrão no `application.properties` | Aceitável só em desenvolvimento; definir `JWT_SECRET` em produção |
| R-02 | Token guardado em `localStorage` | Exposto a XSS; avaliar cookie `HttpOnly` em evolução futura |
| R-03 | Sem limite de tentativas de login | Avaliar limitação de taxa em evolução futura |
| R-04 | Testes de integração com banco real (Testcontainers) não implementados | Compensado pelos casos manuais CM-01 a CM-07 |
## 4. Execução do roteiro manual (01/12/2026)

Executado no navegador, com a API e o PostgreSQL reais.

| Passo | Resultado esperado | Resultado | Evidência |
|---|---|---|---|
| Acessar rota protegida sem login (CM-01) | Erro 401 | Passou | docs/evidencias/01-erro-401-sem-login.png |
| Tela inicial após login | Tela inicial exibida | Passou | docs/evidencias/02-inicio.png |
| Criar rotina | Rotina aparece na lista | Passou | docs/evidencias/03-rotina.png |
| Iniciar treino e registrar séries | Séries da rotina exibidas e editáveis | Passou | docs/evidencias/04-treino.png |
| Finalizar sem marcar nenhuma série | Sistema recusa e mostra mensagem | Passou | docs/evidencias/05-finalizar-sem-marcar-serie.png |
| Histórico de treinos | Treino finalizado listado com os valores | Passou | docs/evidencias/06-historico.png |

Defeitos encontrados nesta execução: nenhum.
