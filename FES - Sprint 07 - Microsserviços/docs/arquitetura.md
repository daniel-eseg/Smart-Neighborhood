# Smart Neighborhood: Documento de Arquitetura de Microsserviços (Sprint 07)

**Equipe:** Brunno Alves de Campos (42762) · Cauã Oliveira Prado (42826) · Daniel Augusto dos Santos Monteiro (42798) · Leonardo Gabriel Apaza Choque (41311) · Rodrigo Gomes da Cunha (42702)

Na Sprint 04 adotamos uma arquitetura **cliente-servidor** com um único backend. Na Sprint 05 implementamos um protótipo monolítico em console, com usuários, avisos, ocorrências e reservas mantidos em memória. Nesta Sprint, o backend é dividido em **microsserviços organizados por responsabilidade de negócio**. A ideia de cliente-servidor continua valendo: o app e o painel web acessam o backend apenas pela API Gateway.

---

## 1. Diagrama da arquitetura (seção 6.1)

![Arquitetura de microsserviços](diagramas/arquitetura.png)

> Fonte editável: [`diagramas/arquitetura.dot`](diagramas/arquitetura.dot) (Graphviz). Versão vetorial: [`diagramas/arquitetura.svg`](diagramas/arquitetura.svg).
> **Em verde:** os três microsserviços implementados nesta Sprint (`usuarios-service`, `ocorrencias-service`, `reservas-service`), seus bancos e a comunicação REST implementada (linhas grossas). Elementos tracejados estão previstos na arquitetura, mas não foram implementados nesta etapa.

### Componentes do diagrama

| Componente | Papel | Justificativa |
|---|---|---|
| **App Mobile / Painel Web** | Aplicações cliente (RU, Sprint 02: Android/iOS e painel do síndico) | Os dois clientes usam os mesmos serviços |
| **API Gateway** | Ponto único de entrada: roteia `/usuarios`, `/ocorrencias`, `/reservas` etc., valida o JWT e aplica *rate limit* | Os clientes não precisam conhecer o endereço de cada serviço. Segurança e CORS ficam centralizados (Sprint 04: "centraliza a autenticação") |
| **auth-service** | Autenticação centralizada: login, emissão de JWT, tokens temporários (RS-02) | Credenciais e tokens ficam fora dos serviços de negócio. Os demais serviços só confiam no token validado pelo Gateway |
| **Broker de mensagens (RabbitMQ)** | Eventos de domínio assíncronos (`OcorrenciaStatusAlterado`, `ReservaConfirmada`, `AvisoPublicado`…) | Notificações (RS-10) e relatórios (RS-08) não devem atrasar nem derrubar a operação principal |
| **Bancos por serviço** | Cada serviço tem seu próprio banco (padrão *database per service*) | Garante independência e posse clara dos dados (seção 3.3 do enunciado) |
| **Sistemas externos** | Firebase Cloud Messaging (push), servidor SMTP (e-mail), armazenamento de arquivos (fotos e atas) | Integrações necessárias para RU-06, RS-06 e RU-09 |

---

## 2. Identificação dos microsserviços (seção 2.1 / 6.2)

| Microsserviço | Responsabilidade principal | Funcionalidades | Dados sob sua responsabilidade | Principais operações | Dependências / comunicação |
|---|---|---|---|---|---|
| **usuarios-service** ✅ | Cadastro e perfil das pessoas da comunidade | Cadastrar, consultar, atualizar e desativar usuários; perfis MORADOR/ADMIN/MODERADOR (RS-03); validação de conta (RU-10) | `usuarios` (nome, email, CPF, endereço, tipo, ativo) | `GET/POST /usuarios`, `GET/PUT/DELETE /usuarios/{id}` | Não depende de ninguém. É consultado por ocorrências, reservas, comunidades e auth |
| **ocorrencias-service** ✅ | Chamados da comunidade e seu ciclo de vida | Registrar ocorrência com foto/localização (RU-02, RS-06); acompanhar (RU-03); admin avança o status ABERTA → EM_ANALISE → EM_EXECUCAO → RESOLVIDA | `ocorrencias` (descrição, foto, localização, status, moradorId, datas) | `GET/POST /ocorrencias`, `GET/DELETE /ocorrencias/{id}`, `PUT /ocorrencias/{id}/status` | **REST → usuarios-service** (valida morador/admin). Publicaria `OcorrenciaStatusAlterado` no broker |
| **reservas-service** ✅ | Uso dos espaços comuns | Listar espaços; reservar (RU-04); impedir conflitos automaticamente (RS-05); cancelar; agenda | `espacos`, `reservas` (espaço, moradorId, início, fim, status) | `GET /espacos`, `GET/POST /reservas`, `GET /reservas/{id}`, `PUT /reservas/{id}/cancelamento` | **REST → usuarios-service** (valida morador). Publicaria `ReservaConfirmada/Cancelada` |
| auth-service | Autenticação e emissão de tokens | Login por e-mail/telefone, tokens temporários, renovação de JWT (RS-02) | credenciais (hash de senha), tokens de recuperação | `POST /auth/login`, `POST /auth/token-temporario`, `POST /auth/refresh` | REST → usuarios-service (dados e perfil do usuário) |
| comunidades-service | Comunidades de bairro e vínculo de membros | Criar/excluir comunidade, adicionar/remover membros, papel do usuário em cada comunidade (RS-07) | `comunidades`, `membros` | `GET/POST /comunidades`, `POST/DELETE /comunidades/{id}/membros` | REST → usuarios-service |
| avisos-service | Comunicação oficial da administração | Publicar e listar avisos, histórico (RU-01, RU-07) | `avisos` | `GET/POST /avisos`, `GET /avisos/{id}` | Publica `AvisoPublicado` no broker |
| enquetes-service | Decisões coletivas | Criar enquete, votar **uma vez por usuário**, apurar resultado (RU-05) | `enquetes`, `opcoes`, `votos` | `GET/POST /enquetes`, `POST /enquetes/{id}/votos`, `GET /enquetes/{id}/resultado` | REST → comunidades-service (valida se é membro) |
| eventos-service | Eventos da comunidade | Criar e divulgar eventos (Sprint 02, funções do produto) | `eventos` | `GET/POST /eventos` | Publica `EventoCriado` |
| documentos-service | Documentos oficiais | Upload e consulta de regulamentos e atas (RU-09) | metadados dos documentos | `GET/POST /documentos` | Armazenamento de arquivos externo |
| notificacoes-service | Entrega de notificações | Push/e-mail em tempo real (RU-06, RS-10); preferências de notificação (RU-08) | `preferencias`, `notificacoes_enviadas` | `GET/PUT /notificacoes/preferencias/{usuarioId}` | **Consome** eventos do broker; Firebase e SMTP |
| relatorios-service | Visão administrativa | Relatórios de ocorrências, reservas e participação (RS-08); log de ações (RS-04) | projeções agregadas (somente leitura) | `GET /relatorios/ocorrencias`, `GET /relatorios/reservas` | **Consome** eventos do broker |

✅ = implementado nesta Sprint. **Total: 11 microsserviços** + API Gateway + broker de mensagens.

> Não criamos um serviço por entidade. Por exemplo, `Espaco` e `Reserva` ficam no mesmo serviço porque a regra de conflito precisa dos dois juntos, e `Opcao` e `Voto` pertencem a `enquetes-service`.

---

## 3. Justificativa arquitetural (seção 2.3 / 6.3)

### 3.1 Por que o sistema foi dividido nesses microsserviços?
Cada serviço corresponde a uma **área de negócio** que já aparecia separada nos requisitos (Sprint 02) e no tema do projeto: cadastro de moradores, avisos, ocorrências, reservas e enquetes. Cada área tem regras próprias (fluxo de status das ocorrências, conflito de reservas, voto único) e muda por motivos diferentes. Uma mudança no prazo de reserva, por exemplo, não deveria exigir um novo deploy do módulo de avisos. Os pontos de carga também são distintos: em véspera de feriado o pico é de reservas, e em dia de assembleia o pico é de enquetes. Separar permite escalar só o que está sob pressão, o que responde à preocupação com escalabilidade levantada na Sprint 01.

### 3.2 Quais critérios foram utilizados para separar as responsabilidades?
1. **Capacidade de negócio / contexto delimitado:** cada serviço responde a uma pergunta do domínio ("quem é essa pessoa?", "qual o andamento do chamado?", "o salão está livre?").
2. **Posse dos dados:** cada tabela tem exatamente um dono. Se dois serviços precisassem escrever na mesma tabela, isso indicaria que deveriam ser um só.
3. **Consistência das regras:** dados que participam da mesma regra transacional ficam juntos. A detecção de conflito de reserva precisa de `espacos` e `reservas` no mesmo banco.
4. **Baixo acoplamento:** a comunicação entre serviços é mínima e sempre pela API. Os serviços de negócio só dependem do `usuarios-service` para validar identidade e perfil.
5. **Frequência de mudança e de carga:** módulos que evoluem ou escalam em ritmos diferentes ficam separados.
6. **Responsabilidades transversais isoladas:** autenticação, notificações e relatórios viraram serviços próprios para não "vazar" para dentro dos serviços de negócio.

### 3.3 Quais microsserviços precisam se comunicar?
| Origem | Destino | Motivo | Tipo |
|---|---|---|---|
| ocorrencias-service | usuarios-service | Confirmar que o autor é MORADOR ativo e que quem muda o status é ADMIN | REST síncrono **(implementado)** |
| reservas-service | usuarios-service | Confirmar que quem reserva é MORADOR ativo | REST síncrono **(implementado)** |
| auth-service | usuarios-service | Obter perfil do usuário ao emitir o token | REST síncrono |
| comunidades-service | usuarios-service | Validar usuário ao adicioná-lo como membro | REST síncrono |
| enquetes-service | comunidades-service | Verificar se quem vota é membro da comunidade | REST síncrono |
| ocorrencias, reservas, avisos, eventos | notificacoes-service, relatorios-service | Avisar moradores e alimentar relatórios | Assíncrono via broker |

### 3.4 Como ocorrerá essa comunicação?
- **Cliente → backend:** HTTPS + REST + JSON, sempre pela API Gateway, com o token JWT no cabeçalho `Authorization`.
- **Serviço → serviço (consultas que a operação precisa para decidir):** REST síncrono com JSON. Nesta Sprint o `reservas-service` e o `ocorrencias-service` usam o `RestClient` do Spring para chamar `GET /usuarios/{id}`, com **timeout de 3 s**. As falhas são traduzidas em códigos HTTP claros: usuário inexistente → **422**, serviço fora do ar ou erro → **503**. Detalhes em [api.md](api.md#comunicação-entre-microsserviços).
- **Serviço → serviço (efeitos colaterais que podem esperar):** eventos publicados no RabbitMQ. Se o `notificacoes-service` cair, a reserva é confirmada mesmo assim e a notificação é entregue quando ele voltar.
- Em produção, os endereços viriam de variáveis de ambiente ou de um *service discovery*. Aqui usamos `USUARIOS_SERVICE_URL`, com padrão `http://localhost:8081`.

### 3.5 Como será definida a responsabilidade sobre os dados?
- **Um banco por serviço** (*database per service*). Nesta Sprint cada serviço usa um banco **H2 em arquivo próprio** (`data/usuarios-db`, `data/ocorrencias-db`, `data/reservas-db`).
- **Nenhum serviço lê ou escreve tabelas de outro.** O `reservas-service` guarda apenas o `moradorId` (uma referência), sem chave estrangeira entre bancos. Quando precisa de dados do usuário, pergunta ao `usuarios-service` pela API.
- O dono do dado é o único que aplica as regras sobre ele. Por exemplo, só o `usuarios-service` decide se um e-mail é duplicado ou se ainda resta um administrador ativo.
- Usuários são **desativados (exclusão lógica)** em vez de apagados, para que as referências antigas em ocorrências e reservas continuem fazendo sentido no histórico (RU-07).
- Dados de leitura agregada (relatórios) são **cópias derivadas de eventos**, nunca consultas diretas aos bancos dos outros serviços.

### 3.6 Benefícios e dificuldades para o projeto

**Benefícios**
- **Escalabilidade seletiva:** escalar só `reservas-service` em períodos de alta demanda.
- **Isolamento de falhas:** se `avisos-service` cair, reservas e ocorrências continuam funcionando. Demonstramos isso no teste em que `reservas-service` continua atendendo `GET /espacos` com `usuarios-service` fora do ar.
- **Desenvolvimento em paralelo:** cada integrante assumiu um serviço com seu próprio código, banco e testes (ver distribuição no Jira).
- **Evolução independente:** cada serviço pode ser publicado sem afetar os outros e, se necessário, até trocar de tecnologia (a Sprint 01 cita Java, Node.js e Python).
- **Segurança centralizada** no Gateway e no auth-service, alinhada à LGPD (Sprint 04).

**Dificuldades**
- **Complexidade operacional:** são 11 serviços, um gateway e um broker para subir, monitorar e versionar, em vez de um único sistema.
- **Falhas de rede:** chamadas entre serviços podem falhar ou demorar. Isso exige timeout, tratamento de erro (implementado) e, em produção, *retry* e *circuit breaker*.
- **Consistência eventual:** sem transação entre bancos, um usuário desativado pode ainda ter reservas futuras confirmadas. Isso exigiria um evento `UsuarioDesativado` consumido por `reservas-service`.
- **Dependência do usuarios-service:** ele é consultado por vários serviços e vira um ponto crítico. Uma mitigação futura seria um cache local dos dados do usuário com tempo de expiração.
- **Testes mais trabalhosos:** além dos testes unitários, é preciso testar contratos e integração entre serviços.
- **Para uma equipe acadêmica**, o custo de infraestrutura é maior que o do monólito da Sprint 05. Por isso implementamos só 3 serviços e usamos H2 em vez de um servidor de banco.

---

## 4. Critérios de escolha dos três microsserviços implementados (seção 6.3)

| Critério | Como os 3 escolhidos atendem |
|---|---|
| **Responsabilidades distintas** | Identidade e perfil (usuarios), chamados (ocorrencias), agenda de espaços (reservas) |
| **Funcionalidades centrais do tema** | Cadastro de moradores, registro de ocorrências e reserva de espaços são 3 das 5 funcionalidades principais do Tema de Projeto |
| **Comunicação real entre serviços** | Ocorrências e reservas *precisam* consultar usuários para aplicar suas regras (perfil, conta ativa). Não é uma chamada artificial |
| **Regras de negócio testáveis** | Conflito de horário (RS-05), fluxo de status sem retrocesso, só o dono cancela, último admin não pode ser desativado |
| **Continuidade com as Sprints anteriores** | As regras vêm das classes `Usuario`, `Ocorrencia` e `Reserva` da Sprint 05 e dos cenários CT-02 a CT-05 da Sprint 06 |
| **Independência de execução** | Nenhum dos três depende do Gateway, do broker ou do auth-service para rodar. Cada um sobe sozinho com seu banco H2 |

**O que ficou fora desta Sprint:** API Gateway, auth-service e broker de mensagens. Nesta etapa os identificadores `moradorId`/`adminId` são enviados no corpo da requisição em vez de virem de um token JWT. Na arquitetura final, o Gateway extrairia esses IDs do token.
