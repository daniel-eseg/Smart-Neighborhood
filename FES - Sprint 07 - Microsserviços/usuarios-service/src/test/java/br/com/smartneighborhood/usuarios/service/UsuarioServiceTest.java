package br.com.smartneighborhood.usuarios.service;

import br.com.smartneighborhood.usuarios.dto.UsuarioRequest;
import br.com.smartneighborhood.usuarios.exception.ConflitoException;
import br.com.smartneighborhood.usuarios.exception.NaoEncontradoException;
import br.com.smartneighborhood.usuarios.exception.RegraNegocioException;
import br.com.smartneighborhood.usuarios.model.TipoUsuario;
import br.com.smartneighborhood.usuarios.model.Usuario;
import br.com.smartneighborhood.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UsuarioService - regras de negocio do cadastro de usuarios")
class UsuarioServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-12T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private UsuarioRepository repository;

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repository, CLOCK);
    }

    private static Usuario usuario(Long id, String nome, String email, TipoUsuario tipo) {
        Usuario u = new Usuario(nome, email, null, "Rua A, 1", tipo, LocalDateTime.now(CLOCK));
        u.setId(id);
        return u;
    }

    @Test
    @DisplayName("Criar usuario com dados validos deve salvar morador ativo com email normalizado")
    void criar_comDadosValidos_deveSalvarUsuarioAtivo() {
        UsuarioRequest req = new UsuarioRequest("  Maria Souza ", " Maria@Email.com ", "333.333.333-33",
                "Rua das Palmeiras, 7", TipoUsuario.MORADOR);
        when(repository.existsByEmailIgnoreCase("maria@email.com")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario criado = service.criar(req);

        assertThat(criado.getNome()).isEqualTo("Maria Souza");
        assertThat(criado.getEmail()).isEqualTo("maria@email.com");
        assertThat(criado.getTipo()).isEqualTo(TipoUsuario.MORADOR);
        assertThat(criado.isAtivo()).isTrue();
        assertThat(criado.getCriadoEm()).isEqualTo(LocalDateTime.of(2026, 11, 12, 12, 0));
    }

    @Test
    @DisplayName("Criar usuario com email ja cadastrado deve ser rejeitado com conflito")
    void criar_comEmailJaCadastrado_deveLancarConflito() {
        UsuarioRequest req = new UsuarioRequest("Carlos", "carlos@email.com", null, "Rua X", TipoUsuario.MORADOR);
        when(repository.existsByEmailIgnoreCase("carlos@email.com")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(req))
                .isInstanceOf(ConflitoException.class)
                .hasMessageContaining("carlos@email.com");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Criar morador sem endereco deve violar regra de negocio")
    void criar_moradorSemEndereco_deveLancarRegraNegocio() {
        UsuarioRequest req = new UsuarioRequest("Joana", "joana@email.com", null, "   ", TipoUsuario.MORADOR);
        when(repository.existsByEmailIgnoreCase("joana@email.com")).thenReturn(false);

        assertThatThrownBy(() -> service.criar(req))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("endereco");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Buscar usuario inexistente deve lancar NaoEncontradoException")
    void buscarPorId_inexistente_deveLancarNaoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Usuario 99 nao encontrado");
    }

    @Test
    @DisplayName("Atualizar usuario usando email de outro usuario deve ser rejeitado")
    void atualizar_comEmailDeOutroUsuario_deveLancarConflito() {
        Usuario existente = usuario(2L, "Carlos Shine", "carlos@email.com", TipoUsuario.MORADOR);
        when(repository.findById(2L)).thenReturn(Optional.of(existente));
        when(repository.existsByEmailIgnoreCaseAndIdNot("alex@email.com", 2L)).thenReturn(true);
        UsuarioRequest req = new UsuarioRequest("Carlos Shine", "alex@email.com", null, "Rua X", TipoUsuario.MORADOR);

        assertThatThrownBy(() -> service.atualizar(2L, req)).isInstanceOf(ConflitoException.class);
        assertThat(existente.getEmail()).isEqualTo("carlos@email.com");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Desativar o ultimo administrador ativo nao deve ser permitido")
    void desativar_ultimoAdministradorAtivo_deveSerRejeitado() {
        Usuario admin = usuario(1L, "Administrador", "admin@bairro.com", TipoUsuario.ADMIN);
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.countByTipoAndAtivoTrue(TipoUsuario.ADMIN)).thenReturn(1L);

        assertThatThrownBy(() -> service.desativar(1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("pelo menos um administrador");
        assertThat(admin.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Desativar morador ativo deve marca-lo como inativo (exclusao logica)")
    void desativar_morador_deveMarcarComoInativo() {
        Usuario morador = usuario(3L, "Alex Aquele", "alex@email.com", TipoUsuario.MORADOR);
        when(repository.findById(3L)).thenReturn(Optional.of(morador));

        service.desativar(3L);

        ArgumentCaptor<Usuario> salvo = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(salvo.capture());
        assertThat(salvo.getValue().isAtivo()).isFalse();
    }
}
