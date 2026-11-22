package br.com.smartneighborhood.ocorrencias.service;

import br.com.smartneighborhood.ocorrencias.client.UsuarioClient;
import br.com.smartneighborhood.ocorrencias.client.UsuarioResumo;
import br.com.smartneighborhood.ocorrencias.dto.AtualizacaoStatusRequest;
import br.com.smartneighborhood.ocorrencias.dto.OcorrenciaRequest;
import br.com.smartneighborhood.ocorrencias.exception.AcessoNegadoException;
import br.com.smartneighborhood.ocorrencias.exception.RegraNegocioException;
import br.com.smartneighborhood.ocorrencias.exception.ServicoIndisponivelException;
import br.com.smartneighborhood.ocorrencias.exception.UsuarioNaoEncontradoException;
import br.com.smartneighborhood.ocorrencias.model.Ocorrencia;
import br.com.smartneighborhood.ocorrencias.model.StatusOcorrencia;
import br.com.smartneighborhood.ocorrencias.repository.OcorrenciaRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OcorrenciaService - registro e acompanhamento de ocorrencias")
class OcorrenciaServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-12T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime AGORA = LocalDateTime.now(CLOCK);

    private static final UsuarioResumo ADMIN = new UsuarioResumo(1L, "Administrador do Bairro", "ADMIN", true);
    private static final UsuarioResumo CARLOS = new UsuarioResumo(2L, "Carlos Shine", "MORADOR", true);

    @Mock
    private OcorrenciaRepository repository;

    @Mock
    private UsuarioClient usuarioClient;

    private OcorrenciaService service;

    @BeforeEach
    void setUp() {
        service = new OcorrenciaService(repository, usuarioClient, CLOCK);
    }

    private static Ocorrencia ocorrencia(Long id, Long moradorId, StatusOcorrencia status) {
        Ocorrencia o = new Ocorrencia("Lampada queimada na rua", null, "Rua das Flores", moradorId, AGORA.minusDays(1));
        o.setId(id);
        if (status != StatusOcorrencia.ABERTA) {
            o.alterarStatus(status, 1L, AGORA.minusHours(1));
        }
        return o;
    }

    @Test
    @DisplayName("Registrar ocorrencia por morador valido deve criar com status ABERTA")
    void registrar_comMoradorValido_deveCriarComStatusAberta() {
        when(usuarioClient.buscarUsuario(2L)).thenReturn(CARLOS);
        when(repository.save(any(Ocorrencia.class))).thenAnswer(inv -> inv.getArgument(0));

        Ocorrencia criada = service.registrar(
                new OcorrenciaRequest(" Vazamento na rua ", "foto1.jpg", "Rua das Flores, 10", 2L));

        assertThat(criada.getStatus()).isEqualTo(StatusOcorrencia.ABERTA);
        assertThat(criada.getDescricao()).isEqualTo("Vazamento na rua");
        assertThat(criada.getMoradorId()).isEqualTo(2L);
        assertThat(criada.getCriadaEm()).isEqualTo(AGORA);
    }

    @Test
    @DisplayName("Registrar ocorrencia com usuario ADMIN deve ser negado")
    void registrar_comUsuarioAdmin_deveLancarAcessoNegado() {
        when(usuarioClient.buscarUsuario(1L)).thenReturn(ADMIN);

        assertThatThrownBy(() -> service.registrar(new OcorrenciaRequest("Buraco na calcada", null, null, 1L)))
                .isInstanceOf(AcessoNegadoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Registrar ocorrencia para morador inexistente no usuarios-service deve ser rejeitado")
    void registrar_quandoMoradorNaoExiste_deveRejeitar() {
        when(usuarioClient.buscarUsuario(99L)).thenThrow(new UsuarioNaoEncontradoException(99L));

        assertThatThrownBy(() -> service.registrar(new OcorrenciaRequest("Buraco na calcada", null, null, 99L)))
                .isInstanceOf(UsuarioNaoEncontradoException.class)
                .hasMessageContaining("99");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Registrar ocorrencia com usuarios-service fora do ar deve sinalizar servico indisponivel")
    void registrar_quandoUsuariosServiceIndisponivel_deveLancarServicoIndisponivel() {
        when(usuarioClient.buscarUsuario(2L)).thenThrow(new ServicoIndisponivelException("timeout"));

        assertThatThrownBy(() -> service.registrar(new OcorrenciaRequest("Buraco na calcada", null, null, 2L)))
                .isInstanceOf(ServicoIndisponivelException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Admin deve conseguir avancar o status de ABERTA para EM_ANALISE")
    void atualizarStatus_porAdmin_deveAvancarStatus() {
        Ocorrencia aberta = ocorrencia(10L, 2L, StatusOcorrencia.ABERTA);
        when(repository.findById(10L)).thenReturn(Optional.of(aberta));
        when(usuarioClient.buscarUsuario(1L)).thenReturn(ADMIN);
        when(repository.save(any(Ocorrencia.class))).thenAnswer(inv -> inv.getArgument(0));

        Ocorrencia atualizada = service.atualizarStatus(10L,
                new AtualizacaoStatusRequest(StatusOcorrencia.EM_ANALISE, 1L));

        assertThat(atualizada.getStatus()).isEqualTo(StatusOcorrencia.EM_ANALISE);
        assertThat(atualizada.getAtualizadoPorAdminId()).isEqualTo(1L);
        assertThat(atualizada.getAtualizadaEm()).isEqualTo(AGORA);
    }

    @Test
    @DisplayName("Ocorrencia RESOLVIDA nao pode ter o status alterado")
    void atualizarStatus_deOcorrenciaResolvida_deveSerRejeitado() {
        Ocorrencia resolvida = ocorrencia(11L, 2L, StatusOcorrencia.RESOLVIDA);
        when(repository.findById(11L)).thenReturn(Optional.of(resolvida));
        when(usuarioClient.buscarUsuario(1L)).thenReturn(ADMIN);

        assertThatThrownBy(() -> service.atualizarStatus(11L,
                new AtualizacaoStatusRequest(StatusOcorrencia.EM_ANALISE, 1L)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RESOLVIDA");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Status nao pode retroceder (EM_EXECUCAO -> ABERTA)")
    void atualizarStatus_retrocedendo_deveSerRejeitado() {
        Ocorrencia emExecucao = ocorrencia(12L, 2L, StatusOcorrencia.EM_EXECUCAO);
        when(repository.findById(12L)).thenReturn(Optional.of(emExecucao));
        when(usuarioClient.buscarUsuario(1L)).thenReturn(ADMIN);

        assertThatThrownBy(() -> service.atualizarStatus(12L,
                new AtualizacaoStatusRequest(StatusOcorrencia.ABERTA, 1L)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("EM_EXECUCAO -> ABERTA");
        assertThat(emExecucao.getStatus()).isEqualTo(StatusOcorrencia.EM_EXECUCAO);
    }

    @Test
    @DisplayName("Morador nao pode alterar status de ocorrencia")
    void atualizarStatus_porMorador_deveLancarAcessoNegado() {
        when(repository.findById(10L)).thenReturn(Optional.of(ocorrencia(10L, 2L, StatusOcorrencia.ABERTA)));
        when(usuarioClient.buscarUsuario(2L)).thenReturn(CARLOS);

        assertThatThrownBy(() -> service.atualizarStatus(10L,
                new AtualizacaoStatusRequest(StatusOcorrencia.RESOLVIDA, 2L)))
                .isInstanceOf(AcessoNegadoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Morador nao pode excluir ocorrencia registrada por outro morador")
    void excluir_ocorrenciaDeOutroMorador_deveSerRejeitado() {
        Ocorrencia doCarlos = ocorrencia(13L, 2L, StatusOcorrencia.ABERTA);
        when(repository.findById(13L)).thenReturn(Optional.of(doCarlos));

        assertThatThrownBy(() -> service.excluir(13L, 3L)).isInstanceOf(AcessoNegadoException.class);
        verify(repository, never()).delete(any());
    }
}
