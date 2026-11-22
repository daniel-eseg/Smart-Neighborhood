package br.com.smartneighborhood.ocorrencias.exception;

/** Violacao de regra de negocio (HTTP 422). */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
