package br.com.smartneighborhood.ocorrencias.client;

/**
 * Dados do usuario recebidos do usuarios-service (GET /usuarios/{id}).
 * Campos extras da resposta sao ignorados.
 */
public record UsuarioResumo(Long id, String nome, String tipo, boolean ativo) {

    public boolean isMorador() {
        return "MORADOR".equals(tipo);
    }

    public boolean isAdmin() {
        return "ADMIN".equals(tipo);
    }
}
