package com.artist.platform.mq;

import com.artist.platform.config.RabbitMQConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MessageProducer {
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    public void sendOrderStatusMessage(OrderMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ORDER_STATUS_EXCHANGE,
                    RabbitMQConfig.ORDER_STATUS_ROUTING_KEY,
                    message
            );
            log.info("发送订单状态消息成功: orderId={}, newStatus={}", message.getOrderId(), message.getNewStatus());
        } catch (Exception e) {
            log.error("发送订单状态消息失败: {}", e.getMessage());
        }
    }
    
    public void sendPaymentStatusMessage(OrderMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.PAYMENT_STATUS_EXCHANGE,
                    RabbitMQConfig.PAYMENT_STATUS_ROUTING_KEY,
                    message
            );
            log.info("发送支付状态消息成功: orderId={}", message.getOrderId());
        } catch (Exception e) {
            log.error("发送支付状态消息失败: {}", e.getMessage());
        }
    }
    
    public void sendNotificationMessage(OrderMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.NOTIFICATION_EXCHANGE,
                    RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
                    message
            );
            log.info("发送通知消息成功: userId={}", message.getCustomerId());
        } catch (Exception e) {
            log.error("发送通知消息失败: {}", e.getMessage());
        }
    }
}
