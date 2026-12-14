package com.jofre.rabbitmq.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.jofre.rabbitmq.config.RabbitMQConfig;
import com.jofre.rabbitmq.model.Pedido;

@Service
public class PedidoPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(PedidoPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public PedidoPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicar(Pedido pedido) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_ENTRADA, pedido);
        LOGGER.info("Pedido {} publicado na fila {}", pedido.getId(), RabbitMQConfig.FILA_ENTRADA);
    }
}
