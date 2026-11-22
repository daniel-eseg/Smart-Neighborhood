package br.com.smartneighborhood.reservas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

/** Datas no formato ISO-8601, ex.: "2026-12-20T18:00:00". */
public record ReservaRequest(
        @NotNull(message = "espacoId e obrigatorio")
        @Positive(message = "espacoId deve ser positivo")
        Long espacoId,

        @NotNull(message = "moradorId e obrigatorio")
        @Positive(message = "moradorId deve ser positivo")
        Long moradorId,

        @NotNull(message = "inicio e obrigatorio (ex.: 2026-12-20T18:00:00)")
        LocalDateTime inicio,

        @NotNull(message = "fim e obrigatorio (ex.: 2026-12-20T22:00:00)")
        LocalDateTime fim
) {
}
