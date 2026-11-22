package br.com.smartneighborhood.reservas.dto;

import br.com.smartneighborhood.reservas.model.Reserva;
import br.com.smartneighborhood.reservas.model.StatusReserva;

import java.time.LocalDateTime;

public record ReservaResponse(
        Long id,
        Long espacoId,
        String espacoNome,
        Long moradorId,
        LocalDateTime inicio,
        LocalDateTime fim,
        StatusReserva status,
        LocalDateTime criadaEm,
        LocalDateTime canceladaEm
) {
    public static ReservaResponse from(Reserva r) {
        return new ReservaResponse(r.getId(), r.getEspaco().getId(), r.getEspaco().getNome(), r.getMoradorId(),
                r.getInicio(), r.getFim(), r.getStatus(), r.getCriadaEm(), r.getCanceladaEm());
    }
}
