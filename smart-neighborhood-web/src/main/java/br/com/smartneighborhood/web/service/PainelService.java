package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.model.StatusConta;
import br.com.smartneighborhood.web.model.StatusOcorrencia;
import br.com.smartneighborhood.web.model.StatusReserva;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.OcorrenciaRepository;
import br.com.smartneighborhood.web.repository.ReservaRepository;
import br.com.smartneighborhood.web.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

/** Indicadores da página inicial (visão administrativa, RS-08). */
@Service
public class PainelService {

    private final UsuarioRepository usuarioRepository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final ReservaRepository reservaRepository;
    private final Clock clock;

    public PainelService(UsuarioRepository usuarioRepository, OcorrenciaRepository ocorrenciaRepository,
                         ReservaRepository reservaRepository, Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.reservaRepository = reservaRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public long moradoresAtivos() {
        return usuarioRepository.countByStatus(StatusConta.ATIVA);
    }

    @Transactional(readOnly = true)
    public long contasPendentes() {
        return usuarioRepository.countByStatus(StatusConta.PENDENTE);
    }

    /** Quantidade de ocorrências em cada status, na ordem do fluxo. */
    @Transactional(readOnly = true)
    public Map<StatusOcorrencia, Long> ocorrenciasPorStatus() {
        Map<StatusOcorrencia, Long> mapa = new EnumMap<>(StatusOcorrencia.class);
        for (StatusOcorrencia s : StatusOcorrencia.values()) {
            mapa.put(s, ocorrenciaRepository.countByStatus(s));
        }
        return mapa;
    }

    @Transactional(readOnly = true)
    public long ocorrenciasEmAberto() {
        return ocorrenciaRepository.count() - ocorrenciaRepository.countByStatus(StatusOcorrencia.RESOLVIDA);
    }

    @Transactional(readOnly = true)
    public long minhasOcorrenciasEmAberto(Usuario morador) {
        return ocorrenciaRepository.countByAutorAndStatusNot(morador, StatusOcorrencia.RESOLVIDA);
    }

    @Transactional(readOnly = true)
    public long reservasFuturas() {
        return reservaRepository.countByStatusAndFimAfter(StatusReserva.CONFIRMADA, LocalDateTime.now(clock));
    }
}
