package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.dto.EnqueteForm;
import br.com.smartneighborhood.web.model.Enquete;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.service.EnqueteService;
import br.com.smartneighborhood.web.service.RegraNegocioException;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Enquetes (RU-05): administrador e moderador criam; todos os usuários ativos votam uma vez. */
@Controller
@RequestMapping("/enquetes")
public class EnqueteController {

    private final EnqueteService enqueteService;
    private final UsuarioService usuarioService;
    private final Clock clock;

    public EnqueteController(EnqueteService enqueteService, UsuarioService usuarioService, Clock clock) {
        this.enqueteService = enqueteService;
        this.usuarioService = usuarioService;
        this.clock = clock;
    }

    @GetMapping
    public String listar(Model model) {
        List<Enquete> enquetes = enqueteService.listar();
        Map<Long, Boolean> abertas = new HashMap<>();
        enquetes.forEach(e -> abertas.put(e.getId(), enqueteService.estaAberta(e)));
        model.addAttribute("enquetes", enquetes);
        model.addAttribute("abertas", abertas);
        return "enquetes/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        EnqueteForm form = new EnqueteForm();
        form.setEncerraEm(LocalDateTime.now(clock).plusDays(7).truncatedTo(ChronoUnit.HOURS));
        model.addAttribute("enquete", form);
        return "enquetes/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("enquete") EnqueteForm form, BindingResult result,
                         Principal principal, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "enquetes/form";
        }
        try {
            Enquete salva = enqueteService.criar(form, usuarioService.buscarPorEmail(principal.getName()));
            redirect.addFlashAttribute("sucesso", "Enquete criada.");
            return "redirect:/enquetes/" + salva.getId();
        } catch (RegraNegocioException e) {
            ErrosFormulario.registrar(result, e);
            return "enquetes/form";
        }
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Principal principal, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
        Enquete enquete = enqueteService.buscar(id);
        model.addAttribute("enquete", enquete);
        model.addAttribute("aberta", enqueteService.estaAberta(enquete));
        model.addAttribute("resultado", enqueteService.resultado(enquete));
        model.addAttribute("totalVotos", enqueteService.totalVotos(enquete));
        model.addAttribute("meuVoto", enqueteService.votoDe(enquete, usuario).orElse(null));
        return "enquetes/detalhe";
    }

    @PostMapping("/{id}/votar")
    public String votar(@PathVariable Long id, @RequestParam(required = false) Long opcaoId,
                        Principal principal, RedirectAttributes redirect) {
        try {
            enqueteService.votar(id, opcaoId, usuarioService.buscarPorEmail(principal.getName()));
            redirect.addFlashAttribute("sucesso", "Voto registrado. Obrigado por participar!");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/enquetes/" + id;
    }

    @PostMapping("/{id}/encerrar")
    public String encerrar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            enqueteService.encerrar(id, usuarioService.buscarPorEmail(principal.getName()));
            redirect.addFlashAttribute("sucesso", "Enquete encerrada.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/enquetes/" + id;
    }
}
