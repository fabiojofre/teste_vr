package com.jofre.rabbitmq.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.jofre.rabbitmq.dto.StatusConsultaResponse;
import com.jofre.rabbitmq.exception.PedidoInvalidoException;
import com.jofre.rabbitmq.exception.PedidoNaoEncontradoException;
import com.jofre.rabbitmq.model.Pedido;
import com.jofre.rabbitmq.model.StatusProcessamento;
import com.jofre.rabbitmq.repository.StatusPedidoRepository;

@Service
public class PedidoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PedidoService.class);

    private final StatusPedidoRepository statusPedidoRepository;
    private final PedidoPublisher pedidoPublisher;

    public PedidoService(StatusPedidoRepository statusPedidoRepository, PedidoPublisher pedidoPublisher) {
        this.statusPedidoRepository = statusPedidoRepository;
        this.pedidoPublisher = pedidoPublisher;
    }

    public UUID receber(Pedido pedido) {
        validar(pedido);
        statusPedidoRepository.salvar(pedido.getId(), StatusProcessamento.RECEBIDO.name());
        LOGGER.info("Pedido {} recebido. Produto: {}, quantidade: {}",
                pedido.getId(), pedido.getProduto(), pedido.getQuantidade());
        pedidoPublisher.publicar(pedido);
        return pedido.getId();
    }

    public StatusConsultaResponse consultarStatus(UUID id) {
        String status = statusPedidoRepository.buscarStatus(id);
        if (status == null) {
            throw new PedidoNaoEncontradoException("Pedido não encontrado.");
        }
        return new StatusConsultaResponse(id, status, statusPedidoRepository.buscarErro(id));
    }

    private void validar(Pedido pedido) {
        if (pedido == null) {
            throw new PedidoInvalidoException("O corpo da requisição é obrigatório.");
        }
        if (pedido.getProduto() != null) {
            pedido.setProduto(pedido.getProduto().trim());
        }

        List<String> erros = new ArrayList<String>();
        if (pedido.getId() == null) {
            erros.add("O id do pedido é obrigatório.");
        }
        if (pedido.getProduto() == null || pedido.getProduto().isEmpty()) {
            erros.add("O produto é obrigatório.");
        }
        if (pedido.getQuantidade() <= 0) {
            erros.add("A quantidade deve ser maior que zero.");
        }
        if (pedido.getDataCriacao() == null) {
            erros.add("A data de criação é obrigatória.");
        }
        if (!erros.isEmpty()) {
            throw new PedidoInvalidoException(String.join(" ", erros));
        }
    }
}
