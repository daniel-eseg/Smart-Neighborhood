package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.dto.UsuarioForm;
import br.com.smartneighborhood.web.model.Perfil;
import br.com.smartneighborhood.web.model.Usuario;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** Gestão de usuários (só ADMIN): cadastrar, aprovar contas pendentes (RU-10), desativar e reativar. */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Principal principal, Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("pendentes", usuarioService.pendentes());
        model.addAttribute("eu", usuarioService.buscarPorEmail(principal.getName()));
        return "usuarios/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("usuario", new UsuarioForm());
        model.addAttribute("perfis", Perfil.values());
        return "usuarios/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("usuario") UsuarioForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Usuario novo = usuarioService.cadastrarPeloAdmin(form, usuarioService.buscarPorEmail(principal.getName()));
                redirect.addFlashAttribute("sucesso", novo.getNome() + " cadastrado(a) como " + novo.getPerfil().getDescricao() + ".");
                return "redirect:/usuarios";
            } catch (RegraNegocioException e) {
                ErrosFormulario.registrar(result, e);
            }
        }
        model.addAttribute("perfis", Perfil.values());
        return "usuarios/form";
    }

    @PostMapping("/{id}/aprovar")
    public String aprovar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        return executar(redirect, () -> usuarioService.aprovar(id, admin(principal)), "Conta aprovada: ");
    }

    @PostMapping("/{id}/desativar")
    public String desativar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        return executar(redirect, () -> usuarioService.desativar(id, admin(principal)), "Conta desativada: ");
    }

    @PostMapping("/{id}/reativar")
    public String reativar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        return executar(redirect, () -> usuarioService.reativar(id, admin(principal)), "Conta reativada: ");
    }

    private Usuario admin(Principal principal) {
        return usuarioService.buscarPorEmail(principal.getName());
    }

    private String executar(RedirectAttributes redirect, java.util.function.Supplier<Usuario> acao, String mensagem) {
        try {
            Usuario usuario = acao.get();
            redirect.addFlashAttribute("sucesso", mensagem + usuario.getNome() + ".");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
