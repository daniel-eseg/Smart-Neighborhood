# Documentação dos Testes Unitários (seções 4 e 6.5)

## Ferramentas
- **JUnit 5 (Jupiter):** framework de testes (`@Test`, `@DisplayName`, `@BeforeEach`)
- **Mockito:** simula as dependências (`@Mock`, `when`, `verify`, `ArgumentCaptor`) em modo *strict stubs*, que acusa simulações não usadas
- **AssertJ:** asserções legíveis (`assertThat`, `assertThatThrownBy`)
- **Spring Test (`MockRestServiceServer`):** simula as respostas HTTP do `usuarios-service` no teste do cliente REST

Todos vêm do `spring-boot-starter-test`, então não é preciso instalar nada além do Maven.

## Isolamento das dependências (seção 4.3)
| Dependência real | Como foi isolada nos testes |
|---|---|
| Banco de dados (repositórios JPA) | `@Mock UsuarioRepository / OcorrenciaRepository / ReservaRepository / EspacoRepository` |
| `usuarios-service` (outro microsserviço) | `@Mock UsuarioClient`: a resposta é simulada (usuário válido, `UsuarioNaoEncontradoException`, `ServicoIndisponivelException`) |
| Respostas HTTP do `usuarios-service` | `MockRestServiceServer` devolve 200, 404 ou 500 sem abrir nenhuma porta |
| Data/hora atual | `Clock.fixed(2026-11-12T12:00Z)` injetado nos serviços, o que torna os testes de "reserva no passado" e de datas repetíveis |

Nenhum teste sobe o Spring, abre conexão com banco ou depende de outro serviço rodando. Cada teste cria seus próprios objetos em `@BeforeEach`, então os testes são **independentes entre si** e podem rodar em qualquer ordem.

## Como executar
```bash
# todos os serviços (na pasta raiz)
mvn test

# um serviço específico
cd reservas-service
mvn test

# um teste específico
mvn test -Dtest=ReservaServiceTest#criar_comHorarioSobreposto_deveLancarConflito
```
No Windows, `scripts\rodar-testes.bat` executa tudo e salva a saída em `evidencias\testes-unitarios-saida.txt` e os relatórios do Surefire em `evidencias\surefire\`.

## Tabela de testes (30 casos de teste)

### usuarios-service: `UsuarioServiceTest` (7 testes)
| # | Microsserviço | Funcionalidade | Cenário testado | Resultado esperado | Método |
|---|---|---|---|---|---|
| 1 | Usuários | Cadastrar usuário | Dados válidos, e-mail com maiúsculas/espaços | Usuário salvo **ativo**, e-mail normalizado (`maria@email.com`), data de criação preenchida | `criar_comDadosValidos_deveSalvarUsuarioAtivo` |
| 2 | Usuários | Cadastrar usuário | E-mail já cadastrado | `ConflitoException` (409), nada é salvo | `criar_comEmailJaCadastrado_deveLancarConflito` |
| 3 | Usuários | Cadastrar usuário | Morador sem endereço | `RegraNegocioException` (422), nada é salvo | `criar_moradorSemEndereco_deveLancarRegraNegocio` |
| 4 | Usuários | Consultar usuário | ID inexistente | `NaoEncontradoException` (404) "Usuario 99 nao encontrado" | `buscarPorId_inexistente_deveLancarNaoEncontrado` |
| 5 | Usuários | Atualizar usuário | Usar o e-mail de outro usuário | `ConflitoException` (409), e-mail original mantido | `atualizar_comEmailDeOutroUsuario_deveLancarConflito` |
| 6 | Usuários | Desativar usuário | Último administrador ativo | `RegraNegocioException` (422), admin continua ativo | `desativar_ultimoAdministradorAtivo_deveSerRejeitado` |
| 7 | Usuários | Desativar usuário | Morador ativo | Usuário salvo com `ativo = false` (exclusão lógica) | `desativar_morador_deveMarcarComoInativo` |

### ocorrencias-service: `OcorrenciaServiceTest` (9 testes)
| # | Microsserviço | Funcionalidade | Cenário testado | Resultado esperado | Método |
|---|---|---|---|---|---|
| 8 | Ocorrências | Registrar ocorrência | Morador válido (usuarios-service simulado) | Ocorrência criada com status **ABERTA**, descrição sem espaços extras | `registrar_comMoradorValido_deveCriarComStatusAberta` |
| 9 | Ocorrências | Registrar ocorrência | Usuário é ADMIN | `AcessoNegadoException` (403), nada é salvo | `registrar_comUsuarioAdmin_deveLancarAcessoNegado` |
| 10 | Ocorrências | Registrar ocorrência | Morador não existe no usuarios-service | `UsuarioNaoEncontradoException` (422), nada é salvo | `registrar_quandoMoradorNaoExiste_deveRejeitar` |
| 11 | Ocorrências | Registrar ocorrência | usuarios-service fora do ar | `ServicoIndisponivelException` (503), nada é salvo | `registrar_quandoUsuariosServiceIndisponivel_deveLancarServicoIndisponivel` |
| 12 | Ocorrências | Alterar status | Admin muda ABERTA → EM_ANALISE | Status EM_ANALISE, admin e data de atualização registrados | `atualizarStatus_porAdmin_deveAvancarStatus` |
| 13 | Ocorrências | Alterar status | Ocorrência já RESOLVIDA | `RegraNegocioException` (422), nada é salvo | `atualizarStatus_deOcorrenciaResolvida_deveSerRejeitado` |
| 14 | Ocorrências | Alterar status | Retroceder EM_EXECUCAO → ABERTA | `RegraNegocioException` (422) "EM_EXECUCAO -> ABERTA", status mantido | `atualizarStatus_retrocedendo_deveSerRejeitado` |
| 15 | Ocorrências | Alterar status | Morador tentando alterar | `AcessoNegadoException` (403), nada é salvo | `atualizarStatus_porMorador_deveLancarAcessoNegado` |
| 16 | Ocorrências | Excluir ocorrência | Ocorrência de outro morador | `AcessoNegadoException` (403), nada é excluído | `excluir_ocorrenciaDeOutroMorador_deveSerRejeitado` |

### reservas-service: `ReservaServiceTest` (11 testes) e `UsuarioRestClientTest` (3 testes)
| # | Microsserviço | Funcionalidade | Cenário testado | Resultado esperado | Método |
|---|---|---|---|---|---|
| 17 | Reservas | Criar reserva | Horário livre | Reserva **CONFIRMADA** para o Salão de Festas | `criar_comHorarioLivre_deveConfirmarReserva` |
| 18 | Reservas | Criar reserva | Sobreposição com reserva confirmada (18h–22h × 20h–23h) | `ConflitoException` (409), nada é salvo | `criar_comHorarioSobreposto_deveLancarConflito` |
| 19 | Reservas | Criar reserva | Horário encostado (14h–18h e 18h–22h) | Reserva permitida (não é conflito) | `criar_comHorarioAdjacente_devePermitir` |
| 20 | Reservas | Criar reserva | Término antes do início | `RegraNegocioException` (422), **sem chamar** o usuarios-service | `criar_comFimAntesDoInicio_deveSerRejeitada` |
| 21 | Reservas | Criar reserva | Data no passado | `RegraNegocioException` (422) | `criar_noPassado_deveSerRejeitada` |
| 22 | Reservas | Criar reserva | Duração de 9 h (máx. 8 h) | `RegraNegocioException` (422) "8 horas" | `criar_comDuracaoAcimaDoLimite_deveSerRejeitada` |
| 23 | Reservas | Criar reserva | Espaço inexistente | `NaoEncontradoException` (404), sem chamar o usuarios-service | `criar_paraEspacoInexistente_deveLancarNaoEncontrado` |
| 24 | Reservas | Criar reserva | Usuário ADMIN tentando reservar | `AcessoNegadoException` (403) | `criar_porAdmin_deveLancarAcessoNegado` |
| 25 | Reservas | Cancelar reserva | Morador que fez a reserva | Status **CANCELADA**, data de cancelamento registrada | `cancelar_peloProprioMorador_deveMudarStatusParaCancelada` |
| 26 | Reservas | Cancelar reserva | Outro morador | `AcessoNegadoException` (403), reserva continua CONFIRMADA | `cancelar_porOutroMorador_deveLancarAcessoNegado` |
| 27 | Reservas | Cancelar reserva | Reserva já cancelada | `RegraNegocioException` (422) | `cancelar_reservaJaCancelada_deveSerRejeitada` |
| 28 | Reservas | Comunicação com usuarios-service | Resposta 200 com JSON do usuário | `UsuarioResumo` convertido (nome, tipo MORADOR, ativo) | `buscarUsuario_quandoExiste_deveRetornarDados` |
| 29 | Reservas | Comunicação com usuarios-service | Resposta 404 | `UsuarioNaoEncontradoException` | `buscarUsuario_quandoRetorna404_deveLancarUsuarioNaoEncontrado` |
| 30 | Reservas | Comunicação com usuarios-service | Resposta 500 | `ServicoIndisponivelException` | `buscarUsuario_quandoServicoFalha_deveLancarServicoIndisponivel` |

**Resumo:** usuarios 7 · ocorrencias 9 · reservas 14 → **30 testes**. O mínimo exigido é 12, com pelo menos 4 por serviço. Os testes cobrem casos de sucesso, validação, regras de negócio, permissões e falhas de comunicação.

## Resultado da execução
Depois de rodar `scripts\rodar-testes.bat` (ou `mvn test`), o resultado fica em:
- `evidencias/testes-unitarios-saida.txt`: saída completa do Maven. Ao final de cada módulo aparece `Tests run: N, Failures: 0, Errors: 0, Skipped: 0` e `BUILD SUCCESS`
- `evidencias/surefire/<servico>/*.txt` e `*.xml`: relatório do Surefire com cada teste e seu resultado (passou/falhou)

Resultado esperado: `usuarios-service` 7 testes, `ocorrencias-service` 9 testes, `reservas-service` 14 testes, **0 falhas**.
