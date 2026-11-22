package br.com.smartneighborhood.ocorrencias.service;

import br.com.smartneighborhood.ocorrencias.client.UsuarioClient;
import br.com.smartneighborhood.ocorrencias.client.UsuarioResumo;
import br.com.smartneighborhood.ocorrencias.dto.AtualizacaoStatusRequest;
import br.com.smartneighborhood.ocorrencias.dto.OcorrenciaRequest;
import br.com.smartneighborhood.ocorrencias.exception.AcessoNegadoException;
import br.com.smartneighborhood.ocorrencias.exception.NaoEncontradoException;
import br.com.smartneighborhood.ocorrencias.exception.RegraNegocioException;
import br.com.smartneighborhood.ocorrencias.model.Ocorrencia;
import br.com.smartneighborhood.ocorrencias.model.StatusOcorrencia;
import br.com.smartneighborhood.ocorrencias.repository.OcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Regras de negocio das ocorrencias (RU-02, RU-03): registro pelo morador,
 * acompanhamento e mudanca de status pelo administrador.
 */
@Service
public class OcorrenciaService {

    private final OcorrenciaRepository repository;
    private final UsuarioClient usuarioClient;
    private final Clock clock;

    public OcorrenciaService(OcorrenciaRepository repository, UsuarioClient usuarioClient, Clock clock) {
        this.repository = repository;
        this.usuarioClient = usuarioClient;
        this.clock = clock;
    }

    @Transactional
    public Ocorrencia registrar(OcorrenciaRequest req) {
        UsuarioResumo morador = usuarioClient.buscarUsuario(req.moradorId());
        if (!morador.ativo()) {
            throw new RegraNegocioException("Usuario " + morador.id() + " esta desativado");
        }
        if (!morador.isMorador()) {
            throw new AcessoNegadoException("Apenas moradores podem registrar ocorrencias");
        }
        Ocorrencia nova = new Ocorrencia(req.descricao().trim(), vazioParaNull(req.foto()),
                vazioParaNull(req.localizacao()), morador.id(), LocalDateTime.now(clock));
        return repository.save(nova);
    }

    @Transactional(readOnly = true)
    public List<Ocorrencia> listar(Long moradorId, StatusOcorrencia status) {
        if (moradorId != null) {
            return repository.findByMoradorIdOrderByCriadaEmDesc(moradorId);
        }
        if (status != null) {
            return repository.findByStatusOrderByCriadaEmDesc(status);
        }
        return repository.findAllByOrderByCriadaEmDesc();
    }

    @Transactional(readOnly = true)
    public Ocorrencia buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Ocorrencia " + id + " nao encontrada"));
    }

    @Transactional
    public Ocorrencia atualizarStatus(Long id, AtualizacaoStatusRequest req) {
        Ocorrencia ocorrencia = buscarPorId(id);

        UsuarioResumo admin = usuarioClient.buscarUsuario(req.adminId());
        if (!admin.isAdmin() || !admin.ativo()) {
            throw new AcessoNegadoException("Apenas administradores ativos podem alterar o status de ocorrencias");
        }

        StatusOcorrencia atual = ocorrencia.getStatus();
        if (atual.isFinal()) {
            throw new RegraNegocioException("A ocorrencia " + id + " ja foi RESOLVIDA e nao pode mais ser alterada");
        }
        if (!atual.podeAvancarPara(req.status())) {
            throw new RegraNegocioException("Transicao de status invalida: " + atual + " -> " + req.status());
        }

        ocorrencia.alterarStatus(req.status(), admin.id(), LocalDateTime.now(clock));
        return repository.save(ocorrencia);
    }

    /** O morador pode retirar uma ocorrencia que registrou enquanto ela ainda nao foi analisada. */
    @Transactional
    public void excluir(Long id, Long moradorId) {
        Ocorrencia ocorrencia = buscarPorId(id);
        if (!ocorrencia.pertenceA(moradorId)) {
            throw new AcessoNegadoException("A ocorrencia " + id + " nao pertence ao morador " + moradorId);
        }
        if (ocorrencia.getStatus() != StatusOcorrencia.ABERTA) {
            throw new RegraNegocioException("Somente ocorrencias com status ABERTA podem ser excluidas");
        }
        repository.delete(ocorrencia);
    }

    private static String vazioParaNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
