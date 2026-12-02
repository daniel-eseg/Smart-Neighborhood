package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.dto.ReservaForm;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.service.RegraNegocioException;
import br.com.smartneighborhood.web.service.ReservaService;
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

/** Espaços comuns e reservas (RU-04, RS-05). */
@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final UsuarioService usuarioService;

    public ReservaController(ReservaService reservaService, UsuarioService usuarioService) {
        this.reservaService = reservaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String agenda(Principal principal, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
        model.addAttribute("usuario", usuario);
        model.addAttribute("espacos", reservaService.espacos());
        model.addAttribute("agenda", reservaService.agenda());
        if (usuario.isMorador()) {
            model.addAttribute("minhas", reservaService.minhas(usuario));
        }
        return "reservas/lista";
    }

    @GetMapping("/nova")
    public String nova(@RequestParam(required = false) Long espacoId, Model model) {
        ReservaForm form = new ReservaForm();
        form.setEspacoId(espacoId);
        model.addAttribute("reserva", form);
        return prepararFormulario(model);
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("reserva") ReservaForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                reservaService.criar(form, usuarioService.buscarPorEmail(principal.getName()));
                redirect.addFlashAttribute("sucesso", "Reserva confirmada.");
                return "redirect:/reservas";
            } catch (RegraNegocioException e) {
                ErrosFormulario.registrar(result, e);
            }
        }
        return prepararFormulario(model);
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            reservaService.cancelar(id, usuarioService.buscarPorEmail(principal.getName()));
            redirect.addFlashAttribute("sucesso", "Reserva cancelada.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/reservas";
    }

    private String prepararFormulario(Model model) {
        model.addAttribute("espacos", reservaService.espacos());
        model.addAttribute("agenda", reservaService.agenda());
        return "reservas/form";
    }
}
