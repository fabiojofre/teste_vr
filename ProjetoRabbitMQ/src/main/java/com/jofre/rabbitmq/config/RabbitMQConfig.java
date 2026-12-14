package com.jofre.rabbitmq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RabbitMQConfig {

    public static final String FILA_ENTRADA = "pedidos.entrada.fabio";
    public static final String FILA_ENTRADA_DLQ = "pedidos.entrada.fabio.dlq";
    public static final String FILA_STATUS_SUCESSO = "pedidos.status.sucesso.fabio";
    public static final String FILA_STATUS_FALHA = "pedidos.status.falha.fabio";

    public static final String EXCHANGE_DLX = "pedidos.entrada.fabio.dlx";
    public static final String ROUTING_KEY_DLQ = FILA_ENTRADA_DLQ;

    @Bean
    public DirectExchange exchangeDeadLetter() {
        return new DirectExchange(EXCHANGE_DLX);
    }

    /**
     * A fila de entrada aponta para a exchange de dead letter. Quando o consumidor
     * rejeita a mensagem sem recolocá-la na fila, o RabbitMQ a encaminha para
     * pedidos.entrada.fabio.dlq.
     */
    @Bean
    public Queue filaEntrada() {
        return QueueBuilder.durable(FILA_ENTRADA)
                .withArgument("x-dead-letter-exchange", EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY_DLQ)
                .build();
    }

    @Bean
    public Queue filaEntradaDlq() {
        return QueueBuilder.durable(FILA_ENTRADA_DLQ).build();
    }

    @Bean
    public Binding bindingDlq() {
        return BindingBuilder.bind(filaEntradaDlq()).to(exchangeDeadLetter()).with(ROUTING_KEY_DLQ);
    }

    @Bean
    public Queue filaStatusSucesso() {
        return QueueBuilder.durable(FILA_STATUS_SUCESSO).build();
    }

    @Bean
    public Queue filaStatusFalha() {
        return QueueBuilder.durable(FILA_STATUS_FALHA).build();
    }

    @Bean
    public MessageConverter jacksonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("com.jofre.rabbitmq.model", "java.time", "java.util", "java.lang");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setDefaultRequeueRejected(false);
        factory.setPrefetchCount(1);
        factory.setConcurrentConsumers(1);
        return factory;
    }
}
