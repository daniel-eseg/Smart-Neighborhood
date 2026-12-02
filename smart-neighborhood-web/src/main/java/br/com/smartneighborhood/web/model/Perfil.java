package br.com.smartneighborhood.web.model;

/** Perfis de acesso (RS-03). O nome vira a role do Spring Security (ROLE_ADMIN, ROLE_MODERADOR, ROLE_MORADOR). */
public enum Perfil {
    MORADOR("Morador"),
    MODERADOR("Moderador"),
    ADMIN("Administrador");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
