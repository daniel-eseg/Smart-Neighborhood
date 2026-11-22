package br.com.smartneighborhood.reservas.service;

import br.com.smartneighborhood.reservas.client.UsuarioClient;
import br.com.smartneighborhood.reservas.client.UsuarioResumo;
import br.com.smartneighborhood.reservas.dto.ReservaRequest;
import br.com.smartneighborhood.reservas.exception.AcessoNegadoException;
import br.com.smartneighborhood.reservas.exception.ConflitoException;
import br.com.smartneighborhood.reservas.exception.NaoEncontradoException;
import br.com.smartneighborhood.reservas.exception.RegraNegocioException;
import br.com.smartneighborhood.reservas.model.Espaco;
import br.com.smartneighborhood.reservas.model.Reserva;
import br.com.smartneighborhood.reservas.model.StatusReserva;
import br.com.smartneighborhood.reservas.repository.EspacoRepository;
import br.com.smartneighborhood.reservas.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Regras de negocio das reservas de espacos comuns (RU-04, RS-05):
 * validacao de horario, verificacao do morador no usuarios-service,
 * deteccao automatica de conflitos e cancelamento.
 */
@Service
public class ReservaService {

    static final Duration DURACAO_MAXIMA = Duration.ofHours(8);

    private final ReservaRepository reservaRepository;
    private final EspacoRepository espacoRepository;
    private final UsuarioClient usuarioClient;
    private final Clock clock;

    public ReservaService(ReservaRepository reservaRepository, EspacoRepository espacoRepository,
                          UsuarioClient usuarioClient, Clock clock) {
        this.reservaRepository = reservaRepository;
        this.espacoRepository = espacoRepository;
        this.usuarioClient = usuarioClient;
        this.clock = clock;
    }

    @Transactional
    public Reserva criar(ReservaRequest req) {
        LocalDateTime agora = LocalDateTime.now(clock);
        validarHorario(req.inicio(), req.fim(), agora);

        Espaco espaco = buscarEspaco(req.espacoId());
        if (!espaco.isAtivo()) {
            throw new RegraNegocioException("O espaco " + espaco.getNome() + " esta indisponivel para reservas");
        }

        // Comunicacao REST com o usuarios-service
        UsuarioResumo morador = usuarioClient.buscarUsuario(req.moradorId());
        if (!morador.ativo()) {
            throw new RegraNegocioException("Usuario " + morador.id() + " esta desativado");
        }
        if (!morador.isMorador()) {
            throw new AcessoNegadoException("Apenas moradores podem reservar espacos");
        }

        boolean conflito = reservaRepository.findByEspacoIdAndStatus(espaco.getId(), StatusReserva.CONFIRMADA)
                .stream()
                .anyMatch(r -> r.sobrepoe(req.inicio(), req.fim()));
        if (conflito) {
            throw new ConflitoException("O espaco " + espaco.getNome() + " ja possui reserva confirmada entre "
                    + req.inicio() + " e " + req.fim());
        }

        return reservaRepository.save(new Reserva(espaco, morador.id(), req.inicio(), req.fim(), agora));
    }

    @Transactional
    public Reserva cancelar(Long id, Long moradorId) {
        Reserva reserva = buscarPorId(id);
        if (!reserva.pertenceA(moradorId)) {
            throw new AcessoNegadoException("Apenas o morador que realizou a reserva pode cancela-la");
        }
        if (!reserva.isConfirmada()) {
            throw new RegraNegocioException("A reserva " + id + " ja esta cancelada");
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        if (!reserva.getInicio().isAfter(agora)) {
            throw new RegraNegocioException("Nao e possivel cancelar uma reserva que ja comecou ou terminou");
        }
        reserva.cancelar(agora);
        return reservaRepository.save(reserva);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listar(Long espacoId, Long moradorId) {
        if (espacoId != null) {
            return reservaRepository.findByEspacoIdOrderByInicioAsc(espacoId);
        }
        if (moradorId != null) {
            return reservaRepository.findByMoradorIdOrderByInicioAsc(moradorId);
        }
        return reservaRepository.findAllByOrderByInicioAsc();
    }

    @Transactional(readOnly = true)
    public Reserva buscarPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Reserva " + id + " nao encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Espaco> listarEspacos() {
        return espacoRepository.findByAtivoTrueOrderByNomeAsc();
    }

    private Espaco buscarEspaco(Long espacoId) {
        return espacoRepository.findById(espacoId)
                .orElseThrow(() -> new NaoEncontradoException("Espaco " + espacoId + " nao encontrado"));
    }

    private static void validarHorario(LocalDateTime inicio, LocalDateTime fim, LocalDateTime agora) {
        if (!fim.isAfter(inicio)) {
            throw new RegraNegocioException("O horario de termino deve ser posterior ao horario de inicio");
        }
        if (!inicio.isAfter(agora)) {
            throw new RegraNegocioException("Nao e possivel reservar um horario no passado");
        }
        if (Duration.between(inicio, fim).compareTo(DURACAO_MAXIMA) > 0) {
            throw new RegraNegocioException("Uma reserva pode durar no maximo " + DURACAO_MAXIMA.toHours() + " horas");
        }
    }
}
