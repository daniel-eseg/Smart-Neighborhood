package br.com.smartneighborhood.usuarios.exception;

/** Conflito com o estado atual dos dados (HTTP 409). */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
