package com.jofre.rabbitmq.service;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.jofre.rabbitmq.exception.ExcecaoDeProcessamento;
import com.jofre.rabbitmq.model.Pedido;
import com.jofre.rabbitmq.model.StatusPedido;
import com.jofre.rabbitmq.model.StatusProcessamento;
import com.jofre.rabbitmq.repository.StatusPedidoRepository;

@Service
public class ProcessamentoPedidoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProcessamentoPedidoService.class);
    private static final double LIMIAR_FALHA = 0.2d;

    private final StatusPedidoRepository statusPedidoRepository;
    private final StatusPublisher statusPublisher;

    public ProcessamentoPedidoService(StatusPedidoRepository statusPedidoRepository, StatusPublisher statusPublisher) {
        this.statusPedidoRepository = statusPedidoRepository;
        this.statusPublisher = statusPublisher;
    }

    public void processar(Pedido pedido) {
        LOGGER.info("Inicio do processamento do pedido {}", pedido.getId());
        statusPedidoRepository.salvar(pedido.getId(), StatusProcessamento.PROCESSANDO.name());

        int tempoEspera = ThreadLocalRandom.current().nextInt(1000, 3001);
        try {
            Thread.sleep(tempoEspera);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ExcecaoDeProcessamento("Processamento do pedido interrompido.");
        }

        double sorteio = ThreadLocalRandom.current().nextDouble();
        LOGGER.info("Sorteio do pedido {}: {}", pedido.getId(), sorteio);
        if (sorteio < LIMIAR_FALHA) {
            throw new ExcecaoDeProcessamento("Falha simulada no processamento do pedido " + pedido.getId());
        }

        StatusPedido statusPedido = new StatusPedido();
        statusPedido.setIdPedido(pedido.getId());
        statusPedido.setStatus(StatusProcessamento.SUCESSO.name());
        statusPedido.setDataProcessamento(LocalDateTime.now());
        statusPublisher.publicarSucesso(statusPedido);
        statusPedidoRepository.salvar(pedido.getId(), StatusProcessamento.SUCESSO.name());
        LOGGER.info("Fim do processamento do pedido {} com SUCESSO", pedido.getId());
    }

    public void registrarFalha(Pedido pedido, String mensagemErro) {
        statusPedidoRepository.salvar(pedido.getId(), StatusProcessamento.FALHA.name());
        statusPedidoRepository.salvarErro(pedido.getId(), mensagemErro);

        StatusPedido statusPedido = new StatusPedido();
        statusPedido.setIdPedido(pedido.getId());
        statusPedido.setStatus(StatusProcessamento.FALHA.name());
        statusPedido.setMensagemErro(mensagemErro);
        statusPedido.setDataProcessamento(LocalDateTime.now());
        statusPublisher.publicarFalha(statusPedido);
        LOGGER.error("Fim do processamento do pedido {} com FALHA: {}", pedido.getId(), mensagemErro);
    }
}
