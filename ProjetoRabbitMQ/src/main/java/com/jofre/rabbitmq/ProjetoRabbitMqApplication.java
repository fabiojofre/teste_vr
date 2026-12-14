package com.jofre.rabbitmq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.jofre.rabbitmq.config.RabbitMQConfig;

@SpringBootApplication
public class ProjetoRabbitMqApplication implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProjetoRabbitMqApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ProjetoRabbitMqApplication.class, args);
    }

    @Override
    public void run(String... args) {
        LOGGER.info("Fila de entrada: {}", RabbitMQConfig.FILA_ENTRADA);
        LOGGER.info("Dead letter queue: {}", RabbitMQConfig.FILA_ENTRADA_DLQ);
        LOGGER.info("Fila de status de sucesso: {}", RabbitMQConfig.FILA_STATUS_SUCESSO);
        LOGGER.info("Fila de status de falha: {}", RabbitMQConfig.FILA_STATUS_FALHA);
    }
}
