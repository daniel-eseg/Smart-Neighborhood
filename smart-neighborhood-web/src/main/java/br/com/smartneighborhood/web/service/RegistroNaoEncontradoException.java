package br.com.smartneighborhood.web.service;

/** Registro inexistente: vira a página de erro com HTTP 404. */
public class RegistroNaoEncontradoException extends RuntimeException {

    public RegistroNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
