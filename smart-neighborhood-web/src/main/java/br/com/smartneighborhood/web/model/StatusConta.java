package br.com.smartneighborhood.web.model;

/**
 * Situação da conta (RU-10: validação de conta).
 * Quem se cadastra pela tela pública fica PENDENTE até um administrador aprovar.
 * DESATIVADA é a exclusão lógica: o histórico (avisos, ocorrências, reservas) continua referenciando o usuário.
 */
public enum StatusConta {
    PENDENTE("Aguardando aprovação"),
    ATIVA("Ativa"),
    DESATIVADA("Desativada");

    private final String descricao;

    StatusConta(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
