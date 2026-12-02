package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.ReservaForm;
import br.com.smartneighborhood.web.model.Espaco;
import br.com.smartneighborhood.web.model.Reserva;
import br.com.smartneighborhood.web.model.StatusReserva;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.EspacoRepository;
import br.com.smartneighborhood.web.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Reservas de espaços comuns (RU-04) e bloqueio de conflitos (RS-05). */
@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private EspacoRepository espacoRepository;

    @Mock
    private AtividadeService atividadeService;

    private ReservaService service;
    private final Usuario morador = Fixtures.morador(2);
    private final Espaco salao = new Espaco("Salão de Festas", "Salão", 80);
    /** Amanhã, 18h. */
    private final LocalDateTime amanha18h = Fixtures.AGORA.toLocalDate().plusDays(1).atTime(18, 0);

    @BeforeEach
    void setUp() {
        service = new ReservaService(reservaRepository, espacoRepository, atividadeService, Fixtures.RELOGIO);
        salao.setId(1L);
    }

    private static ReservaForm form(LocalDateTime inicio, LocalDateTime fim) {
        ReservaForm f = new ReservaForm();
        f.setEspacoId(1L);
        f.setInicio(inicio);
        f.setFim(fim);
        return f;
    }

    @Test
    @DisplayName("Horário livre: reserva CONFIRMADA")
    void criar_comHorarioLivre_confirma() {
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));
        when(reservaRepository.existeConflito(salao, amanha18h, amanha18h.plusHours(4))).thenReturn(false);
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva r = service.criar(form(amanha18h, amanha18h.plusHours(4)), morador);

        assertThat(r.getStatus()).isEqualTo(StatusReserva.CONFIRMADA);
        assertThat(r.getEspaco()).isSameAs(salao);
        assertThat(r.getMorador()).isSameAs(morador);
    }

    @Test
    @DisplayName("Horário sobreposto a outra reserva confirmada é bloqueado (RS-05)")
    void criar_comConflito_eRejeitada() {
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));
        when(reservaRepository.existeConflito(salao, amanha18h, amanha18h.plusHours(3))).thenReturn(true);

        assertThatThrownBy(() -> service.criar(form(amanha18h, amanha18h.plusHours(3)), morador))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já tem reserva");
        verify(reservaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Término antes do início é rejeitado")
    void criar_comFimAntesDoInicio_eRejeitada() {
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));

        assertThatThrownBy(() -> service.criar(form(amanha18h, amanha18h.minusHours(1)), morador))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("campo").isEqualTo("fim");
    }

    @Test
    @DisplayName("Reserva no passado é rejeitada")
    void criar_noPassado_eRejeitada() {
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));
        LocalDateTime ontem = Fixtures.AGORA.minusDays(1);

        assertThatThrownBy(() -> service.criar(form(ontem, ontem.plusHours(2)), morador))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("passado");
    }

    @Test
    @DisplayName("Duração acima de 8 horas é rejeitada")
    void criar_comMaisDe8Horas_eRejeitada() {
        when(espacoRepository.findById(1L)).thenReturn(Optional.of(salao));

        assertThatThrownBy(() -> service.criar(form(amanha18h, amanha18h.plusHours(9)), morador))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("8 horas");
    }

    @Test
    @DisplayName("Administrador não faz reserva (só MORADOR)")
    void criar_porAdmin_eNegado() {
        assertThatThrownBy(() -> service.criar(form(amanha18h, amanha18h.plusHours(2)), Fixtures.admin(1)))
                .isInstanceOf(AcessoNegadoException.class);
        verify(espacoRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Outro morador não cancela a reserva")
    void cancelar_porOutroMorador_eNegado() {
        Reserva r = new Reserva(salao, morador, amanha18h, amanha18h.plusHours(2), Fixtures.AGORA);
        when(reservaRepository.findById(7L)).thenReturn(Optional.of(r));

        assertThatThrownBy(() -> service.cancelar(7L, Fixtures.morador(3))).isInstanceOf(AcessoNegadoException.class);
        assertThat(r.getStatus()).isEqualTo(StatusReserva.CONFIRMADA);
    }

    @Test
    @DisplayName("O próprio morador cancela antes de começar")
    void cancelar_peloDono_ficaCancelada() {
        Reserva r = new Reserva(salao, morador, amanha18h, amanha18h.plusHours(2), Fixtures.AGORA);
        when(reservaRepository.findById(7L)).thenReturn(Optional.of(r));
        when(reservaRepository.save(r)).thenReturn(r);

        service.cancelar(7L, morador);

        assertThat(r.getStatus()).isEqualTo(StatusReserva.CANCELADA);
        assertThat(r.getCanceladaEm()).isEqualTo(Fixtures.AGORA);
    }

    @Test
    @DisplayName("Reserva já cancelada não pode ser cancelada de novo")
    void cancelar_jaCancelada_eRejeitada() {
        Reserva r = new Reserva(salao, morador, amanha18h, amanha18h.plusHours(2), Fixtures.AGORA);
        r.setStatus(StatusReserva.CANCELADA);
        when(reservaRepository.findById(7L)).thenReturn(Optional.of(r));

        assertThatThrownBy(() -> service.cancelar(7L, morador))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já foi cancelada");
    }
}
