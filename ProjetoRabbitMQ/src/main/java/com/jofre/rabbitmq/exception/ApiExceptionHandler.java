package com.jofre.rabbitmq.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.jofre.rabbitmq.dto.ErroResponse;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(PedidoInvalidoException.class)
    public ResponseEntity<ErroResponse> pedidoInvalido(PedidoInvalidoException ex) {
        LOGGER.warn("Pedido recusado na validacao: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(new ErroResponse(ex.getMessage()));
    }

    @ExceptionHandler(PedidoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> pedidoNaoEncontrado(PedidoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroResponse(ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> corpoInvalido(HttpMessageNotReadableException ex) {
        LOGGER.warn("JSON de pedido ilegivel: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(new ErroResponse("O JSON do pedido é inválido."));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> parametroInvalido(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().body(new ErroResponse("O identificador do pedido é inválido."));
    }

    @ExceptionHandler(AmqpException.class)
    public ResponseEntity<ErroResponse> filaIndisponivel(AmqpException ex) {
        LOGGER.error("Falha ao publicar mensagem no RabbitMQ", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErroResponse("Não foi possível enviar o pedido para a fila. Tente novamente."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> erroGenerico(Exception ex) {
        LOGGER.error("Erro nao tratado na API", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResponse("Erro interno ao processar a requisição."));
    }
}
