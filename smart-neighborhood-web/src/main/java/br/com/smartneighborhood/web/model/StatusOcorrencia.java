package br.com.smartneighborhood.web.model;

/**
 * Ciclo de vida de uma ocorrência (RU-03), o mesmo do ocorrencias-service da Sprint 07:
 * ABERTA -> EM_ANALISE -> EM_EXECUCAO -> RESOLVIDA.
 * O status só avança (pular etapas é permitido, voltar não) e RESOLVIDA é final.
 */
public enum StatusOcorrencia {
    ABERTA("Aberta"),
    EM_ANALISE("Em análise"),
    EM_EXECUCAO("Em execução"),
    RESOLVIDA("Resolvida");

    private final String descricao;

    StatusOcorrencia(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isFinal() {
        return this == RESOLVIDA;
    }

    public boolean podeAvancarPara(StatusOcorrencia novo) {
        return novo != null && !isFinal() && novo.ordinal() > this.ordinal();
    }
}
