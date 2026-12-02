package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.EnqueteForm;
import br.com.smartneighborhood.web.dto.ResultadoOpcao;
import br.com.smartneighborhood.web.model.Enquete;
import br.com.smartneighborhood.web.model.OpcaoEnquete;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.model.Voto;
import br.com.smartneighborhood.web.repository.EnqueteRepository;
import br.com.smartneighborhood.web.repository.VotoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Enquetes (RU-05): criação, voto único e apuração. */
@ExtendWith(MockitoExtension.class)
class EnqueteServiceTest {

    @Mock
    private EnqueteRepository enqueteRepository;

    @Mock
    private VotoRepository votoRepository;

    @Mock
    private AtividadeService atividadeService;

    private EnqueteService service;
    private final Usuario moderador = Fixtures.moderador(4);
    private final Usuario morador = Fixtures.morador(2);

    @BeforeEach
    void setUp() {
        service = new EnqueteService(enqueteRepository, votoRepository, atividadeService, Fixtures.RELOGIO);
    }

    private static EnqueteForm form(String opcoes) {
        EnqueteForm f = new EnqueteForm();
        f.setPergunta("Qual o melhor dia para a festa?");
        f.setEncerraEm(Fixtures.AGORA.plusDays(7));
        f.setOpcoes(opcoes);
        return f;
    }

    /** Enquete aberta com duas opções (ids 11 e 12). */
    private Enquete enqueteAberta() {
        Enquete e = new Enquete("Festa?", null, Fixtures.AGORA.plusDays(3), moderador, Fixtures.AGORA);
        e.setId(1L);
        e.adicionarOpcao("Sábado");
        e.adicionarOpcao("Domingo");
        e.getOpcoes().get(0).setId(11L);
        e.getOpcoes().get(1).setId(12L);
        return e;
    }

    @Test
    @DisplayName("Moderador cria enquete com as opções informadas (uma por linha)")
    void criar_comOpcoesValidas_salva() {
        when(enqueteRepository.save(any(Enquete.class))).thenAnswer(inv -> inv.getArgument(0));

        Enquete e = service.criar(form("Sábado\n\n  Domingo  \r\nFeriado"), moderador);

        assertThat(e.getOpcoes()).extracting(OpcaoEnquete::getTexto).containsExactly("Sábado", "Domingo", "Feriado");
        assertThat(e.getCriadaPor()).isSameAs(moderador);
    }

    @Test
    @DisplayName("Enquete com uma opção só é rejeitada")
    void criar_comUmaOpcao_eRejeitada() {
        assertThatThrownBy(() -> service.criar(form("Sábado"), moderador))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("campo").isEqualTo("opcoes");
        verify(enqueteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Opção repetida (ignorando maiúsculas) é rejeitada")
    void criar_comOpcaoRepetida_eRejeitada() {
        assertThatThrownBy(() -> service.criar(form("Sábado\nsábado"), moderador))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("repetida");
    }

    @Test
    @DisplayName("Morador não cria enquete")
    void criar_porMorador_eNegado() {
        assertThatThrownBy(() -> service.criar(form("A\nB"), morador)).isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    @DisplayName("Morador vota uma vez em enquete aberta")
    void votar_primeiraVez_registraVoto() {
        Enquete e = enqueteAberta();
        when(enqueteRepository.findById(1L)).thenReturn(Optional.of(e));
        when(votoRepository.existsByEnqueteAndUsuario(e, morador)).thenReturn(false);
        when(votoRepository.save(any(Voto.class))).thenAnswer(inv -> inv.getArgument(0));

        Voto voto = service.votar(1L, 12L, morador);

        assertThat(voto.getOpcao().getTexto()).isEqualTo("Domingo");
        assertThat(voto.getUsuario()).isSameAs(morador);
    }

    @Test
    @DisplayName("Segundo voto do mesmo usuário é rejeitado (um voto por usuário)")
    void votar_segundaVez_eRejeitado() {
        Enquete e = enqueteAberta();
        when(enqueteRepository.findById(1L)).thenReturn(Optional.of(e));
        when(votoRepository.existsByEnqueteAndUsuario(e, morador)).thenReturn(true);

        assertThatThrownBy(() -> service.votar(1L, 11L, morador))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já votou");
        verify(votoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Enquete encerrada não aceita voto")
    void votar_emEnqueteEncerrada_eRejeitado() {
        Enquete e = enqueteAberta();
        e.setEncerradaManualmente(true);
        when(enqueteRepository.findById(1L)).thenReturn(Optional.of(e));

        assertThatThrownBy(() -> service.votar(1L, 11L, morador))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("encerrada");
    }

    @Test
    @DisplayName("Resultado mostra votos e percentual de cada opção")
    void resultado_calculaPercentuais() {
        Enquete e = enqueteAberta();
        when(votoRepository.countByEnquete(e)).thenReturn(4L);
        when(votoRepository.countByOpcao(e.getOpcoes().get(0))).thenReturn(3L);
        when(votoRepository.countByOpcao(e.getOpcoes().get(1))).thenReturn(1L);

        List<ResultadoOpcao> resultado = service.resultado(e);

        assertThat(resultado).extracting(ResultadoOpcao::percentual).containsExactly(75, 25);
        assertThat(resultado).extracting(ResultadoOpcao::votos).containsExactly(3L, 1L);
    }
}
