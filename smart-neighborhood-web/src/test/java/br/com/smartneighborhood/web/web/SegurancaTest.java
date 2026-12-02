package br.com.smartneighborhood.web.web;

import br.com.smartneighborhood.web.config.DadosIniciais;
import br.com.smartneighborhood.web.model.StatusConta;
import br.com.smartneighborhood.web.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Autenticação (RS-02) e permissões por perfil (RS-03), passando pelos filtros reais do Spring Security.
 * O MockMvc simula requisições HTTP completas sem abrir o navegador; @WithUserDetails carrega o usuário do banco
 * (criado pelo DadosIniciais) e simula que ele está logado.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SegurancaTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @DisplayName("Sem login, qualquer página redireciona para /login")
    void semLogin_redirecionaParaLogin() throws Exception {
        mvc.perform(get("/ocorrencias"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("Login, cadastro e health check são públicos")
    void paginasPublicas() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/cadastro")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("UP")));
    }

    @Test
    @DisplayName("Login do administrador com senha correta autentica com ROLE_ADMIN")
    void loginAdmin_autentica() throws Exception {
        mvc.perform(formLogin().userParameter("email").user(DadosIniciais.EMAIL_ADMIN).password("admin123"))
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Senha errada não autentica")
    void senhaErrada_naoAutentica() throws Exception {
        mvc.perform(formLogin().userParameter("email").user(DadosIniciais.EMAIL_ADMIN).password("errada"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @DisplayName("Conta pendente de aprovação não entra (RU-10)")
    void contaPendente_naoEntra() throws Exception {
        mvc.perform(formLogin().userParameter("email").user(DadosIniciais.EMAIL_PENDENTE).password("morador123"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?inativa"));
    }

    @Test
    @DisplayName("Cadastro público cria conta PENDENTE de morador")
    void cadastroPublico_criaContaPendente() throws Exception {
        mvc.perform(post("/cadastro").with(csrf())
                        .param("nome", "João Vizinho")
                        .param("email", "joao@email.com")
                        .param("endereco", "Rua Nova, 1")
                        .param("senha", "senha123"))
                .andExpect(redirectedUrl("/login?cadastrado"));

        var joao = usuarioRepository.findByEmail("joao@email.com").orElseThrow();
        assertThat(joao.getStatus()).isEqualTo(StatusConta.PENDENTE);
        assertThat(joao.getSenha()).startsWith("$2"); // hash BCrypt, nunca a senha em texto
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_CARLOS)
    @DisplayName("Morador não acessa a gestão de usuários (403)")
    void morador_naoAcessaUsuarios() throws Exception {
        mvc.perform(get("/usuarios")).andExpect(status().isForbidden());
        mvc.perform(get("/atividades")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_CARLOS)
    @DisplayName("Morador não publica aviso nem cria enquete, mesmo digitando a URL (403)")
    void morador_naoPublicaAviso() throws Exception {
        mvc.perform(post("/avisos/salvar").with(csrf()).param("titulo", "X").param("conteudo", "Y"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/enquetes/nova")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_MODERADOR)
    @DisplayName("Moderador publica aviso, mas não altera status de ocorrência")
    void moderador_publicaAvisoMasNaoAlteraStatus() throws Exception {
        mvc.perform(get("/avisos/novo")).andExpect(status().isOk());
        mvc.perform(post("/ocorrencias/1/status").with(csrf()).param("status", "RESOLVIDA"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_ADMIN)
    @DisplayName("Administrador não registra ocorrência nem reserva (são ações de morador)")
    void admin_naoRegistraOcorrencia() throws Exception {
        mvc.perform(get("/ocorrencias/nova")).andExpect(status().isForbidden());
        mvc.perform(get("/reservas/nova")).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST sem token CSRF é rejeitado")
    void postSemCsrf_eRejeitado() throws Exception {
        mvc.perform(post("/cadastro").param("nome", "x")).andExpect(status().isForbidden());
    }
}
