package br.com.smartneighborhood.reservas.exception;

/** O usuario informado nao existe no usuarios-service (HTTP 422). */
public class UsuarioNaoEncontradoException extends RegraNegocioException {
    public UsuarioNaoEncontradoException(Long id) {
        super("Usuario " + id + " nao encontrado no usuarios-service");
    }
}
