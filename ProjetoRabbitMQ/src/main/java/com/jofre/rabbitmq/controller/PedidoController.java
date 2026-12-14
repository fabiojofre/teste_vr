package com.jofre.rabbitmq.controller;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jofre.rabbitmq.dto.PedidoAceitoResponse;
import com.jofre.rabbitmq.dto.StatusConsultaResponse;
import com.jofre.rabbitmq.model.Pedido;
import com.jofre.rabbitmq.service.PedidoService;

@RestController
@RequestMapping(value = "/api/pedidos", produces = MediaType.APPLICATION_JSON_VALUE)
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PedidoAceitoResponse> criar(@RequestBody Pedido pedido) {
        UUID id = pedidoService.receber(pedido);
        PedidoAceitoResponse resposta = new PedidoAceitoResponse(
                id, "Pedido recebido e será processado de forma assíncrona.");
        return ResponseEntity.accepted().body(resposta);
    }

    @GetMapping("/status/{id}")
    public StatusConsultaResponse consultar(@PathVariable("id") UUID id) {
        return pedidoService.consultarStatus(id);
    }
}
