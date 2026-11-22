package br.com.smartneighborhood.reservas.client;

/** Porta de comunicacao com o usuarios-service. Permite simular a dependencia nos testes. */
public interface UsuarioClient {

    /**
     * @throws br.com.smartneighborhood.reservas.exception.UsuarioNaoEncontradoException se o usuario nao existir
     * @throws br.com.smartneighborhood.reservas.exception.ServicoIndisponivelException se o servico nao responder
     */
    UsuarioResumo buscarUsuario(Long id);
}
