package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.dto.OcorrenciaForm;
import br.com.smartneighborhood.web.dto.StatusOcorrenciaForm;
import br.com.smartneighborhood.web.model.CategoriaOcorrencia;
import br.com.smartneighborhood.web.model.Ocorrencia;
import br.com.smartneighborhood.web.model.StatusOcorrencia;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.service.OcorrenciaService;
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
import java.util.Arrays;

/** Ocorrências (RU-02, RU-03): morador registra e acompanha as suas; administrador avança o status. */
@Controller
@RequestMapping("/ocorrencias")
public class OcorrenciaController {

    private final OcorrenciaService ocorrenciaService;
    private final UsuarioService usuarioService;

    public OcorrenciaController(OcorrenciaService ocorrenciaService, UsuarioService usuarioService) {
        this.ocorrenciaService = ocorrenciaService;
        this.usuarioService = usuarioService;
    }

    /** GET /ocorrencias ou /ocorrencias?status=ABERTA */
    @GetMapping
    public String listar(@RequestParam(required = false) StatusOcorrencia status, Principal principal, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
        model.addAttribute("ocorrencias", ocorrenciaService.listarPara(usuario, status));
        model.addAttribute("statusFiltro", status);
        model.addAttribute("statusOpcoes", StatusOcorrencia.values());
        return "ocorrencias/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("ocorrencia", new OcorrenciaForm());
        model.addAttribute("categorias", CategoriaOcorrencia.values());
        return "ocorrencias/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("ocorrencia") OcorrenciaForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Ocorrencia salva = ocorrenciaService.registrar(form, usuarioService.buscarPorEmail(principal.getName()));
                redirect.addFlashAttribute("sucesso", "Ocorrência #" + salva.getId() + " registrada. Acompanhe o andamento por aqui.");
                return "redirect:/ocorrencias/" + salva.getId();
            } catch (RegraNegocioException e) {
                ErrosFormulario.registrar(result, e);
            }
        }
        model.addAttribute("categorias", CategoriaOcorrencia.values());
        return "ocorrencias/form";
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Principal principal, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
        model.addAttribute("ocorrencia", ocorrenciaService.buscarPara(id, usuario));
        model.addAttribute("statusForm", new StatusOcorrenciaForm());
        return prepararDetalhe(model);
    }

    @PostMapping("/{id}/status")
    public String atualizarStatus(@PathVariable Long id, @Valid @ModelAttribute("statusForm") StatusOcorrenciaForm form,
                                  BindingResult result, Principal principal, Model model, RedirectAttributes redirect) {
        Usuario admin = usuarioService.buscarPorEmail(principal.getName());
        if (!result.hasErrors()) {
            try {
                Ocorrencia salva = ocorrenciaService.atualizarStatus(id, form, admin);
                redirect.addFlashAttribute("sucesso", "Status alterado para " + salva.getStatus().getDescricao() + ".");
                return "redirect:/ocorrencias/" + id;
            } catch (RegraNegocioException e) {
                ErrosFormulario.registrar(result, e);
            }
        }
        model.addAttribute("ocorrencia", ocorrenciaService.buscarPara(id, admin));
        return prepararDetalhe(model);
    }

    private String prepararDetalhe(Model model) {
        Ocorrencia ocorrencia = (Ocorrencia) model.getAttribute("ocorrencia");
        // o <select> só oferece os status para os quais a ocorrência pode avançar
        model.addAttribute("proximosStatus", Arrays.stream(StatusOcorrencia.values())
                .filter(s -> ocorrencia.getStatus().podeAvancarPara(s))
                .toList());
        model.addAttribute("statusOpcoes", StatusOcorrencia.values());
        return "ocorrencias/detalhe";
    }
}
