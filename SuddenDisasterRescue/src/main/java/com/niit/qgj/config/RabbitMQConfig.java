package com.niit.qgj.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@Configuration
@EnableRabbit
public class RabbitMQConfig {
    public static final String EXCHANGE = "sdr.notifications";
    public static final String QUEUE = "sdr.notification.queue";
    public static final String ROUTING_KEY = "notifications.#";

    @Bean
    public TopicExchange notificationExchange(){ return new TopicExchange(EXCHANGE, true, false); }
    @Bean
    public Queue notificationQueue(){ return new Queue(QUEUE, true); }
    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange notificationExchange){
        return BindingBuilder.bind(notificationQueue).to(notificationExchange).with(ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(){ return new Jackson2JsonMessageConverter(); }

    @Bean
    public RabbitTemplate rabbitTemplate(org.springframework.amqp.rabbit.connection.ConnectionFactory cf, Jackson2JsonMessageConverter converter){
        RabbitTemplate tpl = new RabbitTemplate(cf);
        tpl.setMessageConverter(converter);
        return tpl;
    }
}