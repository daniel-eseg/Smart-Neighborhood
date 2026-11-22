package br.com.smartneighborhood.usuarios.service;

import br.com.smartneighborhood.usuarios.dto.UsuarioRequest;
import br.com.smartneighborhood.usuarios.exception.ConflitoException;
import br.com.smartneighborhood.usuarios.exception.NaoEncontradoException;
import br.com.smartneighborhood.usuarios.exception.RegraNegocioException;
import br.com.smartneighborhood.usuarios.model.TipoUsuario;
import br.com.smartneighborhood.usuarios.model.Usuario;
import br.com.smartneighborhood.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Regras de negocio do cadastro de usuarios (moradores, administradores e moderadores).
 */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final Clock clock;

    public UsuarioService(UsuarioRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar(TipoUsuario tipo) {
        return tipo == null ? repository.findAllByOrderByNomeAsc() : repository.findByTipoOrderByNomeAsc(tipo);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuario " + id + " nao encontrado"));
    }

    @Transactional
    public Usuario criar(UsuarioRequest req) {
        String email = normalizarEmail(req.email());
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("Ja existe um usuario cadastrado com o email " + email);
        }
        validarEnderecoDeMorador(req.tipo(), req.endereco());

        Usuario novo = new Usuario(req.nome().trim(), email, req.cpf(), limpar(req.endereco()),
                req.tipo(), LocalDateTime.now(clock));
        return repository.save(novo);
    }

    @Transactional
    public Usuario atualizar(Long id, UsuarioRequest req) {
        Usuario usuario = buscarPorId(id);
        String email = normalizarEmail(req.email());
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflitoException("O email " + email + " ja pertence a outro usuario");
        }
        validarEnderecoDeMorador(req.tipo(), req.endereco());
        if (usuario.getTipo() == TipoUsuario.ADMIN && req.tipo() != TipoUsuario.ADMIN) {
            garantirQueNaoEhUltimoAdmin(usuario);
        }

        usuario.setNome(req.nome().trim());
        usuario.setEmail(email);
        usuario.setCpf(req.cpf());
        usuario.setEndereco(limpar(req.endereco()));
        usuario.setTipo(req.tipo());
        return repository.save(usuario);
    }

    /** Exclusao logica: o usuario deixa de ter acesso, mas seu historico e preservado. */
    @Transactional
    public void desativar(Long id) {
        Usuario usuario = buscarPorId(id);
        if (!usuario.isAtivo()) {
            throw new RegraNegocioException("Usuario " + id + " ja esta desativado");
        }
        if (usuario.getTipo() == TipoUsuario.ADMIN) {
            garantirQueNaoEhUltimoAdmin(usuario);
        }
        usuario.desativar();
        repository.save(usuario);
    }

    private void garantirQueNaoEhUltimoAdmin(Usuario usuario) {
        if (usuario.isAtivo() && repository.countByTipoAndAtivoTrue(TipoUsuario.ADMIN) <= 1) {
            throw new RegraNegocioException(
                    "A comunidade precisa de pelo menos um administrador ativo; operacao nao permitida");
        }
    }

    private void validarEnderecoDeMorador(TipoUsuario tipo, String endereco) {
        if (tipo == TipoUsuario.MORADOR && (endereco == null || endereco.isBlank())) {
            throw new RegraNegocioException("Moradores devem informar o endereco da residencia");
        }
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    private static String limpar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
