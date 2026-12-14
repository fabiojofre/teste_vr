package com.jofre.rabbitmq.consumer;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.jofre.rabbitmq.config.RabbitMQConfig;
import com.jofre.rabbitmq.exception.ExcecaoDeProcessamento;
import com.jofre.rabbitmq.model.Pedido;
import com.jofre.rabbitmq.service.ProcessamentoPedidoService;

@Component
public class PedidoConsumidor {

    private final ProcessamentoPedidoService processamentoPedidoService;

    public PedidoConsumidor(ProcessamentoPedidoService processamentoPedidoService) {
        this.processamentoPedidoService = processamentoPedidoService;
    }

    @RabbitListener(queues = RabbitMQConfig.FILA_ENTRADA)
    public void consumir(Pedido pedido) {
        try {
            processamentoPedidoService.processar(pedido);
        } catch (ExcecaoDeProcessamento ex) {
            processamentoPedidoService.registrarFalha(pedido, ex.getMessage());
            throw new AmqpRejectAndDontRequeueException(
                    "Pedido " + pedido.getId() + " encaminhado para a DLQ " + RabbitMQConfig.FILA_ENTRADA_DLQ, ex);
        } catch (RuntimeException ex) {
            processamentoPedidoService.registrarFalha(pedido, "Erro inesperado no processamento do pedido.");
            throw new AmqpRejectAndDontRequeueException(
                    "Pedido " + pedido.getId() + " encaminhado para a DLQ " + RabbitMQConfig.FILA_ENTRADA_DLQ, ex);
        }
    }
}
