package com.jofre.rabbitmq.repository;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class StatusPedidoRepository {

    private final Map<UUID, String> statusPorPedido = new ConcurrentHashMap<UUID, String>();
    private final Map<UUID, String> errosPorPedido = new ConcurrentHashMap<UUID, String>();

    public void salvar(UUID id, String status) {
        statusPorPedido.put(id, status);
    }

    public void salvarErro(UUID id, String mensagemErro) {
        if (mensagemErro != null) {
            errosPorPedido.put(id, mensagemErro);
        }
    }

    public String buscarStatus(UUID id) {
        return statusPorPedido.get(id);
    }

    public String buscarErro(UUID id) {
        return errosPorPedido.get(id);
    }
}
