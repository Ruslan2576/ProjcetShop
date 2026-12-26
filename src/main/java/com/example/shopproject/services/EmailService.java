package com.example.shopproject.services;

import com.example.shopproject.models.Order;
import com.example.shopproject.models.OrderItem;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendOrderReceipt(Order order) {
        String email = order.getUser().getEmail();
        if (email == null || email.isBlank()) return;

        StringBuilder text = new StringBuilder();
        text.append("Спасибо за заказ №").append(order.getId()).append("!\n\n");
        text.append("Состав заказа:\n");
        for (OrderItem item : order.getItems()) {
            text.append("- ")
                    .append(item.getGoods().getTitle())
                    .append(" × ").append(item.getQuantity())
                    .append(" = ").append(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .append(" руб\n");
        }
        text.append("\nИтого: ").append(order.getTotal()).append(" руб\n");
        text.append("Дата: ").append(order.getCreatedAt()).append("\n");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Чек по заказу №" + order.getId());
        message.setText(text.toString());
        mailSender.send(message);
    }
}