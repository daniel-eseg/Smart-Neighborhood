package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.ReservaForm;
import br.com.smartneighborhood.web.model.Espaco;
import br.com.smartneighborhood.web.model.Reserva;
import br.com.smartneighborhood.web.model.StatusReserva;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.EspacoRepository;
import br.com.smartneighborhood.web.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Reservas de espaços comuns (RU-04) com bloqueio automático de conflitos (RS-05).
 * Regras do reservas-service da Sprint 07: fim depois do início, nada no passado, no máximo 8 horas,
 * só MORADOR ativo reserva, e só o dono (ou um administrador) cancela antes de começar.
 */
@Service
public class ReservaService {

    static final long DURACAO_MAXIMA_HORAS = 8;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ReservaRepository reservaRepository;
    private final EspacoRepository espacoRepository;
    private final AtividadeService atividadeService;
    private final Clock clock;

    public ReservaService(ReservaRepository reservaRepository, EspacoRepository espacoRepository,
                          AtividadeService atividadeService, Clock clock) {
        this.reservaRepository = reservaRepository;
        this.espacoRepository = espacoRepository;
        this.atividadeService = atividadeService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Espaco> espacos() {
        return espacoRepository.findAllByOrderByNomeAsc();
    }

    /** Agenda da comunidade: reservas que ainda não terminaram (confirmadas e canceladas). */
    @Transactional(readOnly = true)
    public List<Reserva> agenda() {
        return reservaRepository.findByFimAfterOrderByInicioAsc(LocalDateTime.now(clock));
    }

    @Transactional(readOnly = true)
    public List<Reserva> minhas(Usuario morador) {
        return reservaRepository.findByMoradorOrderByInicioDesc(morador);
    }

    @Transactional
    public Reserva criar(ReservaForm form, Usuario morador) {
        if (!morador.isMorador()) {
            throw new AcessoNegadoException("Apenas moradores fazem reservas");
        }
        if (!morador.isAtivo()) {
            throw new RegraNegocioException("Sua conta não está ativa");
        }
        Espaco espaco = espacoRepository.findById(form.getEspacoId())
                .orElseThrow(() -> new RegraNegocioException("espacoId", "Espaço não encontrado"));

        LocalDateTime inicio = form.getInicio();
        LocalDateTime fim = form.getFim();
        if (!fim.isAfter(inicio)) {
            throw new RegraNegocioException("fim", "O término deve ser depois do início");
        }
        if (inicio.isBefore(LocalDateTime.now(clock))) {
            throw new RegraNegocioException("inicio", "Não é possível reservar no passado");
        }
        if (Duration.between(inicio, fim).toMinutes() > DURACAO_MAXIMA_HORAS * 60) {
            throw new RegraNegocioException("fim", "A reserva pode durar no máximo " + DURACAO_MAXIMA_HORAS + " horas");
        }
        if (reservaRepository.existeConflito(espaco, inicio, fim)) {
            throw new RegraNegocioException("inicio", "O espaço " + espaco.getNome()
                    + " já tem reserva confirmada nesse horário");
        }

        Reserva salva = reservaRepository.save(new Reserva(espaco, morador, inicio, fim, LocalDateTime.now(clock)));
        atividadeService.registrar(morador.getEmail(), "Reservou " + espaco.getNome() + " de "
                + inicio.format(FORMATO) + " a " + fim.format(FORMATO));
        return salva;
    }

    @Transactional
    public Reserva cancelar(Long id, Usuario usuario) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Reserva " + id + " não encontrada"));
        if (!reserva.pertenceA(usuario) && !usuario.isAdmin()) {
            throw new AcessoNegadoException("Só quem fez a reserva (ou um administrador) pode cancelá-la");
        }
        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new RegraNegocioException("Esta reserva já foi cancelada");
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        if (!reserva.getInicio().isAfter(agora)) {
            throw new RegraNegocioException("Não é possível cancelar uma reserva que já começou");
        }
        reserva.setStatus(StatusReserva.CANCELADA);
        reserva.setCanceladaEm(agora);
        Reserva salva = reservaRepository.save(reserva);
        atividadeService.registrar(usuario.getEmail(), "Cancelou a reserva #" + id + " (" + reserva.getEspaco().getNome() + ")");
        return salva;
    }
}
