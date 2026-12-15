package com.jofre.rabbitmq.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.jofre.rabbitmq.config.RabbitMQConfig;
import com.jofre.rabbitmq.model.Pedido;

class PedidoPublisherTest {

    private RabbitTemplate rabbitTemplate;
    private PedidoPublisher pedidoPublisher;

    @BeforeEach
    void setUp() {
        rabbitTemplate = mock(RabbitTemplate.class);
        pedidoPublisher = new PedidoPublisher(rabbitTemplate);
    }

    @Test
    void devePublicarPedidoNaFilaDeEntrada() {
        UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");
        Pedido pedido = new Pedido(id, "Teclado", new BigDecimal("2"), LocalDateTime.of(2026, 12, 14, 18, 0));

        pedidoPublisher.publicar(pedido);

        ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);
        verify(rabbitTemplate).convertAndSend(eq(RabbitMQConfig.FILA_ENTRADA), captor.capture());
        verifyNoMoreInteractions(rabbitTemplate);

        Pedido publicado = captor.getValue();
        assertEquals("pedidos.entrada.fabio", RabbitMQConfig.FILA_ENTRADA);
        assertEquals(id, publicado.getId());
        assertEquals("Teclado", publicado.getProduto());
        assertEquals(0, new BigDecimal("2").compareTo(publicado.getQuantidade()));
        assertEquals(LocalDateTime.of(2026, 12, 14, 18, 0), publicado.getDataCriacao());
    }
}
