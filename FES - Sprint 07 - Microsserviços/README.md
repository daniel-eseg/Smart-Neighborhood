# Smart Neighborhood: Sprint 07 (Microsserviços)

Plataforma de gestão de comunidades de bairro, agora com o backend dividido em microsserviços. Nesta Sprint foram implementados **3 microsserviços independentes** em Java 17+/Spring Boot, cada um com sua API REST, seu banco H2 e seus testes unitários (JUnit 5 + Mockito).

| Microsserviço | Porta | Responsabilidade | Testes unitários |
|---|---|---|---|
| `usuarios-service` | **8081** | Moradores, administradores, perfis | 7 |
| `ocorrencias-service` | **8082** | Chamados e fluxo de status (consulta `usuarios-service`) | 9 |
| `reservas-service` | **8083** | Espaços comuns, agenda e conflitos (consulta `usuarios-service`) | 14 |

📐 Arquitetura completa (11 serviços, diagrama e justificativas): [docs/arquitetura.md](docs/arquitetura.md)
🔌 Endpoints e comunicação entre serviços: [docs/api.md](docs/api.md)
🧪 Tabela dos testes unitários: [docs/testes-unitarios.md](docs/testes-unitarios.md)
📋 Planejamento no Jira: [docs/jira/](docs/jira/)

---

## Estrutura do repositório
```
├── README.md
├── pom.xml                      # agregador: roda "mvn test" nos 3 serviços de uma vez
├── usuarios-service/            # aplicação Spring Boot independente
│   ├── pom.xml
│   └── src/main/java/br/com/smartneighborhood/usuarios/
│       ├── controller/          # endpoints REST
│       ├── service/             # regras de negócio
│       ├── repository/          # acesso ao banco (Spring Data JPA)
│       ├── model/               # entidades
│       ├── dto/                 # objetos de entrada/saída (JSON)
│       ├── exception/           # exceções + tratamento global -> códigos HTTP
│       └── config/              # dados iniciais
│   └── src/test/java/...        # testes unitários
├── ocorrencias-service/         # mesma organização + client/ (chamada REST ao usuarios-service)
├── reservas-service/            # mesma organização + client/
├── docs/                        # arquitetura, APIs, testes, diagrama, Jira
├── postman/                     # coleção com todas as requisições
├── scripts/                     # iniciar serviços, rodar testes, testar APIs
└── evidencias/                  # saídas geradas pelos scripts
```

---

## 1. Preparar o ambiente
| Requisito | Versão | Verificar |
|---|---|---|
| JDK | **17 ou 21** (recomendado 21) | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| curl | já vem no Windows 10/11, Linux e macOS | `curl --version` |
| Postman ou Insomnia | opcional | – |

> Com o **IntelliJ IDEA** não é preciso instalar o Maven: abra a pasta raiz (o `pom.xml` agregador importa os 3 módulos). Use a aba *Maven* para rodar `test`, ou o botão ▶ na classe `*Application` de cada serviço.

Na primeira execução o Maven baixa as dependências (Spring Boot 3.5, H2, JUnit 5, Mockito). É preciso estar conectado à internet.

## 2. Dependências e persistência
- Não é necessário instalar nenhum banco. Cada serviço usa o **H2 em modo arquivo**, criado automaticamente em `<servico>/data/` na primeira execução:
  - `usuarios-service/data/usuarios-db.mv.db`
  - `ocorrencias-service/data/ocorrencias-db.mv.db`
  - `reservas-service/data/reservas-db.mv.db`
- Cada serviço só acessa o próprio banco (*database per service*). As tabelas são criadas pelo Hibernate (`ddl-auto=update`).
- **Dados iniciais** (inseridos automaticamente se o banco estiver vazio):
  - Usuários: `1` Administrador do Bairro (ADMIN), `2` Carlos Shine (MORADOR), `3` Alex Aquele (MORADOR)
  - Espaços: `1` Salao de Festas, `2` Quadra Esportiva, `3` Churrasqueira, `4` Sala de Reunioes
- Para ver as tabelas: abra `http://localhost:808X/h2-console`, com JDBC URL `jdbc:h2:file:./data/<servico>-db`, usuário `sa` e senha em branco.
- Para **zerar os dados**, pare o serviço e apague a pasta `data/` dele.
- Configurações opcionais (variáveis de ambiente):
  - `PORT`: muda a porta do serviço
  - `USUARIOS_SERVICE_URL`: endereço do usuarios-service usado por ocorrências e reservas (padrão `http://localhost:8081`)

## 3. Inicializar cada microsserviço
Cada serviço é iniciado **separadamente**, em um terminal próprio:

```bash
# Terminal 1
cd usuarios-service
mvn spring-boot:run

# Terminal 2
cd ocorrencias-service
mvn spring-boot:run

# Terminal 3
cd reservas-service
mvn spring-boot:run
```
Atalho no Windows: `scripts\iniciar-servicos.bat` abre as 3 janelas e grava os logs em `evidencias\inicializacao-*.log`.
No Linux/macOS: `scripts/iniciar-servicos.sh` (para parar: `scripts/parar-servicos.sh`).

O serviço está pronto quando aparecer `Started UsuariosServiceApplication` (ou `Ocorrencias…`, `Reservas…`). Para conferir:
```bash
curl http://localhost:8081/actuator/health   # {"status":"UP"}
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
```
Também é possível gerar um `.jar` e rodar sem Maven: `mvn package` e depois `java -jar target/usuarios-service-1.0.0.jar`.

> O `usuarios-service` pode rodar sozinho. Ocorrências e reservas também sobem sozinhos, mas as operações que validam usuário respondem **503** enquanto o `usuarios-service` estiver parado.

## 4. Portas utilizadas
| Serviço | Porta | URL base | H2 Console |
|---|---|---|---|
| usuarios-service | 8081 | http://localhost:8081 | http://localhost:8081/h2-console |
| ocorrencias-service | 8082 | http://localhost:8082 | http://localhost:8082/h2-console |
| reservas-service | 8083 | http://localhost:8083 | http://localhost:8083/h2-console |

## 5. Principais requisições REST
> No **PowerShell**, use `curl.exe` (e não `curl`) e prefira o script `scripts\testar-apis.bat` ou o Postman, porque as aspas do JSON se comportam diferente. Os exemplos abaixo funcionam no Git Bash, Linux e macOS.

```bash
# Consultar usuários
curl http://localhost:8081/usuarios

# Cadastrar morador
curl -X POST http://localhost:8081/usuarios -H "Content-Type: application/json" \
  -d '{"nome":"Maria Souza","email":"maria@email.com","cpf":"333.333.333-33","endereco":"Rua das Palmeiras, 7","tipo":"MORADOR"}'

# Listar espaços
curl http://localhost:8083/espacos

# Reservar (reservas-service consulta o usuarios-service)
curl -X POST http://localhost:8083/reservas -H "Content-Type: application/json" \
  -d '{"espacoId":1,"moradorId":2,"inicio":"2026-12-20T18:00:00","fim":"2026-12-20T22:00:00"}'

# Cancelar reserva
curl -X PUT http://localhost:8083/reservas/1/cancelamento -H "Content-Type: application/json" -d '{"moradorId":2}'

# Registrar ocorrência (ocorrencias-service consulta o usuarios-service)
curl -X POST http://localhost:8082/ocorrencias -H "Content-Type: application/json" \
  -d '{"descricao":"Vazamento de agua na rua","localizacao":"Rua das Flores, 10","moradorId":2}'

# Admin altera status
curl -X PUT http://localhost:8082/ocorrencias/1/status -H "Content-Type: application/json" -d '{"status":"EM_ANALISE","adminId":1}'
```
A lista completa, com corpos, respostas e códigos HTTP, está em [docs/api.md](docs/api.md). A coleção do Postman está em [postman/](postman/): importe o arquivo e execute as pastas na ordem.

## 6. Reproduzir a comunicação entre os serviços
1. Suba os 3 serviços (passo 3).
2. Crie uma reserva para o morador 2: o `reservas-service` faz `GET http://localhost:8081/usuarios/2` antes de gravar. Resposta: **201**.
3. Crie uma reserva para o usuário 999: o `usuarios-service` responde 404 e o `reservas-service` devolve **422** "Usuario 999 nao encontrado no usuarios-service".
4. Crie uma reserva com `moradorId` 1 (ADMIN): **403**.
5. **Pare o `usuarios-service`** (Ctrl+C ou feche a janela) e tente reservar de novo: **503** "Nao foi possivel conectar ao usuarios-service". `GET /espacos` continua respondendo 200, o que mostra que os serviços são independentes.

O mesmo vale para `POST /ocorrencias` e `PUT /ocorrencias/{id}/status`.

**Tudo isso de forma automática:** `scripts\testar-apis.bat` (Windows) ou `scripts/testar-apis.sh` executa cerca de 25 requisições, incluindo consulta, cadastro, alteração, comunicação entre serviços, erros 400/403/404/409/422 e falha 503. A saída (comando + resposta completa com status HTTP) fica em `evidencias/testes-api.txt`.

## 7. Executar os testes unitários
```bash
# na pasta raiz: testa os 3 serviços
mvn test

# ou só um serviço
cd ocorrencias-service
mvn test
```
Windows: `scripts\rodar-testes.bat` salva a saída em `evidencias\testes-unitarios-saida.txt` e os relatórios em `evidencias\surefire\`.

Resultado esperado: **30 testes, 0 falhas** (usuarios 7, ocorrencias 9, reservas 14). Os testes não precisam de banco nem de outros serviços rodando: as dependências são simuladas com Mockito e `MockRestServiceServer`. Detalhes em [docs/testes-unitarios.md](docs/testes-unitarios.md).

---

## Tecnologias
Java 17+ · Spring Boot 3.5 (Web, Data JPA, Validation, Actuator) · RestClient · H2 Database · Maven · JUnit 5 · Mockito · AssertJ

## Equipe
| Integrante | RA | Responsabilidade principal na Sprint 07 |
|---|---|---|
| Leonardo Gabriel Apaza Choque | 41311 | Scrum Master: arquitetura, diagrama, Jira |
| Brunno Alves de Campos | 42762 | usuarios-service e seus testes |
| Daniel Augusto dos Santos Monteiro | 42798 | ocorrencias-service e seus testes |
| Cauã Oliveira Prado | 42826 | reservas-service e seus testes |
| Rodrigo Gomes da Cunha | 42702 | Comunicação entre serviços, testes de API, evidências e README |
