package br.com.smartneighborhood.ocorrencias.dto;

import br.com.smartneighborhood.ocorrencias.model.Ocorrencia;
import br.com.smartneighborhood.ocorrencias.model.StatusOcorrencia;

import java.time.LocalDateTime;

public record OcorrenciaResponse(
        Long id,
        String descricao,
        String foto,
        String localizacao,
        StatusOcorrencia status,
        Long moradorId,
        Long atualizadoPorAdminId,
        LocalDateTime criadaEm,
        LocalDateTime atualizadaEm
) {
    public static OcorrenciaResponse from(Ocorrencia o) {
        return new OcorrenciaResponse(o.getId(), o.getDescricao(), o.getFoto(), o.getLocalizacao(),
                o.getStatus(), o.getMoradorId(), o.getAtualizadoPorAdminId(), o.getCriadaEm(), o.getAtualizadaEm());
    }
}
