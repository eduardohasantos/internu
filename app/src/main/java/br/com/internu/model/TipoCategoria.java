package br.com.internu.model;

public enum TipoCategoria {

    RECEITA("Receita"),
    DESPESA("Despesa");

    private final String rotulo;

    TipoCategoria(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
