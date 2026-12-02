package br.com.smartneighborhood.web.model;

/** Tipos de problema que os moradores relatam com mais frequência. */
public enum CategoriaOcorrencia {
    SEGURANCA("Segurança"),
    ILUMINACAO("Iluminação pública"),
    LIMPEZA("Limpeza e lixo"),
    VIA_PUBLICA("Buraco ou via pública"),
    BARULHO("Barulho"),
    AREA_COMUM("Área comum"),
    OUTROS("Outros");

    private final String descricao;

    CategoriaOcorrencia(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
