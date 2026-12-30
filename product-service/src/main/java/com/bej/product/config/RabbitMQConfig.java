package com.bej.product.config;

import com.bej.common.messaging.MessagingConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(MessagingConstants.DLX_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(MessagingConstants.ORDER_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange inventoryExchange() {
        return new TopicExchange(MessagingConstants.INVENTORY_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderCreatedQueue() {
        return QueueBuilder.durable(MessagingConstants.Q_PRODUCT_ORDER_CREATED)
                .withArgument("x-dead-letter-exchange", MessagingConstants.DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", MessagingConstants.Q_PRODUCT_ORDER_CREATED + ".dlq")
                .build();
    }

    @Bean
    public Queue orderCreatedDlq() {
        return QueueBuilder.durable(MessagingConstants.Q_PRODUCT_ORDER_CREATED + ".dlq").build();
    }

    @Bean
    public Queue orderCancelledQueue() {
        return QueueBuilder.durable(MessagingConstants.Q_PRODUCT_ORDER_CANCELLED)
                .withArgument("x-dead-letter-exchange", MessagingConstants.DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", MessagingConstants.Q_PRODUCT_ORDER_CANCELLED + ".dlq")
                .build();
    }

    @Bean
    public Queue orderCancelledDlq() {
        return QueueBuilder.durable(MessagingConstants.Q_PRODUCT_ORDER_CANCELLED + ".dlq").build();
    }

    @Bean
    public Binding bindOrderCreated() {
        return BindingBuilder.bind(orderCreatedQueue())
                .to(orderExchange())
                .with(MessagingConstants.RK_ORDER_CREATED);
    }

    @Bean
    public Binding bindOrderCreatedDlq() {
        return BindingBuilder.bind(orderCreatedDlq())
                .to(dlxExchange())
                .with(MessagingConstants.Q_PRODUCT_ORDER_CREATED + ".dlq");
    }

    @Bean
    public Binding bindOrderCancelled() {
        return BindingBuilder.bind(orderCancelledQueue())
                .to(orderExchange())
                .with(MessagingConstants.RK_ORDER_CANCELLED);
    }

    @Bean
    public Binding bindOrderCancelledDlq() {
        return BindingBuilder.bind(orderCancelledDlq())
                .to(dlxExchange())
                .with(MessagingConstants.Q_PRODUCT_ORDER_CANCELLED + ".dlq");
    }

    @Bean
    public MessageConverter jacksonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
