package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.service.AvisoService;
import br.com.smartneighborhood.web.service.EnqueteService;
import br.com.smartneighborhood.web.service.PainelService;
import br.com.smartneighborhood.web.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

/** Página inicial: avisos recentes, enquetes abertas e indicadores (RS-08). */
@Controller
public class PainelController {

    private final UsuarioService usuarioService;
    private final PainelService painelService;
    private final AvisoService avisoService;
    private final EnqueteService enqueteService;

    public PainelController(UsuarioService usuarioService, PainelService painelService,
                            AvisoService avisoService, EnqueteService enqueteService) {
        this.usuarioService = usuarioService;
        this.painelService = painelService;
        this.avisoService = avisoService;
        this.enqueteService = enqueteService;
    }

    @GetMapping("/")
    public String painel(Principal principal, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
        model.addAttribute("usuario", usuario);
        model.addAttribute("avisosRecentes", avisoService.recentes());
        model.addAttribute("enquetesAbertas", enqueteService.listar().stream().filter(enqueteService::estaAberta).toList());
        model.addAttribute("reservasFuturas", painelService.reservasFuturas());
        if (usuario.isMorador()) {
            model.addAttribute("minhasOcorrenciasEmAberto", painelService.minhasOcorrenciasEmAberto(usuario));
        } else {
            model.addAttribute("moradoresAtivos", painelService.moradoresAtivos());
            model.addAttribute("contasPendentes", painelService.contasPendentes());
            model.addAttribute("ocorrenciasEmAberto", painelService.ocorrenciasEmAberto());
            model.addAttribute("ocorrenciasPorStatus", painelService.ocorrenciasPorStatus());
        }
        return "painel";
    }
}
