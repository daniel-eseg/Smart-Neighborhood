package br.com.smartneighborhood.ocorrencias.client;

/** Porta de comunicacao com o usuarios-service. Permite simular a dependencia nos testes. */
public interface UsuarioClient {

    /**
     * @throws br.com.smartneighborhood.ocorrencias.exception.UsuarioNaoEncontradoException se o usuario nao existir
     * @throws br.com.smartneighborhood.ocorrencias.exception.ServicoIndisponivelException se o servico nao responder
     */
    UsuarioResumo buscarUsuario(Long id);
}
