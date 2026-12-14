package com.jofre.rabbitmq.dto;

import java.util.UUID;

public class StatusConsultaResponse {

    private UUID id;
    private String status;
    private String mensagemErro;

    public StatusConsultaResponse() {
    }

    public StatusConsultaResponse(UUID id, String status, String mensagemErro) {
        this.id = id;
        this.status = status;
        this.mensagemErro = mensagemErro;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMensagemErro() {
        return mensagemErro;
    }

    public void setMensagemErro(String mensagemErro) {
        this.mensagemErro = mensagemErro;
    }
}
