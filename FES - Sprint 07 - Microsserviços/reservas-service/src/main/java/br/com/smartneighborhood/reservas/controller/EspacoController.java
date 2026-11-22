package br.com.smartneighborhood.reservas.controller;

import br.com.smartneighborhood.reservas.dto.EspacoResponse;
import br.com.smartneighborhood.reservas.service.ReservaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/espacos")
public class EspacoController {

    private final ReservaService service;

    public EspacoController(ReservaService service) {
        this.service = service;
    }

    @GetMapping
    public List<EspacoResponse> listar() {
        return service.listarEspacos().stream().map(EspacoResponse::from).toList();
    }
}
