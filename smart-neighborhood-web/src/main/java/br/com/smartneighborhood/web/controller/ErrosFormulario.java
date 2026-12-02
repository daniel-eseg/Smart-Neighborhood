package br.com.smartneighborhood.web.controller;

import br.com.smartneighborhood.web.service.RegraNegocioException;
import org.springframework.validation.BindingResult;

/** Converte uma RegraNegocioException em erro do formulário, para o Thymeleaf exibir junto ao campo. */
final class ErrosFormulario {

    private ErrosFormulario() {
    }

    static void registrar(BindingResult result, RegraNegocioException e) {
        if (e.getCampo() != null) {
            result.rejectValue(e.getCampo(), "regra", e.getMessage());
        } else {
            result.reject("regra", e.getMessage());
        }
    }
}
