package com.jofre.rabbitmq.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.jofre.rabbitmq.config.RabbitMQConfig;
import com.jofre.rabbitmq.model.StatusPedido;

@Service
public class StatusPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(StatusPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public StatusPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicarSucesso(StatusPedido statusPedido) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_STATUS_SUCESSO, statusPedido);
        LOGGER.info("Status SUCESSO do pedido {} publicado na fila {}",
                statusPedido.getIdPedido(), RabbitMQConfig.FILA_STATUS_SUCESSO);
    }

    public void publicarFalha(StatusPedido statusPedido) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_STATUS_FALHA, statusPedido);
        LOGGER.info("Status FALHA do pedido {} publicado na fila {}",
                statusPedido.getIdPedido(), RabbitMQConfig.FILA_STATUS_FALHA);
    }
}
