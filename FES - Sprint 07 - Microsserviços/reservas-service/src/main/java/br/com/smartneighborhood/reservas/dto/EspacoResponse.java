package br.com.smartneighborhood.reservas.dto;

import br.com.smartneighborhood.reservas.model.Espaco;

public record EspacoResponse(Long id, String nome, int capacidade) {

    public static EspacoResponse from(Espaco e) {
        return new EspacoResponse(e.getId(), e.getNome(), e.getCapacidade());
    }
}
