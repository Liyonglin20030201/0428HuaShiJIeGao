package com.artist.platform.mq;

import com.artist.platform.config.RabbitMQConfig;
import com.artist.platform.entity.Notification;
import com.artist.platform.mapper.NotificationMapper;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderMessageConsumer {
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    @RabbitListener(queues = RabbitMQConfig.ORDER_STATUS_QUEUE)
    public void handleOrderStatus(OrderMessage orderMessage, Channel channel, Message message) {
        try {
            log.info("收到订单状态变更消息: {}", orderMessage);
            
            String title = getOrderStatusTitle(orderMessage);
            String content = getOrderStatusContent(orderMessage);
            
            if (orderMessage.getCustomerId() != null) {
                createNotification(orderMessage.getCustomerId(), title, content, 
                        "ORDER_STATUS", orderMessage.getOrderId());
            }
            
            if (orderMessage.getArtistId() != null && !orderMessage.getArtistId().equals(orderMessage.getCustomerId())) {
                createNotification(orderMessage.getArtistId(), title, content, 
                        "ORDER_STATUS", orderMessage.getOrderId());
            }
            
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理订单状态消息失败: {}", e.getMessage());
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
            } catch (Exception ex) {
                log.error("消息确认失败: {}", ex.getMessage());
            }
        }
    }
    
    @RabbitListener(queues = RabbitMQConfig.PAYMENT_STATUS_QUEUE)
    public void handlePaymentStatus(OrderMessage orderMessage, Channel channel, Message message) {
        try {
            log.info("收到支付状态变更消息: {}", orderMessage);
            
            String title = "支付状态变更";
            String content = "订单【" + orderMessage.getTitle() + "】的支付状态已变更，请查看订单详情。";
            
            if (orderMessage.getCustomerId() != null) {
                createNotification(orderMessage.getCustomerId(), title, content, 
                        "PAYMENT_STATUS", orderMessage.getOrderId());
            }
            
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理支付状态消息失败: {}", e.getMessage());
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
            } catch (Exception ex) {
                log.error("消息确认失败: {}", ex.getMessage());
            }
        }
    }
    
    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotification(OrderMessage orderMessage, Channel channel, Message message) {
        try {
            log.info("收到通知消息: {}", orderMessage);
            
            String title = orderMessage.getTitle() != null ? orderMessage.getTitle() : "系统通知";
            String content = orderMessage.getMessageType() != null ? 
                    "您有一条新的" + orderMessage.getMessageType() + "通知" : "您有一条新消息";
            
            if (orderMessage.getCustomerId() != null) {
                createNotification(orderMessage.getCustomerId(), title, content, 
                        orderMessage.getMessageType(), orderMessage.getOrderId());
            }
            
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理通知消息失败: {}", e.getMessage());
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
            } catch (Exception ex) {
                log.error("消息确认失败: {}", ex.getMessage());
            }
        }
    }
    
    private void createNotification(Long userId, String title, String content, String type, Long relatedId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setRelatedId(relatedId);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
        log.info("创建通知成功: userId={}, title={}", userId, title);
    }
    
    private String getOrderStatusTitle(OrderMessage message) {
        switch (message.getNewStatus()) {
            case 0: return "订单已创建";
            case 2: return "订单待支付定金";
            case 3: return "订单定金已支付";
            case 4: return "订单创作中";
            case 5: return "稿件已提交";
            case 6: return "订单已验收";
            case 7: return "订单已完成";
            case 8: return "订单已取消";
            default: return "订单状态变更";
        }
    }
    
    private String getOrderStatusContent(OrderMessage message) {
        return "您的订单【" + message.getTitle() + "】状态已变更，订单编号：" + message.getOrderNo();
    }
}
