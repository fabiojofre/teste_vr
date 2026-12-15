package com.jofre.rabbitmq.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jofre.rabbitmq.exception.PedidoInvalidoException;
import com.jofre.rabbitmq.model.Pedido;
import com.jofre.rabbitmq.model.StatusProcessamento;
import com.jofre.rabbitmq.repository.StatusPedidoRepository;

class PedidoServiceTest {

    private StatusPedidoRepository statusPedidoRepository;
    private PedidoPublisher pedidoPublisher;
    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        statusPedidoRepository = new StatusPedidoRepository();
        pedidoPublisher = mock(PedidoPublisher.class);
        pedidoService = new PedidoService(statusPedidoRepository, pedidoPublisher);
    }

    @Test
    void devePublicarPedidoValidoERegistrarStatusRecebido() {
        Pedido pedido = pedidoValido();

        UUID id = pedidoService.receber(pedido);

        assertEquals(pedido.getId(), id);
        verify(pedidoPublisher).publicar(pedido);
        assertEquals(StatusProcessamento.RECEBIDO.name(), statusPedidoRepository.buscarStatus(pedido.getId()));
    }

    @Test
    void naoDevePublicarPedidoComQuantidadeInvalida() {
        Pedido pedido = pedidoValido();
        pedido.setQuantidade(BigDecimal.ZERO);

        assertThrows(PedidoInvalidoException.class, () -> pedidoService.receber(pedido));
        verify(pedidoPublisher, never()).publicar(any(Pedido.class));
    }

    @Test
    void naoDevePublicarPedidoComProdutoVazio() {
        Pedido pedido = pedidoValido();
        pedido.setProduto("   ");

        PedidoInvalidoException ex = assertThrows(PedidoInvalidoException.class, () -> pedidoService.receber(pedido));
        assertEquals("O produto é obrigatório.", ex.getMessage());
        verify(pedidoPublisher, never()).publicar(any(Pedido.class));
    }

    private Pedido pedidoValido() {
        return new Pedido(UUID.randomUUID(), "Mouse", new BigDecimal("1"), LocalDateTime.of(2026, 12, 14, 18, 30));
    }
}
