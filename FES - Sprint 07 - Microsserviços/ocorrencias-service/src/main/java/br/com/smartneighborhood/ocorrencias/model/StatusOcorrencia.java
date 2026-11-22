package br.com.smartneighborhood.ocorrencias.model;

/**
 * Ciclo de vida de uma ocorrencia. O fluxo so avanca (nao e possivel voltar
 * para um status anterior) e uma ocorrencia RESOLVIDA e final.
 */
public enum StatusOcorrencia {
    ABERTA,
    EM_ANALISE,
    EM_EXECUCAO,
    RESOLVIDA;

    public boolean isFinal() {
        return this == RESOLVIDA;
    }

    public boolean podeAvancarPara(StatusOcorrencia novo) {
        return novo != null && !isFinal() && novo.ordinal() > this.ordinal();
    }
}
