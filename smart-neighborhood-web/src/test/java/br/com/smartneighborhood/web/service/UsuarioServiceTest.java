package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.UsuarioForm;
import br.com.smartneighborhood.web.model.Perfil;
import br.com.smartneighborhood.web.model.StatusConta;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Cadastro e situação das contas (RS-03, RU-10). */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AtividadeService atividadeService;

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repository, passwordEncoder, atividadeService, Fixtures.RELOGIO);
    }

    private static UsuarioForm form(String email, String endereco) {
        UsuarioForm f = new UsuarioForm();
        f.setNome("  Maria Souza ");
        f.setEmail(email);
        f.setEndereco(endereco);
        f.setSenha("segredo123");
        return f;
    }

    @Test
    @DisplayName("Cadastro público cria MORADOR pendente, com e-mail normalizado e senha em hash")
    void autoCadastro_criaMoradorPendente() {
        UsuarioForm f = form("  Maria@Email.COM ", "Rua das Palmeiras, 7");
        f.setPerfil(Perfil.ADMIN); // tentativa de se cadastrar como admin é ignorada
        when(repository.existsByEmail("maria@email.com")).thenReturn(false);
        when(passwordEncoder.encode("segredo123")).thenReturn("$2a$hash");
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario novo = service.autoCadastrar(f);

        assertThat(novo.getPerfil()).isEqualTo(Perfil.MORADOR);
        assertThat(novo.getStatus()).isEqualTo(StatusConta.PENDENTE);
        assertThat(novo.getEmail()).isEqualTo("maria@email.com");
        assertThat(novo.getNome()).isEqualTo("Maria Souza");
        assertThat(novo.getSenha()).isEqualTo("$2a$hash");
    }

    @Test
    @DisplayName("E-mail já cadastrado é rejeitado e nada é salvo")
    void cadastro_comEmailRepetido_eRejeitado() {
        when(repository.existsByEmail("maria@email.com")).thenReturn(true);

        assertThatThrownBy(() -> service.autoCadastrar(form("maria@email.com", "Rua 1")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("e-mail")
                .extracting("campo").isEqualTo("email");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Morador sem endereço é rejeitado")
    void cadastro_moradorSemEndereco_eRejeitado() {
        when(repository.existsByEmail("maria@email.com")).thenReturn(false);

        assertThatThrownBy(() -> service.autoCadastrar(form("maria@email.com", "   ")))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("campo").isEqualTo("endereco");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Administrador aprova conta pendente, que passa a ATIVA")
    void aprovar_contaPendente_ficaAtiva() {
        Usuario pendente = Fixtures.morador(5);
        pendente.setStatus(StatusConta.PENDENTE);
        when(repository.findById(5L)).thenReturn(Optional.of(pendente));
        when(repository.save(pendente)).thenReturn(pendente);

        Usuario aprovado = service.aprovar(5L, Fixtures.admin(1));

        assertThat(aprovado.getStatus()).isEqualTo(StatusConta.ATIVA);
    }

    @Test
    @DisplayName("Não é possível desativar o último administrador ativo")
    void desativar_ultimoAdmin_eRejeitado() {
        Usuario outroAdmin = Fixtures.admin(2);
        when(repository.findById(2L)).thenReturn(Optional.of(outroAdmin));
        when(repository.countByPerfilAndStatus(Perfil.ADMIN, StatusConta.ATIVA)).thenReturn(1L);

        assertThatThrownBy(() -> service.desativar(2L, Fixtures.admin(1)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("último administrador");
        assertThat(outroAdmin.getStatus()).isEqualTo(StatusConta.ATIVA);
    }

    @Test
    @DisplayName("Administrador não pode desativar a própria conta")
    void desativar_propriaConta_eRejeitado() {
        Usuario admin = Fixtures.admin(1);
        when(repository.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.desativar(1L, admin))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("própria conta");
    }

    @Test
    @DisplayName("Desativar morador é exclusão lógica (status DESATIVADA)")
    void desativar_morador_marcaComoDesativada() {
        Usuario morador = Fixtures.morador(3);
        when(repository.findById(3L)).thenReturn(Optional.of(morador));
        when(repository.save(morador)).thenReturn(morador);

        service.desativar(3L, Fixtures.admin(1));

        assertThat(morador.getStatus()).isEqualTo(StatusConta.DESATIVADA);
        verify(repository, never()).delete(any());
    }
}
