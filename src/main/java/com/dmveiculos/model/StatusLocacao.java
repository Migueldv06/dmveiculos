package com.dmveiculos.model;

public enum StatusLocacao {
    CONFIRMADA("Confirmada", "primary"),
    CANCELADA("Cancelada", "secondary"),
    FINALIZADA("Finalizada", "success");

    private final String descricao;
    private final String cor; // cor do badge no Bootstrap

    StatusLocacao(String descricao, String cor) {
        this.descricao = descricao;
        this.cor = cor;
    }

    public String getDescricao() { return descricao; }
    public String getCor() { return cor; }
    public String getName() { return name(); }
}
