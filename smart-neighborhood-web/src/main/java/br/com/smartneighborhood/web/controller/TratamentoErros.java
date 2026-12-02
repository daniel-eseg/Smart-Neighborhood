package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.service.AcessoNegadoException;
import br.com.smartneighborhood.web.service.RegistroNaoEncontradoException;
import br.com.smartneighborhood.web.service.RegraNegocioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Tratamento de erros comum a todos os controllers.
 * Erros não tratados aqui (URL inexistente, erro interno) usam templates/error.html, a página padrão do Spring Boot.
 */
@ControllerAdvice
public class TratamentoErros {

    @ExceptionHandler(RegistroNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String naoEncontrado(RegistroNaoEncontradoException e, Model model) {
        model.addAttribute("titulo", "Não encontrado");
        model.addAttribute("mensagem", e.getMessage());
        return "erro";
    }

    @ExceptionHandler(AcessoNegadoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String acessoNegado(AcessoNegadoException e, Model model) {
        model.addAttribute("mensagem", e.getMessage());
        return "acesso-negado";
    }

    /** Regra violada fora de um formulário (os formulários tratam a própria exceção e mostram junto ao campo). */
    @ExceptionHandler(RegraNegocioException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public String regraNegocio(RegraNegocioException e, Model model) {
        model.addAttribute("titulo", "Operação não permitida");
        model.addAttribute("mensagem", e.getMessage());
        return "erro";
    }

    /** Última barreira: se uma regra escapar do service (ex.: dois votos simultâneos), a restrição do banco rejeita. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String violacaoIntegridade(DataIntegrityViolationException e, Model model) {
        model.addAttribute("titulo", "Operação recusada");
        model.addAttribute("mensagem", "A operação foi recusada pelo banco de dados porque violaria uma restrição "
                + "(registro duplicado ou referência inexistente). Atualize a página e tente novamente.");
        return "erro";
    }
}
