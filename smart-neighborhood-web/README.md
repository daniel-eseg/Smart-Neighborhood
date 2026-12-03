# Smart Neighborhood Web (Sprint 08: deploy no Render + GitHub Actions)

Aplicação web da plataforma **Smart Neighborhood (Gestão de Comunidades)**. Ela reúne em um único sistema as funcionalidades das sprints anteriores: as regras de usuários, ocorrências e reservas dos microsserviços da Sprint 07, mais avisos, enquetes, aprovação de contas e log de atividades. Tem login, perfis de acesso e páginas Thymeleaf, e está pronta para ser publicada no **Render.com**. Um pipeline de **CI/CD no GitHub Actions** testa cada push e dispara o deploy.

**Tecnologias:** Java 21 · Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation, Actuator) · Thymeleaf + Bootstrap 5 · H2 (desenvolvimento) / PostgreSQL (Render) · JUnit 5 + Mockito + MockMvc · Docker · GitHub Actions

---

## 1. Funcionalidades e requisitos atendidos

| Requisito (Sprint 02) | Onde está | Quem pode |
|---|---|---|
| **RU-01** Avisos da administração / **RU-07** histórico | `/avisos` (importantes primeiro, mais recentes em seguida) | Todos leem; ADMIN e MODERADOR publicam e excluem |
| **RU-02** Registrar ocorrência com localização / **RS-06** | `/ocorrencias/nova` (título, categoria, local, descrição) | MORADOR |
| **RU-03** Acompanhar ocorrência | `/ocorrencias/{id}` com linha do tempo e resposta da administração | O morador vê **só as suas**; ADMIN e MODERADOR veem todas |
| Fluxo de status (regra da Sprint 07) | ABERTA → EM_ANÁLISE → EM_EXECUÇÃO → RESOLVIDA, só avança | ADMIN |
| **RU-04** Reservar espaço comum | `/reservas/nova` | MORADOR |
| **RS-05** Bloquear conflitos automaticamente | Consulta de sobreposição no banco; também bloqueia horário no passado e duração acima de 8 h | Automático |
| **RU-05** Enquetes com voto único | `/enquetes` (restrição `UNIQUE(enquete, usuario)` no banco) | ADMIN e MODERADOR criam; todos votam |
| **RU-10** Validação de conta | `/cadastro` público cria conta **pendente**; o ADMIN aprova em `/usuarios` | Público / ADMIN |
| **RS-02** Autenticação | Login por e-mail, senha com hash BCrypt, CSRF, logout | Todos |
| **RS-03** Perfis MORADOR / MODERADOR / ADMIN | `SecurityConfig` (por URL) + services (por registro) | – |
| **RS-04** Log de ações | `/atividades` (últimas 200 ações) | ADMIN |
| **RS-08** Visão administrativa | Painel inicial com indicadores e ocorrências por status | ADMIN e MODERADOR |

As regras de negócio vieram do código da Sprint 07: e-mail único, morador precisa de endereço, último administrador não pode ser desativado, desativação lógica, status que não retrocede, só o dono cancela a reserva.

**Fora do escopo desta entrega:** notificações push e por e-mail (RU-06, RS-10), upload de fotos e documentos (RU-09), eventos e múltiplas comunidades (RS-07). Esses itens continuam previstos na arquitetura da Sprint 07.

---

## 2. Rodar no IntelliJ IDEA

1. **File → Open** e escolha a **pasta raiz do repositório** (`Smart-Neighborhood`). O `pom.xml` da raiz importa este projeto e os microsserviços da Sprint 07.
2. **File → Project Structure → Project → SDK:** escolha um **JDK 21** ou mais novo. Se não tiver, use *Download JDK* → *Eclipse Temurin 21*.
3. Lombok: o IntelliJ já traz o plugin. Se aparecer o aviso *"Enable annotation processing"*, clique em **Enable**.
4. Abra `smart-neighborhood-web/src/main/java/.../SmartNeighborhoodApplication.java` e clique em ▶ **Run**.
5. Acesse **http://localhost:8080**.

Sem IntelliJ (terminal, na pasta `smart-neighborhood-web`):
```bash
./mvnw spring-boot:run        # Linux/macOS/Git Bash
mvnw.cmd spring-boot:run      # Windows (cmd/PowerShell)
```

### Usuários de demonstração (criados na primeira execução)

| Perfil | E-mail | Senha (local) |
|---|---|---|
| Administrador | `admin@bairro.com` | `admin123` |
| Moderador | `moderador@bairro.com` | `morador123` |
| Morador | `carlos@email.com` | `morador123` |
| Morador | `alex@email.com` | `morador123` |
| Morador **pendente** (não entra até ser aprovado) | `maria@email.com` | `morador123` |

Também são criados 4 espaços, 2 avisos, 2 ocorrências, 1 reserva e 1 enquete.

### Banco de dados local
- H2 em arquivo, criado automaticamente em `smart-neighborhood-web/data/` (fica fora do Git).
- Console: http://localhost:8080/h2-console (só para ADMIN). JDBC URL `jdbc:h2:file:./data/smart-neighborhood`, usuário `sa`, senha em branco.
- Para zerar os dados, pare a aplicação e apague a pasta `data/`.

---

## 3. Testes

```bash
./mvnw verify       # na pasta smart-neighborhood-web
```

**52 testes, 0 falhas:**

| Classe | Tipo | Testes | O que cobre |
|---|---|---|---|
| `UsuarioServiceTest` | Unitário (Mockito) | 7 | Cadastro pendente, e-mail duplicado, endereço obrigatório, aprovação, último admin, desativação lógica |
| `OcorrenciaServiceTest` | Unitário | 7 | Registro, só ADMIN muda status, não retrocede, RESOLVIDA é final, privacidade entre moradores |
| `ReservaServiceTest` | Unitário | 9 | Conflito de horário, passado, término antes do início, máximo de 8 h, só morador reserva, cancelamento |
| `EnqueteServiceTest` | Unitário | 8 | Mínimo de opções, opção repetida, voto único, enquete encerrada, cálculo de percentuais |
| `StatusOcorrenciaTest` | Unitário | 2 | Regras do fluxo de status |
| `SegurancaTest` | Integração (MockMvc + Spring Security) | 11 | Login, senha errada, conta pendente, cadastro público, 403 por perfil, CSRF, health check |
| `FluxoWebTest` | Integração (MVC + JPA + H2 + Thymeleaf) | 8 | Todas as páginas renderizam por perfil; ocorrência, status, reserva com conflito e voto gravam no banco |

Os testes unitários usam um `Clock` fixo, então as datas são repetíveis. Os de integração usam H2 em memória e desfazem as alterações ao fim de cada teste (`@Transactional`).

---

## 4. Deploy no Render.com

O repositório já traz tudo o que o Render precisa:

| Arquivo | Para quê |
|---|---|
| [`/render.yaml`](../render.yaml) | **Blueprint:** cria o banco PostgreSQL gratuito e o serviço web, e liga as variáveis de conexão |
| [`Dockerfile`](Dockerfile) | Empacota a aplicação (o Render não tem runtime Java nativo; usa Docker) |
| `application-prod.properties` | Perfil `prod`: PostgreSQL, sem console H2, cabeçalhos do proxy HTTPS |

### Passo a passo (uma vez só)
1. Faça o push deste código para o GitHub (branch `main`).
2. Crie uma conta em https://render.com entrando **com o GitHub**, e autorize o acesso ao repositório `Smart-Neighborhood`.
3. No painel do Render: **New → Blueprint** e selecione o repositório. O Render lê o `render.yaml`.
4. Ele pede os valores das variáveis marcadas com `sync: false`:
   - `SN_SENHA_ADMIN`: senha do `admin@bairro.com` em produção (**obrigatória**; escolha uma senha forte).
   - `SN_SENHA_DEMO`: senha dos usuários de demonstração. Para apresentar em aula, preencha. Para começar sem dados de exemplo, deixe em branco.
5. Clique em **Apply**. O Render cria o banco `smart-neighborhood-db` e o serviço `smart-neighborhood`. O primeiro build leva de 5 a 10 minutos.
6. Quando o status ficar **Live**, a aplicação estará em `https://smart-neighborhood.onrender.com` (ou com um sufixo, se o nome já existir). O Render confere `/actuator/health` antes de liberar o tráfego.

### Ligar o deploy ao GitHub Actions
O `render.yaml` desliga o auto-deploy (`autoDeployTrigger: "off"`), para que o código só vá para produção **depois que os testes passarem**:

1. No Render: serviço `smart-neighborhood` → **Settings → Deploy Hook** → copie a URL.
2. No GitHub: repositório → **Settings → Secrets and variables → Actions**:
   - aba **Secrets** → *New repository secret* → nome `RENDER_DEPLOY_HOOK_URL`, valor = URL do passo 1;
   - aba **Variables** → *New repository variable* → nome `RENDER_APP_URL`, valor = `https://smart-neighborhood.onrender.com` (a sua URL, sem barra no final).
3. Faça um push na `main` e acompanhe na aba **Actions**.

### Limitações do plano gratuito
- O serviço **hiberna após 15 minutos sem acesso**. O primeiro acesso depois disso leva cerca de 1 minuto. Abra a página um pouco antes da apresentação.
- O **PostgreSQL gratuito expira 30 dias** após a criação. Para recriar: apague o banco no Render e rode o Blueprint de novo (**Blueprints → Sync**). Os dados iniciais são recriados.
- A memória é de 512 MB. A JVM já está limitada a 75% disso no `Dockerfile`.

---

## 5. Pipeline CI/CD (GitHub Actions)

Arquivo: [`/.github/workflows/ci-cd.yml`](../.github/workflows/ci-cd.yml). Roda em todo **push** e **pull request** para a `main`, e também manualmente (*Run workflow*).

```
push / PR ──► web             JDK 21, ./mvnw verify (52 testes), publica relatório e .jar ──┐
          ──► microsservicos  JDK 17, mvn test nos 3 serviços da Sprint 07 (30 testes)  ───┼──► deploy
          ──► docker          docker build com o mesmo Dockerfile do Render ───────────────┘   (push ou manual na main)
                                                                                               1. chama o Deploy Hook do Render
                                                                                               2. espera /actuator/health = UP
```

- Se **qualquer** teste falhar, o job `deploy` não roda e a versão anterior continua no ar.
- Em pull requests só rodam os testes e o build (nunca há deploy).
- Os relatórios dos testes ficam como *artifacts* em cada execução, e a tabela de resultados aparece no resumo do job.

---

## 6. Estrutura

```
smart-neighborhood-web/
├── Dockerfile, .dockerignore      # imagem usada pelo Render
├── mvnw, mvnw.cmd, .mvn/          # Maven Wrapper (não precisa instalar o Maven)
├── pom.xml
└── src/
    ├── main/java/br/com/smartneighborhood/web/
    │   ├── config/        # SecurityConfig, DadosIniciais, RelogioConfig
    │   ├── controller/    # páginas (um controller por área) e tratamento de erros
    │   ├── dto/           # formulários com Bean Validation
    │   ├── model/         # entidades JPA e enums
    │   ├── repository/    # Spring Data JPA
    │   └── service/       # regras de negócio
    ├── main/resources/
    │   ├── application.properties         # desenvolvimento (H2)
    │   ├── application-prod.properties    # Render (PostgreSQL)
    │   ├── static/css/style.css
    │   └── templates/                     # Thymeleaf
    └── test/              # unitários (service/) e integração (web/)
```

## Equipe
Brunno Alves de Campos (42762) · Cauã Oliveira Prado (42826) · Daniel Augusto dos Santos Monteiro (42798) · Leonardo Gabriel Apaza Choque (41311) · Rodrigo Gomes da Cunha (42702)
