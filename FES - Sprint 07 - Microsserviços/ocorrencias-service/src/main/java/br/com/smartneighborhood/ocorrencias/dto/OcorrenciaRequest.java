package br.com.smartneighborhood.ocorrencias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record OcorrenciaRequest(
        @NotBlank(message = "descricao e obrigatoria")
        @Size(min = 5, max = 500, message = "descricao deve ter entre 5 e 500 caracteres")
        String descricao,

        @Size(max = 255, message = "foto deve ter no maximo 255 caracteres")
        String foto,

        @Size(max = 255, message = "localizacao deve ter no maximo 255 caracteres")
        String localizacao,

        @NotNull(message = "moradorId e obrigatorio")
        @Positive(message = "moradorId deve ser positivo")
        Long moradorId
) {
}
