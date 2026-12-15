package com.jofre.client.model;

public class Loja {

    private final long id;
    private final String descricao;

    public Loja(long id, String descricao) {
        this.id = id;
        this.descricao = descricao;
    }

    public long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return id + " - " + descricao;
    }
}
