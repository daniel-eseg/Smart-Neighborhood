package br.com.smartneighborhood.reservas.exception;

/** Falha de comunicacao com outro microsservico (HTTP 503). */
public class ServicoIndisponivelException extends RuntimeException {
    public ServicoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
