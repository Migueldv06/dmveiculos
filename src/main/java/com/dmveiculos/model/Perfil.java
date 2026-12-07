package com.dmveiculos.model;

/** Os três níveis de acesso do sistema. */
public enum Perfil {
    ADMIN("Administrador"),
    LOCADOR("Locador"),
    CLIENTE("Cliente");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Permite usar ${perfil.name} dentro das JSPs. */
    public String getName() {
        return name();
    }
}
