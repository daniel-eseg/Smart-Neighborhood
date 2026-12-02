package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.service.AtividadeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Log de ações (RS-04), só para ADMIN. */
@Controller
public class AtividadeController {

    private final AtividadeService atividadeService;

    public AtividadeController(AtividadeService atividadeService) {
        this.atividadeService = atividadeService;
    }

    @GetMapping("/atividades")
    public String listar(Model model) {
        model.addAttribute("atividades", atividadeService.recentes());
        return "atividades/lista";
    }
}
