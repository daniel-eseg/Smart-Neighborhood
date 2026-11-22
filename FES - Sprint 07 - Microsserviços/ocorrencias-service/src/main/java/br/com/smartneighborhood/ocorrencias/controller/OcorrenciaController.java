package br.com.smartneighborhood.ocorrencias.controller;

import br.com.smartneighborhood.ocorrencias.dto.AtualizacaoStatusRequest;
import br.com.smartneighborhood.ocorrencias.dto.OcorrenciaRequest;
import br.com.smartneighborhood.ocorrencias.dto.OcorrenciaResponse;
import br.com.smartneighborhood.ocorrencias.model.Ocorrencia;
import br.com.smartneighborhood.ocorrencias.model.StatusOcorrencia;
import br.com.smartneighborhood.ocorrencias.service.OcorrenciaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/ocorrencias")
public class OcorrenciaController {

    private final OcorrenciaService service;

    public OcorrenciaController(OcorrenciaService service) {
        this.service = service;
    }

    @GetMapping
    public List<OcorrenciaResponse> listar(@RequestParam(required = false) Long moradorId,
                                           @RequestParam(required = false) StatusOcorrencia status) {
        return service.listar(moradorId, status).stream().map(OcorrenciaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public OcorrenciaResponse buscar(@PathVariable Long id) {
        return OcorrenciaResponse.from(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<OcorrenciaResponse> registrar(@Valid @RequestBody OcorrenciaRequest req) {
        Ocorrencia criada = service.registrar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.getId()).toUri();
        return ResponseEntity.created(location).body(OcorrenciaResponse.from(criada));
    }

    @PutMapping("/{id}/status")
    public OcorrenciaResponse atualizarStatus(@PathVariable Long id,
                                              @Valid @RequestBody AtualizacaoStatusRequest req) {
        return OcorrenciaResponse.from(service.atualizarStatus(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @RequestParam Long moradorId) {
        service.excluir(id, moradorId);
        return ResponseEntity.noContent().build();
    }
}
