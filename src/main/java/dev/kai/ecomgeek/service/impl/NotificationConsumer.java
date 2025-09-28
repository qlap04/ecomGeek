package dev.kai.ecomgeek.service.impl;

import dev.kai.ecomgeek.config.RabbitMQConfig;
import dev.kai.ecomgeek.dto.response.OrderNotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.text.DecimalFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final JavaMailSender mailSender;

    @RabbitListener(queues = RabbitMQConfig.ORDER_QUEUE)
    public void consumeOrderNotification(OrderNotificationMessage message) {
        log.info("Received order notification: {}", message.getOrderNumber());

        // Log the notification
        logNotification(message);

        // Send email
        sendEmailNotification(message);
    }

    private void logNotification(OrderNotificationMessage message) {
        log.info("====================================");
        log.info("📦 New Order");
        log.info("====================================");
        log.info("Hi {},", message.getUserName());
        log.info("You have new order!");
        log.info("Code: {}", message.getOrderNumber());
        log.info("Total price: {} VND", message.getTotalAmount());
        log.info("Payment method: COD");
        log.info("====================================");
    }

    private void sendEmailNotification(OrderNotificationMessage message) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom("noreply@ecomgeek.com");
            helper.setTo(message.getUserEmail());
            helper.setSubject("Order Confirmation #" + message.getOrderNumber());

            DecimalFormat df = new DecimalFormat("#,###");
            String formattedAmount = df.format(message.getTotalAmount());

            String htmlContent = String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                        .content { padding: 20px; background-color: #f9f9f9; }
                        .order-info { background-color: white; padding: 15px; margin: 15px 0; border-radius: 5px; }
                        .footer { text-align: center; padding: 20px; color: #666; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>Order Confirmation</h1>
                        </div>
                        <div class="content">
                            <h2>Hi %s,</h2>
                            <p>Thank you for your order! Your order has been confirmed and will be processed soon.</p>
                            
                            <div class="order-info">
                                <h3>Order Details:</h3>
                                <p><strong>Order Number:</strong> %s</p>
                                <p><strong>Total Amount:</strong> %s VND</p>
                                <p><strong>Payment Method:</strong> Cash on Delivery (COD)</p>
                                <p><strong>Status:</strong> Confirmed</p>
                                <p><strong>Order Date:</strong> %s</p>
                            </div>
                            
                            <p>We will notify you when your order is shipped. You can pay in cash when you receive your order.</p>
                            
                            <p>If you have any questions, please contact our customer service.</p>
                        </div>
                        <div class="footer">
                            <p>Thank you for shopping with EcomGeek!</p>
                            <p>&copy; 2025 EcomGeek. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """,
                    message.getUserName(),
                    message.getOrderNumber(),
                    formattedAmount,
                    message.getCreatedAt().toString()
            );

            helper.setText(htmlContent, true);

            mailSender.send(mimeMessage);
            log.info("Email sent successfully to: {}", message.getUserEmail());

        } catch (MessagingException e) {
            log.error("Failed to send email notification to: {}", message.getUserEmail(), e);
            // Could implement retry logic or dead letter queue here
        } catch (Exception e) {
            log.error("Unexpected error while sending email", e);
        }
    }
}