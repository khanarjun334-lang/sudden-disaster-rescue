package com.niit.qgj.notify;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import static com.niit.qgj.config.RabbitMQConfig.EXCHANGE;

@Service
public class NotificationPublisher {
    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);
    private final RabbitTemplate rabbitTemplate;
    public NotificationPublisher(RabbitTemplate rabbitTemplate) { this.rabbitTemplate = rabbitTemplate; }
    public void publish(NotificationEvent evt){
        String rk = "notifications." + (evt.channel!=null?evt.channel.name().toLowerCase():"unknown");
        log.info("通知上传MQ-{}-受众:{}", evt.content, evt.audienceType + (evt.receiverUserId!=null?("#"+evt.receiverUserId):""));
        rabbitTemplate.convertAndSend(EXCHANGE, rk, evt, m -> { m.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT); return m; });
    }
}