package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.OcorrenciaForm;
import br.com.smartneighborhood.web.dto.StatusOcorrenciaForm;
import br.com.smartneighborhood.web.model.Ocorrencia;
import br.com.smartneighborhood.web.model.StatusOcorrencia;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.OcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Ocorrências do bairro (RU-02, RU-03). Mesmas regras do ocorrencias-service da Sprint 07:
 * só MORADOR registra, só ADMIN altera o status, e o status só avança.
 * Morador vê apenas as próprias ocorrências; administrador e moderador veem todas.
 */
@Service
public class OcorrenciaService {

    private final OcorrenciaRepository repository;
    private final AtividadeService atividadeService;
    private final Clock clock;

    public OcorrenciaService(OcorrenciaRepository repository, AtividadeService atividadeService, Clock clock) {
        this.repository = repository;
        this.atividadeService = atividadeService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Ocorrencia> listarPara(Usuario usuario, StatusOcorrencia status) {
        if (usuario.isMorador()) {
            return status == null
                    ? repository.findByAutorOrderByCriadaEmDesc(usuario)
                    : repository.findByAutorAndStatusOrderByCriadaEmDesc(usuario, status);
        }
        return status == null
                ? repository.findAllByOrderByCriadaEmDesc()
                : repository.findByStatusOrderByCriadaEmDesc(status);
    }

    @Transactional(readOnly = true)
    public Ocorrencia buscarPara(Long id, Usuario usuario) {
        Ocorrencia ocorrencia = buscar(id);
        if (usuario.isMorador() && !ocorrencia.pertenceA(usuario)) {
            throw new AcessoNegadoException("Esta ocorrência pertence a outro morador");
        }
        return ocorrencia;
    }

    @Transactional
    public Ocorrencia registrar(OcorrenciaForm form, Usuario autor) {
        if (!autor.isMorador()) {
            throw new AcessoNegadoException("Apenas moradores registram ocorrências");
        }
        if (!autor.isAtivo()) {
            throw new RegraNegocioException("Sua conta não está ativa");
        }
        Ocorrencia nova = new Ocorrencia(form.getTitulo().trim(), form.getDescricao().trim(),
                form.getLocalizacao().trim(), form.getCategoria(), autor, LocalDateTime.now(clock));
        Ocorrencia salva = repository.save(nova);
        atividadeService.registrar(autor.getEmail(), "Registrou a ocorrência #" + salva.getId() + " (" + salva.getTitulo() + ")");
        return salva;
    }

    @Transactional
    public Ocorrencia atualizarStatus(Long id, StatusOcorrenciaForm form, Usuario admin) {
        if (!admin.isAdmin() || !admin.isAtivo()) {
            throw new AcessoNegadoException("Apenas administradores alteram o status das ocorrências");
        }
        Ocorrencia ocorrencia = buscar(id);
        StatusOcorrencia atual = ocorrencia.getStatus();
        if (atual.isFinal()) {
            throw new RegraNegocioException("status", "A ocorrência já foi resolvida e não pode mais ser alterada");
        }
        if (!atual.podeAvancarPara(form.getStatus())) {
            throw new RegraNegocioException("status", "Transição inválida: " + atual.getDescricao()
                    + " → " + form.getStatus().getDescricao() + ". O status só pode avançar.");
        }
        ocorrencia.setStatus(form.getStatus());
        ocorrencia.setAtualizadaEm(LocalDateTime.now(clock));
        ocorrencia.setAtualizadaPor(admin);
        if (form.getResposta() != null && !form.getResposta().isBlank()) {
            ocorrencia.setRespostaAdmin(form.getResposta().trim());
        }
        Ocorrencia salva = repository.save(ocorrencia);
        atividadeService.registrar(admin.getEmail(), "Mudou a ocorrência #" + id + " de "
                + atual.getDescricao() + " para " + form.getStatus().getDescricao());
        return salva;
    }

    private Ocorrencia buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Ocorrência " + id + " não encontrada"));
    }
}
