package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.model.StatusOcorrencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Regras do fluxo de status, isoladas no enum. */
class StatusOcorrenciaTest {

    @Test
    @DisplayName("Status pode avançar e pular etapas")
    void podeAvancar_paraFrente() {
        assertThat(StatusOcorrencia.ABERTA.podeAvancarPara(StatusOcorrencia.EM_ANALISE)).isTrue();
        assertThat(StatusOcorrencia.ABERTA.podeAvancarPara(StatusOcorrencia.RESOLVIDA)).isTrue();
    }

    @Test
    @DisplayName("Status não volta, não repete e RESOLVIDA é final")
    void naoPodeVoltarNemRepetir() {
        assertThat(StatusOcorrencia.EM_EXECUCAO.podeAvancarPara(StatusOcorrencia.EM_ANALISE)).isFalse();
        assertThat(StatusOcorrencia.EM_ANALISE.podeAvancarPara(StatusOcorrencia.EM_ANALISE)).isFalse();
        assertThat(StatusOcorrencia.RESOLVIDA.podeAvancarPara(StatusOcorrencia.RESOLVIDA)).isFalse();
        assertThat(StatusOcorrencia.RESOLVIDA.isFinal()).isTrue();
    }
}
