package com.jofre.client.model;

import java.util.UUID;

public class PedidoAcompanhamento {

    public static final String STATUS_AGUARDANDO = "ENVIADO, AGUARDANDO PROCESSO";

    private final UUID id;
    private final String produto;
    private final int quantidade;
    private String status;
    private boolean finalizado;

    public PedidoAcompanhamento(UUID id, String produto, int quantidade) {
        this.id = id;
        this.produto = produto;
        this.quantidade = quantidade;
        this.status = STATUS_AGUARDANDO;
        this.finalizado = false;
    }

    public UUID getId() {
        return id;
    }

    public String getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public String getStatus() {
        return status;
    }

    public boolean aguardandoProcesso() {
        return !finalizado;
    }

    public void definirStatus(String status, boolean finalizado) {
        this.status = status;
        this.finalizado = finalizado;
    }
}
