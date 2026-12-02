package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.dto.UsuarioForm;
import br.com.smartneighborhood.web.service.RegraNegocioException;
import br.com.smartneighborhood.web.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/** Tela de login (o POST /login é do Spring Security), cadastro público de morador (RU-10) e página 403. */
@Controller
public class AutenticacaoController {

    private final UsuarioService usuarioService;

    public AutenticacaoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("usuario", new UsuarioForm());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("usuario") UsuarioForm form, BindingResult result) {
        if (result.hasErrors()) {
            return "cadastro";
        }
        try {
            usuarioService.autoCadastrar(form);
        } catch (RegraNegocioException e) {
            ErrosFormulario.registrar(result, e);
            return "cadastro";
        }
        return "redirect:/login?cadastrado";
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado() {
        return "acesso-negado";
    }
}
