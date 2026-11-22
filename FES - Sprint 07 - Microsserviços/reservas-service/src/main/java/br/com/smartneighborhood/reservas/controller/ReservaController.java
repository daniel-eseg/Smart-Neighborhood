package br.com.smartneighborhood.reservas.controller;

import br.com.smartneighborhood.reservas.dto.CancelamentoRequest;
import br.com.smartneighborhood.reservas.dto.ReservaRequest;
import br.com.smartneighborhood.reservas.dto.ReservaResponse;
import br.com.smartneighborhood.reservas.model.Reserva;
import br.com.smartneighborhood.reservas.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReservaResponse> listar(@RequestParam(required = false) Long espacoId,
                                        @RequestParam(required = false) Long moradorId) {
        return service.listar(espacoId, moradorId).stream().map(ReservaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ReservaResponse buscar(@PathVariable Long id) {
        return ReservaResponse.from(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> criar(@Valid @RequestBody ReservaRequest req) {
        Reserva criada = service.criar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.getId()).toUri();
        return ResponseEntity.created(location).body(ReservaResponse.from(criada));
    }

    @PutMapping("/{id}/cancelamento")
    public ReservaResponse cancelar(@PathVariable Long id, @Valid @RequestBody CancelamentoRequest req) {
        return ReservaResponse.from(service.cancelar(id, req.moradorId()));
    }
}
