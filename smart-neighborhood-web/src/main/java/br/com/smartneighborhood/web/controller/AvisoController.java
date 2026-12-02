package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.dto.AvisoForm;
import br.com.smartneighborhood.web.service.AvisoService;
import br.com.smartneighborhood.web.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** Mural de avisos (RU-01, RU-07): todos leem; administrador e moderador publicam e excluem. */
@Controller
@RequestMapping("/avisos")
public class AvisoController {

    private final AvisoService avisoService;
    private final UsuarioService usuarioService;

    public AvisoController(AvisoService avisoService, UsuarioService usuarioService) {
        this.avisoService = avisoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("avisos", avisoService.listar());
        return "avisos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("aviso", new AvisoForm());
        return "avisos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("aviso") AvisoForm form, BindingResult result,
                         Principal principal, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "avisos/form";
        }
        avisoService.publicar(form, usuarioService.buscarPorEmail(principal.getName()));
        redirect.addFlashAttribute("sucesso", "Aviso publicado.");
        return "redirect:/avisos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        avisoService.excluir(id, usuarioService.buscarPorEmail(principal.getName()));
        redirect.addFlashAttribute("sucesso", "Aviso excluído.");
        return "redirect:/avisos";
    }
}
