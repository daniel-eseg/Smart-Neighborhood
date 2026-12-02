package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.OcorrenciaForm;
import br.com.smartneighborhood.web.dto.StatusOcorrenciaForm;
import br.com.smartneighborhood.web.model.CategoriaOcorrencia;
import br.com.smartneighborhood.web.model.Ocorrencia;
import br.com.smartneighborhood.web.model.StatusOcorrencia;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.OcorrenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Registro e fluxo de status das ocorrências (RU-02, RU-03). */
@ExtendWith(MockitoExtension.class)
class OcorrenciaServiceTest {

    @Mock
    private OcorrenciaRepository repository;

    @Mock
    private AtividadeService atividadeService;

    private OcorrenciaService service;
    private final Usuario morador = Fixtures.morador(2);
    private final Usuario admin = Fixtures.admin(1);

    @BeforeEach
    void setUp() {
        service = new OcorrenciaService(repository, atividadeService, Fixtures.RELOGIO);
    }

    private static OcorrenciaForm form() {
        OcorrenciaForm f = new OcorrenciaForm();
        f.setTitulo(" Poste apagado ");
        f.setCategoria(CategoriaOcorrencia.ILUMINACAO);
        f.setDescricao("O poste da esquina está apagado.");
        f.setLocalizacao("Rua das Flores, 10");
        return f;
    }

    private Ocorrencia ocorrencia(StatusOcorrencia status) {
        Ocorrencia o = new Ocorrencia("Buraco", "Buraco na rua", "Av. Principal", CategoriaOcorrencia.VIA_PUBLICA,
                morador, Fixtures.AGORA.minusDays(1));
        o.setId(10L);
        o.setStatus(status);
        return o;
    }

    private static StatusOcorrenciaForm statusForm(StatusOcorrencia status) {
        StatusOcorrenciaForm f = new StatusOcorrenciaForm();
        f.setStatus(status);
        f.setResposta("Equipe agendada");
        return f;
    }

    @Test
    @DisplayName("Morador registra ocorrência, que nasce ABERTA com a data atual")
    void registrar_porMorador_criaAberta() {
        when(repository.save(any(Ocorrencia.class))).thenAnswer(inv -> inv.getArgument(0));

        Ocorrencia nova = service.registrar(form(), morador);

        assertThat(nova.getStatus()).isEqualTo(StatusOcorrencia.ABERTA);
        assertThat(nova.getTitulo()).isEqualTo("Poste apagado");
        assertThat(nova.getAutor()).isSameAs(morador);
        assertThat(nova.getCriadaEm()).isEqualTo(Fixtures.AGORA);
    }

    @Test
    @DisplayName("Administrador não registra ocorrência (403)")
    void registrar_porAdmin_eNegado() {
        assertThatThrownBy(() -> service.registrar(form(), admin)).isInstanceOf(AcessoNegadoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Administrador avança ABERTA -> EM_ANALISE e a resposta fica registrada")
    void atualizarStatus_porAdmin_avanca() {
        Ocorrencia o = ocorrencia(StatusOcorrencia.ABERTA);
        when(repository.findById(10L)).thenReturn(Optional.of(o));
        when(repository.save(o)).thenReturn(o);

        service.atualizarStatus(10L, statusForm(StatusOcorrencia.EM_ANALISE), admin);

        assertThat(o.getStatus()).isEqualTo(StatusOcorrencia.EM_ANALISE);
        assertThat(o.getAtualizadaPor()).isSameAs(admin);
        assertThat(o.getAtualizadaEm()).isEqualTo(Fixtures.AGORA);
        assertThat(o.getRespostaAdmin()).isEqualTo("Equipe agendada");
    }

    @Test
    @DisplayName("Status não pode retroceder (EM_EXECUCAO -> ABERTA)")
    void atualizarStatus_retrocedendo_eRejeitado() {
        Ocorrencia o = ocorrencia(StatusOcorrencia.EM_EXECUCAO);
        when(repository.findById(10L)).thenReturn(Optional.of(o));

        assertThatThrownBy(() -> service.atualizarStatus(10L, statusForm(StatusOcorrencia.ABERTA), admin))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Transição inválida");
        assertThat(o.getStatus()).isEqualTo(StatusOcorrencia.EM_EXECUCAO);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Ocorrência RESOLVIDA não pode mais ser alterada")
    void atualizarStatus_deResolvida_eRejeitado() {
        when(repository.findById(10L)).thenReturn(Optional.of(ocorrencia(StatusOcorrencia.RESOLVIDA)));

        assertThatThrownBy(() -> service.atualizarStatus(10L, statusForm(StatusOcorrencia.RESOLVIDA), admin))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("resolvida");
    }

    @Test
    @DisplayName("Moderador não altera status (só ADMIN)")
    void atualizarStatus_porModerador_eNegado() {
        assertThatThrownBy(() -> service.atualizarStatus(10L, statusForm(StatusOcorrencia.EM_ANALISE), Fixtures.moderador(4)))
                .isInstanceOf(AcessoNegadoException.class);
        verify(repository, never()).findById(any());
    }

    @Test
    @DisplayName("Morador não abre a ocorrência de outro morador")
    void buscarPara_ocorrenciaDeOutroMorador_eNegado() {
        when(repository.findById(10L)).thenReturn(Optional.of(ocorrencia(StatusOcorrencia.ABERTA)));

        assertThatThrownBy(() -> service.buscarPara(10L, Fixtures.morador(3))).isInstanceOf(AcessoNegadoException.class);
    }
}
