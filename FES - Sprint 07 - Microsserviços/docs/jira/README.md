# Gerenciamento da Sprint 07 no Jira (Parte VI)

O arquivo [`sprint07-tarefas-jira.csv`](sprint07-tarefas-jira.csv) contém **24 tarefas** que cobrem todos os itens da seção 7.1 do enunciado. Cada tarefa tem título, descrição, **critérios de conclusão**, responsável sugerido, prioridade e rótulos (`sprint-07`, nome do serviço, `testes`, `documentacao`…).

| Área (seção 7.1) | Tarefas | Responsável |
|---|---|---|
| Definição dos microsserviços, diagrama, justificativas | 3 | Leonardo |
| usuarios-service (projeto, persistência, endpoints, testes) | 4 | Brunno |
| ocorrencias-service (projeto + persistência, endpoints, testes) | 3 | Daniel |
| reservas-service (projeto + persistência, endpoints/conflito, testes) | 3 | Cauã |
| Comunicação entre serviços + testes do cliente REST | 3 | Rodrigo |
| Identificação das funcionalidades testadas / execução dos testes | 2 | Leonardo / Cauã |
| Testes de API e integração, coleção Postman | 2 | Rodrigo |
| Documentação das APIs, dos testes, README e revisão final | 4 | Brunno, Daniel, Rodrigo, Leonardo |

## Como importar
1. No Jira, abra o projeto da equipe (o mesmo das Sprints anteriores).
2. **Configurações do projeto → Importar** (ou *Filtros → Importar issues de CSV*, em *System → External System Import → CSV*).
3. Selecione `sprint07-tarefas-jira.csv` (codificação UTF-8, separador vírgula).
4. Faça o mapeamento das colunas:
   - `Summary` → Resumo
   - `Issue Type` → Tipo de item
   - `Description` → Descrição
   - `Assignee` → Responsável (associe cada nome ao usuário do Jira de cada integrante)
   - as três colunas `Labels` → Rótulos
   - `Priority` → Prioridade
   - `Sprint` → Sprint (ou mova as tarefas para a Sprint 07 depois da importação)
5. Todas as tarefas entram em **To Do**.

## Uso durante a Sprint (o enunciado exige que o Jira seja usado durante o desenvolvimento)
- Ao começar uma tarefa, mova-a para **In Progress**. Ao cumprir os critérios de conclusão, mova para **Done**.
- Use a **chave da tarefa nas mensagens de commit** para que o Jira faça o vínculo com o Git (seção 7.3). Exemplos, trocando `SN-4` pela chave real gerada:
  ```
  SN-4  Cria projeto usuarios-service com Spring Boot e H2
  SN-6  Implementa endpoints REST de usuarios
  SN-7  Adiciona testes unitarios do UsuarioService
  SN-12 Implementa regra de conflito de reservas
  SN-14 Implementa comunicacao REST reservas -> usuarios
  SN-19 Adiciona evidencias dos testes de API
  ```
- Ao fechar cada tarefa, cole na descrição ou nos comentários o link do arquivo, commit ou PR correspondente (ex.: link para `docs/api.md` no repositório).

## Commits sugeridos por pasta
Para o histórico do Git refletir a divisão de trabalho, cada integrante pode commitar a parte que lhe cabe:

| Integrante | Arquivos/pastas |
|---|---|
| Leonardo | `docs/arquitetura.md`, `docs/diagramas/`, `docs/jira/` |
| Brunno | `usuarios-service/`, `docs/api.md` |
| Daniel | `ocorrencias-service/` (exceto `client/`), `docs/testes-unitarios.md` |
| Cauã | `reservas-service/` (exceto `client/`), `evidencias/testes-unitarios-saida.txt`, `evidencias/surefire/` |
| Rodrigo | `*/client/`, `*/config/UsuariosClientConfig.java`, `UsuarioRestClientTest`, `scripts/`, `postman/`, `evidencias/testes-api.txt`, `README.md`, `pom.xml` raiz |
