package br.com.smartneighborhood.ocorrencias.dto;

import br.com.smartneighborhood.ocorrencias.model.StatusOcorrencia;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AtualizacaoStatusRequest(
        @NotNull(message = "status e obrigatorio (ABERTA, EM_ANALISE, EM_EXECUCAO ou RESOLVIDA)")
        StatusOcorrencia status,

        @NotNull(message = "adminId e obrigatorio")
        @Positive(message = "adminId deve ser positivo")
        Long adminId
) {
}
