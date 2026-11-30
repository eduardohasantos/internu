package br.com.internu.model;

public enum StatusLancamento {

    PAGO("Pago"),
    PENDENTE("Pendente"),
    VENCIDO("Vencido");

    private final String rotulo;

    StatusLancamento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
