package com.bej.staff.config;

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
    public TopicExchange userExchange() {
        return new TopicExchange(MessagingConstants.USER_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(MessagingConstants.ORDER_EXCHANGE, true, false);
    }

    @Bean
    public Queue employeeCreatedQueue() {
        return QueueBuilder.durable(MessagingConstants.Q_STAFF_EMPLOYEE_SYNC + ".created")
                .withArgument("x-dead-letter-exchange", MessagingConstants.DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", MessagingConstants.Q_STAFF_EMPLOYEE_SYNC + ".dlq")
                .build();
    }

    @Bean
    public Queue employeeUpdatedQueue() {
        return QueueBuilder.durable(MessagingConstants.Q_STAFF_EMPLOYEE_SYNC + ".updated")
                .withArgument("x-dead-letter-exchange", MessagingConstants.DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", MessagingConstants.Q_STAFF_EMPLOYEE_SYNC + ".dlq")
                .build();
    }

    @Bean
    public Queue employeeSyncDlq() {
        return QueueBuilder.durable(MessagingConstants.Q_STAFF_EMPLOYEE_SYNC + ".dlq").build();
    }

    @Bean
    public Queue repairTaskQueue() {
        return QueueBuilder.durable(MessagingConstants.Q_STAFF_REPAIR_TASK)
                .withArgument("x-dead-letter-exchange", MessagingConstants.DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", MessagingConstants.Q_STAFF_REPAIR_TASK + ".dlq")
                .build();
    }

    @Bean
    public Queue repairTaskDlq() {
        return QueueBuilder.durable(MessagingConstants.Q_STAFF_REPAIR_TASK + ".dlq").build();
    }

    @Bean
    public Binding bindEmployeeCreated() {
        return BindingBuilder.bind(employeeCreatedQueue())
                .to(userExchange())
                .with(MessagingConstants.RK_USER_EMPLOYEE_CREATED);
    }

    @Bean
    public Binding bindEmployeeUpdated() {
        return BindingBuilder.bind(employeeUpdatedQueue())
                .to(userExchange())
                .with(MessagingConstants.RK_USER_PROFILE_UPDATED);
    }

    @Bean
    public Binding bindEmployeeSyncDlq() {
        return BindingBuilder.bind(employeeSyncDlq())
                .to(dlxExchange())
                .with(MessagingConstants.Q_STAFF_EMPLOYEE_SYNC + ".dlq");
    }

    @Bean
    public Binding bindRepairTask() {
        return BindingBuilder.bind(repairTaskQueue())
                .to(orderExchange())
                .with(MessagingConstants.RK_REPAIR_ASSIGNED);
    }

    @Bean
    public Binding bindRepairTaskDlq() {
        return BindingBuilder.bind(repairTaskDlq())
                .to(dlxExchange())
                .with(MessagingConstants.Q_STAFF_REPAIR_TASK + ".dlq");
    }

    @Bean
    public MessageConverter jacksonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
