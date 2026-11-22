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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReservaService - reservas de espacos comuns")
class ReservaServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-12T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime AGORA = LocalDateTime.now(CLOCK);
    private static final LocalDateTime DIA_20_18H = LocalDateTime.of(2026, 12, 20, 18, 0);
    private static final LocalDateTime DIA_20_22H = LocalDateTime.of(2026, 12, 20, 22, 0);

    private static final UsuarioResumo CARLOS = new UsuarioResumo(2L, "Carlos Shine", "MORADOR", true);

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private EspacoRepository espacoRepository;

    @Mock
    private UsuarioClient usuarioClient;

    private ReservaService service;
    private Espaco salao;

    @BeforeEach
    void setUp() {
        service = new ReservaService(reservaRepository, espacoRepository, usuarioClient, CLOCK);
        salao = new Espaco("Salao de Festas", 80);
        salao.setId(1L);
    }

    private Reserva reservaExistente(Long id, Long moradorId, LocalDateTime inicio, LocalDateTime fim) {
        Reserva r = new Reserva(salao, moradorId, inicio, fim, AGORA.minusDays(2));
        r.setId(id);
        return r;
    }

    @Test
    @DisplayName("Reservar espaco em horario livre deve gerar reserva CONFIRMADA")
    void criar_comHorarioLivre_deveConfirmarReserva() {
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));
        when(usuarioClient.buscarUsuario(2L)).thenReturn(CARLOS);
        when(reservaRepository.findByEspacoIdAndStatus(1L, StatusReserva.CONFIRMADA)).thenReturn(List.of());
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva criada = service.criar(new ReservaRequest(1L, 2L, DIA_20_18H, DIA_20_22H));

        assertThat(criada.getStatus()).isEqualTo(StatusReserva.CONFIRMADA);
        assertThat(criada.getEspaco().getNome()).isEqualTo("Salao de Festas");
        assertThat(criada.getMoradorId()).isEqualTo(2L);
        assertThat(criada.getCriadaEm()).isEqualTo(AGORA);
    }

    @Test
    @DisplayName("Reservar espaco em horario sobreposto a reserva confirmada deve gerar conflito")
    void criar_comHorarioSobreposto_deveLancarConflito() {
        Reserva doAlex = reservaExistente(5L, 3L, DIA_20_18H.plusHours(2), DIA_20_22H.plusHours(1)); // 20h-23h
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));
        when(usuarioClient.buscarUsuario(2L)).thenReturn(CARLOS);
        when(reservaRepository.findByEspacoIdAndStatus(1L, StatusReserva.CONFIRMADA)).thenReturn(List.of(doAlex));

        assertThatThrownBy(() -> service.criar(new ReservaRequest(1L, 2L, DIA_20_18H, DIA_20_22H)))
                .isInstanceOf(ConflitoException.class)
                .hasMessageContaining("Salao de Festas");
        verify(reservaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Horario que comeca exatamente quando outro termina nao e conflito")
    void criar_comHorarioAdjacente_devePermitir() {
        Reserva anterior = reservaExistente(5L, 3L, DIA_20_18H.minusHours(4), DIA_20_18H); // 14h-18h
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));
        when(usuarioClient.buscarUsuario(2L)).thenReturn(CARLOS);
        when(reservaRepository.findByEspacoIdAndStatus(1L, StatusReserva.CONFIRMADA)).thenReturn(List.of(anterior));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva criada = service.criar(new ReservaRequest(1L, 2L, DIA_20_18H, DIA_20_22H));

        assertThat(criada.getStatus()).isEqualTo(StatusReserva.CONFIRMADA);
    }

    @Test
    @DisplayName("Reserva com termino antes do inicio deve ser rejeitada sem consultar outros servicos")
    void criar_comFimAntesDoInicio_deveSerRejeitada() {
        assertThatThrownBy(() -> service.criar(new ReservaRequest(1L, 2L, DIA_20_22H, DIA_20_18H)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("termino");
        verifyNoInteractions(usuarioClient, reservaRepository);
    }

    @Test
    @DisplayName("Reserva para horario no passado deve ser rejeitada")
    void criar_noPassado_deveSerRejeitada() {
        LocalDateTime ontem = AGORA.minusDays(1);

        assertThatThrownBy(() -> service.criar(new ReservaRequest(1L, 2L, ontem, ontem.plusHours(2))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("passado");
        verifyNoInteractions(usuarioClient, reservaRepository);
    }

    @Test
    @DisplayName("Reserva com mais de 8 horas de duracao deve ser rejeitada")
    void criar_comDuracaoAcimaDoLimite_deveSerRejeitada() {
        assertThatThrownBy(() -> service.criar(new ReservaRequest(1L, 2L, DIA_20_18H, DIA_20_18H.plusHours(9))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("8 horas");
    }

    @Test
    @DisplayName("Reserva para espaco inexistente deve lancar NaoEncontradoException")
    void criar_paraEspacoInexistente_deveLancarNaoEncontrado() {
        when(espacoRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(new ReservaRequest(42L, 2L, DIA_20_18H, DIA_20_22H)))
                .isInstanceOf(NaoEncontradoException.class)
                .hasMessage("Espaco 42 nao encontrado");
        verifyNoInteractions(usuarioClient);
    }

    @Test
    @DisplayName("Administrador nao pode reservar espaco (apenas moradores)")
    void criar_porAdmin_deveLancarAcessoNegado() {
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));
        when(usuarioClient.buscarUsuario(1L)).thenReturn(new UsuarioResumo(1L, "Admin", "ADMIN", true));

        assertThatThrownBy(() -> service.criar(new ReservaRequest(1L, 1L, DIA_20_18H, DIA_20_22H)))
                .isInstanceOf(AcessoNegadoException.class);
        verify(reservaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Morador que fez a reserva deve conseguir cancela-la")
    void cancelar_peloProprioMorador_deveMudarStatusParaCancelada() {
        Reserva minha = reservaExistente(7L, 2L, DIA_20_18H, DIA_20_22H);
        when(reservaRepository.findById(7L)).thenReturn(Optional.of(minha));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva cancelada = service.cancelar(7L, 2L);

        assertThat(cancelada.getStatus()).isEqualTo(StatusReserva.CANCELADA);
        assertThat(cancelada.getCanceladaEm()).isEqualTo(AGORA);
    }

    @Test
    @DisplayName("Morador nao pode cancelar reserva feita por outro morador")
    void cancelar_porOutroMorador_deveLancarAcessoNegado() {
        Reserva doCarlos = reservaExistente(7L, 2L, DIA_20_18H, DIA_20_22H);
        when(reservaRepository.findById(7L)).thenReturn(Optional.of(doCarlos));

        assertThatThrownBy(() -> service.cancelar(7L, 3L)).isInstanceOf(AcessoNegadoException.class);
        assertThat(doCarlos.getStatus()).isEqualTo(StatusReserva.CONFIRMADA);
        verify(reservaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Cancelar reserva ja cancelada deve ser rejeitado")
    void cancelar_reservaJaCancelada_deveSerRejeitada() {
        Reserva cancelada = reservaExistente(8L, 2L, DIA_20_18H, DIA_20_22H);
        cancelada.cancelar(AGORA.minusHours(3));
        when(reservaRepository.findById(8L)).thenReturn(Optional.of(cancelada));

        assertThatThrownBy(() -> service.cancelar(8L, 2L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("ja esta cancelada");
        verify(reservaRepository, never()).save(any());
    }
}
