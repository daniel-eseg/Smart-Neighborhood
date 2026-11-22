package br.com.smartneighborhood.reservas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CancelamentoRequest(
        @NotNull(message = "moradorId e obrigatorio")
        @Positive(message = "moradorId deve ser positivo")
        Long moradorId
) {
}
