package com.bej.order.config;

import com.bej.common.messaging.MessagingConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class OrderInfraConfig {

    @Value("${services.product-url}")
    private String productServiceUrl;

    @Bean
    public RestClient productRestClient() {
        return RestClient.builder().baseUrl(productServiceUrl).build();
    }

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
    public Queue inventoryReservedQueue() {
        return QueueBuilder.durable(MessagingConstants.Q_ORDER_INVENTORY_RESERVED)
                .withArgument("x-dead-letter-exchange", MessagingConstants.DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", MessagingConstants.Q_ORDER_INVENTORY_RESERVED + ".dlq")
                .build();
    }

    @Bean
    public Queue inventoryReservedDlq() {
        return QueueBuilder.durable(MessagingConstants.Q_ORDER_INVENTORY_RESERVED + ".dlq").build();
    }

    @Bean
    public Queue inventoryRejectedQueue() {
        return QueueBuilder.durable(MessagingConstants.Q_ORDER_INVENTORY_REJECTED)
                .withArgument("x-dead-letter-exchange", MessagingConstants.DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", MessagingConstants.Q_ORDER_INVENTORY_REJECTED + ".dlq")
                .build();
    }

    @Bean
    public Queue inventoryRejectedDlq() {
        return QueueBuilder.durable(MessagingConstants.Q_ORDER_INVENTORY_REJECTED + ".dlq").build();
    }

    @Bean
    public Binding bindInventoryReserved() {
        return BindingBuilder.bind(inventoryReservedQueue())
                .to(inventoryExchange())
                .with(MessagingConstants.RK_INVENTORY_RESERVED);
    }

    @Bean
    public Binding bindInventoryReservedDlq() {
        return BindingBuilder.bind(inventoryReservedDlq())
                .to(dlxExchange())
                .with(MessagingConstants.Q_ORDER_INVENTORY_RESERVED + ".dlq");
    }

    @Bean
    public Binding bindInventoryRejected() {
        return BindingBuilder.bind(inventoryRejectedQueue())
                .to(inventoryExchange())
                .with(MessagingConstants.RK_INVENTORY_REJECTED);
    }

    @Bean
    public Binding bindInventoryRejectedDlq() {
        return BindingBuilder.bind(inventoryRejectedDlq())
                .to(dlxExchange())
                .with(MessagingConstants.Q_ORDER_INVENTORY_REJECTED + ".dlq");
    }

    @Bean
    public MessageConverter jacksonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
                        new GenericJackson2JsonRedisSerializer()));
        return RedisCacheManager.builder(connectionFactory).cacheDefaults(config).build();
    }
}
