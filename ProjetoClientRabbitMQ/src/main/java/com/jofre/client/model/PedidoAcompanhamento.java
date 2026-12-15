package com.jofre.client.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class PedidoAcompanhamento {

    public static final String STATUS_AGUARDANDO = "ENVIADO, AGUARDANDO PROCESSO";

    private final UUID id;
    private final LocalDateTime dataLancamento;
    private final String loja;
    private final String itens;
    private String status;
    private boolean finalizado;

    public PedidoAcompanhamento(UUID id, LocalDateTime dataLancamento, String loja, String itens) {
        this.id = id;
        this.dataLancamento = dataLancamento;
        this.loja = loja;
        this.itens = itens;
        this.status = STATUS_AGUARDANDO;
        this.finalizado = false;
    }

    public UUID getId() {
        return id;
    }

    public LocalDateTime getDataLancamento() {
        return dataLancamento;
    }

    public String getLoja() {
        return loja;
    }

    public String getItens() {
        return itens;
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
