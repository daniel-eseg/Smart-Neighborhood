package br.com.smartneighborhood.ocorrencias.exception;

/** Falha de comunicacao com outro microsservico (HTTP 503). */
public class ServicoIndisponivelException extends RuntimeException {
    public ServicoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
