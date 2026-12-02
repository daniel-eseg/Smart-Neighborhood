package br.com.smartneighborhood.web.service;

/**
 * Violação de uma regra de negócio (horário já reservado, e-mail repetido, status retrocedendo...).
 * "campo" é o atributo do formulário onde a mensagem deve aparecer; null = mensagem geral no topo do formulário.
 */
public class RegraNegocioException extends RuntimeException {

    private final String campo;

    public RegraNegocioException(String mensagem) {
        this(null, mensagem);
    }

    public RegraNegocioException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
