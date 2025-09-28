package dev.kai.ecomgeek.service.impl;

import dev.kai.ecomgeek.config.RabbitMQConfig;
import dev.kai.ecomgeek.dto.response.OrderNotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final RabbitTemplate rabbitTemplate;

    public void sendOrderNotification(OrderNotificationMessage message) {
        log.info("Sending order notification for order: {}", message.getOrderNumber());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_ROUTING_KEY,
                message
        );

        log.info("Order notification sent successfully");
    }
}
