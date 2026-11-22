# Documentação das APIs REST (seção 6.4)

Todos os serviços recebem e devolvem **JSON** (`Content-Type: application/json`). Datas usam o formato ISO-8601 (`2026-12-20T18:00:00`).

| Serviço | URL base | Banco | Saúde |
|---|---|---|---|
| usuarios-service | `http://localhost:8081` | `usuarios-service/data/usuarios-db` (H2) | `GET /actuator/health` |
| ocorrencias-service | `http://localhost:8082` | `ocorrencias-service/data/ocorrencias-db` (H2) | `GET /actuator/health` |
| reservas-service | `http://localhost:8083` | `reservas-service/data/reservas-db` (H2) | `GET /actuator/health` |

### Formato padrão de erro (todos os serviços)
```json
{
  "timestamp": "2026-11-12T19:40:12.345",
  "status": 409,
  "erro": "Conflict",
  "mensagem": "O espaco Salao de Festas ja possui reserva confirmada entre 2026-12-20T20:00 e 2026-12-20T23:00",
  "caminho": "/reservas",
  "detalhes": []
}
```
Em erros de validação (400), `detalhes` lista os campos, por exemplo `["email: email invalido", "nome: nome e obrigatorio"]`.

### Códigos HTTP utilizados
| Código | Quando |
|---|---|
| 200 OK | Consulta ou alteração bem-sucedida |
| 201 Created | Recurso criado (com cabeçalho `Location`) |
| 204 No Content | Desativação/exclusão bem-sucedida |
| 400 Bad Request | JSON malformado, campo obrigatório ausente, formato inválido, parâmetro com tipo errado |
| 403 Forbidden | Usuário sem permissão (ex.: morador alterando status, admin reservando, outro morador cancelando) |
| 404 Not Found | Recurso inexistente neste serviço |
| 409 Conflict | Conflito com o estado atual (e-mail duplicado, horário já reservado) |
| 422 Unprocessable Entity | Regra de negócio violada (status retrocedendo, reserva no passado, usuário inexistente no usuarios-service) |
| 503 Service Unavailable | Falha de comunicação com outro microsserviço |

Dados iniciais criados automaticamente na primeira execução:
- **Usuários:** `1` Administrador do Bairro (ADMIN), `2` Carlos Shine (MORADOR), `3` Alex Aquele (MORADOR)
- **Espaços:** `1` Salao de Festas, `2` Quadra Esportiva, `3` Churrasqueira, `4` Sala de Reunioes

---

## 1. usuarios-service (porta 8081)

| Método | Endpoint | Finalidade | Parâmetros / corpo | Códigos |
|---|---|---|---|---|
| GET | `/usuarios` | Listar usuários | Query opcional `tipo=MORADOR\|ADMIN\|MODERADOR` | 200, 400 |
| GET | `/usuarios/{id}` | Consultar um usuário (**usado pelos outros serviços**) | `id` no caminho | 200, 404 |
| POST | `/usuarios` | Cadastrar usuário | Corpo `UsuarioRequest` | 201, 400, 409, 422 |
| PUT | `/usuarios/{id}` | Atualizar usuário | Corpo `UsuarioRequest` | 200, 400, 404, 409, 422 |
| DELETE | `/usuarios/{id}` | Desativar usuário (exclusão lógica) | `id` no caminho | 204, 404, 422 |

**UsuarioRequest**
| Campo | Tipo | Regra |
|---|---|---|
| `nome` | string | obrigatório, até 100 caracteres |
| `email` | string | obrigatório, formato de e-mail, **único** (409 se repetido) |
| `cpf` | string | opcional, formato `000.000.000-00` |
| `endereco` | string | **obrigatório para MORADOR** (422) |
| `tipo` | enum | `MORADOR`, `ADMIN` ou `MODERADOR` |

Regras extras: não é permitido desativar nem rebaixar o **último administrador ativo** (422), e desativar um usuário já desativado retorna 422.

**Exemplo: POST /usuarios**
```http
POST http://localhost:8081/usuarios
Content-Type: application/json

{"nome":"Maria Souza","email":"maria@email.com","cpf":"333.333.333-33","endereco":"Rua das Palmeiras, 7","tipo":"MORADOR"}
```
Resposta `201 Created` (`Location: http://localhost:8081/usuarios/4`):
```json
{"id":4,"nome":"Maria Souza","email":"maria@email.com","cpf":"333.333.333-33","endereco":"Rua das Palmeiras, 7","tipo":"MORADOR","ativo":true,"criadoEm":"2026-11-12T19:40:12.345"}
```

**Exemplo: GET /usuarios/2** → `200 OK`
```json
{"id":2,"nome":"Carlos Shine","email":"carlos@email.com","cpf":"111.111.111-11","endereco":"Rua das Flores, 10","tipo":"MORADOR","ativo":true,"criadoEm":"2026-11-12T19:30:00.000"}
```

---

## 2. ocorrencias-service (porta 8082)

| Método | Endpoint | Finalidade | Parâmetros / corpo | Códigos |
|---|---|---|---|---|
| GET | `/ocorrencias` | Listar ocorrências (mais recentes primeiro) | Query opcional `moradorId` ou `status` | 200, 400 |
| GET | `/ocorrencias/{id}` | Consultar uma ocorrência | `id` | 200, 404 |
| POST | `/ocorrencias` | Registrar ocorrência (**consulta usuarios-service**) | Corpo `OcorrenciaRequest` | 201, 400, 403, 422, 503 |
| PUT | `/ocorrencias/{id}/status` | Admin altera o status (**consulta usuarios-service**) | Corpo `{status, adminId}` | 200, 400, 403, 404, 422, 503 |
| DELETE | `/ocorrencias/{id}?moradorId=` | Morador retira ocorrência ainda ABERTA | `id` e query `moradorId` obrigatória | 204, 400, 403, 404, 422 |

**OcorrenciaRequest:** `descricao` (obrigatória, 5 a 500 caracteres), `foto` (opcional), `localizacao` (opcional), `moradorId` (obrigatório).

**Fluxo de status:** `ABERTA → EM_ANALISE → EM_EXECUCAO → RESOLVIDA`. Só avança (pular etapas é permitido, voltar não), e `RESOLVIDA` é final. Apenas ADMIN ativo pode alterar (403).

**Exemplo: POST /ocorrencias**
```http
POST http://localhost:8082/ocorrencias
Content-Type: application/json

{"descricao":"Vazamento de agua na rua","foto":"vazamento.jpg","localizacao":"Rua das Flores, 10","moradorId":2}
```
Resposta `201 Created`:
```json
{"id":1,"descricao":"Vazamento de agua na rua","foto":"vazamento.jpg","localizacao":"Rua das Flores, 10","status":"ABERTA","moradorId":2,"atualizadoPorAdminId":null,"criadaEm":"2026-11-12T19:41:00.123","atualizadaEm":null}
```

**Exemplo: PUT /ocorrencias/1/status**
```json
{"status":"EM_ANALISE","adminId":1}
```
Resposta `200 OK`: a ocorrência com `"status":"EM_ANALISE"`, `"atualizadoPorAdminId":1` e `atualizadaEm` preenchido.
Com `adminId: 2` (morador), a resposta é `403`. Tentar voltar para `ABERTA` retorna `422`, com a mensagem `Transicao de status invalida: EM_ANALISE -> ABERTA`.

---

## 3. reservas-service (porta 8083)

| Método | Endpoint | Finalidade | Parâmetros / corpo | Códigos |
|---|---|---|---|---|
| GET | `/espacos` | Listar espaços disponíveis | – | 200 |
| GET | `/reservas` | Agenda de reservas (ordenada por início) | Query opcional `espacoId` ou `moradorId` | 200, 400 |
| GET | `/reservas/{id}` | Consultar uma reserva | `id` | 200, 404 |
| POST | `/reservas` | Reservar espaço (**consulta usuarios-service**) | Corpo `ReservaRequest` | 201, 400, 403, 404, 409, 422, 503 |
| PUT | `/reservas/{id}/cancelamento` | Cancelar reserva | Corpo `{moradorId}` | 200, 400, 403, 404, 422 |

**ReservaRequest:** `espacoId`, `moradorId`, `inicio`, `fim` (todos obrigatórios).

**Regras:**
- `fim` deve ser posterior a `inicio` (422).
- Não é possível reservar no passado (422).
- A duração máxima é de 8 h (422).
- O espaço precisa existir (404).
- Só MORADOR ativo pode reservar (403/422).
- **Não pode haver sobreposição** com outra reserva CONFIRMADA do mesmo espaço (409). Horários encostados (ex.: 14h–18h e 18h–22h) são permitidos.
- Para cancelar: apenas o morador que fez a reserva (403), a reserva não pode estar cancelada (422) e não pode ter começado (422).

**Exemplo: POST /reservas**
```http
POST http://localhost:8083/reservas
Content-Type: application/json

{"espacoId":1,"moradorId":2,"inicio":"2026-12-20T18:00:00","fim":"2026-12-20T22:00:00"}
```
Resposta `201 Created`:
```json
{"id":1,"espacoId":1,"espacoNome":"Salao de Festas","moradorId":2,"inicio":"2026-12-20T18:00:00","fim":"2026-12-20T22:00:00","status":"CONFIRMADA","criadaEm":"2026-11-12T19:42:00.456","canceladaEm":null}
```

**Exemplo: PUT /reservas/1/cancelamento**
```json
{"moradorId":2}
```
Resposta `200 OK`: a reserva com `"status":"CANCELADA"` e `canceladaEm` preenchido.

---

## Comunicação entre microsserviços (seção 3.2)

Há duas operações com comunicação REST implementadas. As duas seguem o mesmo padrão.

| Item | Operação 1: criar reserva | Operação 2: registrar ocorrência / alterar status |
|---|---|---|
| **Quem inicia** | `reservas-service` (`ReservaService.criar` → `UsuarioRestClient`) | `ocorrencias-service` (`OcorrenciaService.registrar` / `atualizarStatus` → `UsuarioRestClient`) |
| **Quem recebe** | `usuarios-service` | `usuarios-service` |
| **Endpoint** | `GET http://localhost:8081/usuarios/{moradorId}` | `GET http://localhost:8081/usuarios/{moradorId ou adminId}` |
| **Dados enviados** | O ID do usuário no caminho (sem corpo) | O ID do usuário no caminho (sem corpo) |
| **Resposta recebida** | JSON do usuário. São usados `id`, `nome`, `tipo` e `ativo` (demais campos ignorados) | Idem |
| **Finalidade** | Garantir que só um MORADOR com conta ativa reserve (RU-04, RU-10) | Garantir que só MORADOR registre e só ADMIN altere o status (RS-03, RS-09) |

**Tratamento de falhas** (classe `client/UsuarioRestClient`, igual nos dois serviços):

| Situação na chamada | Tratamento | Resposta ao cliente |
|---|---|---|
| `usuarios-service` responde 200 | Converte o JSON em `UsuarioResumo` e aplica as regras | segue o fluxo |
| Responde **404** | `UsuarioNaoEncontradoException` | **422** "Usuario 999 nao encontrado no usuarios-service" |
| Responde outro erro HTTP (500…) | `ServicoIndisponivelException` | **503** "usuarios-service respondeu com erro HTTP 500" |
| Conexão recusada ou **timeout de 3 s** | `ServicoIndisponivelException` | **503** "Nao foi possivel conectar ao usuarios-service…" |
| Resposta vazia | `ServicoIndisponivelException` | **503** |

Em todos os casos de falha **nada é gravado** (a validação acontece antes do `save`). Consultas que não dependem de outro serviço (`GET /espacos`, `GET /reservas`, `GET /ocorrencias`) continuam funcionando mesmo com o `usuarios-service` fora do ar.

Configuração (`application.properties` de ocorrências e reservas):
```properties
servicos.usuarios.url=${USUARIOS_SERVICE_URL:http://localhost:8081}
servicos.usuarios.timeout-ms=3000
```
