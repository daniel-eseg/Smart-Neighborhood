package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.UsuarioForm;
import br.com.smartneighborhood.web.model.Perfil;
import br.com.smartneighborhood.web.model.StatusConta;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Cadastro e situação das contas (RS-03, RU-10).
 * Regras herdadas do usuarios-service da Sprint 07: e-mail único, morador precisa de endereço,
 * desativação lógica e nunca ficar sem administrador ativo.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AtividadeService atividadeService;
    private final Clock clock;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                          AtividadeService atividadeService, Clock clock) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.atividadeService = atividadeService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public List<Usuario> pendentes() {
        return repository.findByStatusOrderByCriadoEmAsc(StatusConta.PENDENTE);
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário " + id + " não encontrado"));
    }

    /** Usuário logado: o "username" do Spring Security é o e-mail. */
    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return repository.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário " + email + " não encontrado"));
    }

    /** Cadastro público (RU-10): sempre MORADOR e PENDENTE até um administrador aprovar. */
    @Transactional
    public Usuario autoCadastrar(UsuarioForm form) {
        form.setPerfil(Perfil.MORADOR);
        Usuario novo = criar(form, StatusConta.PENDENTE);
        atividadeService.registrar(novo.getEmail(), "Solicitou cadastro como morador");
        return novo;
    }

    /** Cadastro feito pelo administrador: a conta já nasce ativa, com o perfil escolhido. */
    @Transactional
    public Usuario cadastrarPeloAdmin(UsuarioForm form, Usuario admin) {
        if (form.getPerfil() == null) {
            throw new RegraNegocioException("perfil", "Escolha o perfil");
        }
        Usuario novo = criar(form, StatusConta.ATIVA);
        atividadeService.registrar(admin.getEmail(),
                "Cadastrou " + novo.getEmail() + " como " + novo.getPerfil().getDescricao());
        return novo;
    }

    @Transactional
    public Usuario aprovar(Long id, Usuario admin) {
        Usuario usuario = buscar(id);
        if (usuario.getStatus() != StatusConta.PENDENTE) {
            throw new RegraNegocioException("A conta de " + usuario.getNome() + " não está aguardando aprovação");
        }
        usuario.setStatus(StatusConta.ATIVA);
        atividadeService.registrar(admin.getEmail(), "Aprovou a conta de " + usuario.getEmail());
        return repository.save(usuario);
    }

    /** Exclusão lógica: o usuário não entra mais, mas o histórico dele continua. */
    @Transactional
    public Usuario desativar(Long id, Usuario admin) {
        Usuario usuario = buscar(id);
        if (usuario.getStatus() == StatusConta.DESATIVADA) {
            throw new RegraNegocioException("A conta de " + usuario.getNome() + " já está desativada");
        }
        if (usuario.getId().equals(admin.getId())) {
            throw new RegraNegocioException("Você não pode desativar a sua própria conta");
        }
        if (usuario.isAdmin() && usuario.isAtivo()
                && repository.countByPerfilAndStatus(Perfil.ADMIN, StatusConta.ATIVA) <= 1) {
            throw new RegraNegocioException("Não é possível desativar o último administrador ativo");
        }
        usuario.setStatus(StatusConta.DESATIVADA);
        atividadeService.registrar(admin.getEmail(), "Desativou a conta de " + usuario.getEmail());
        return repository.save(usuario);
    }

    @Transactional
    public Usuario reativar(Long id, Usuario admin) {
        Usuario usuario = buscar(id);
        if (usuario.getStatus() != StatusConta.DESATIVADA) {
            throw new RegraNegocioException("Só contas desativadas podem ser reativadas");
        }
        usuario.setStatus(StatusConta.ATIVA);
        atividadeService.registrar(admin.getEmail(), "Reativou a conta de " + usuario.getEmail());
        return repository.save(usuario);
    }

    private Usuario criar(UsuarioForm form, StatusConta status) {
        String email = normalizarEmail(form.getEmail());
        if (repository.existsByEmail(email)) {
            throw new RegraNegocioException("email", "Já existe uma conta com este e-mail");
        }
        String endereco = vazioParaNull(form.getEndereco());
        if (form.getPerfil() == Perfil.MORADOR && endereco == null) {
            throw new RegraNegocioException("endereco", "O endereço é obrigatório para moradores");
        }
        Usuario usuario = new Usuario(form.getNome().trim(), email, passwordEncoder.encode(form.getSenha()),
                form.getPerfil(), status, LocalDateTime.now(clock));
        usuario.setTelefone(vazioParaNull(form.getTelefone()));
        usuario.setEndereco(endereco);
        return repository.save(usuario);
    }

    static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String vazioParaNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
