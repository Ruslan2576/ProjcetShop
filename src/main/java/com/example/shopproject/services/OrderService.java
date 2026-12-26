package com.example.shopproject.services;

import com.example.shopproject.models.Basket;
import com.example.shopproject.models.Order;
import com.example.shopproject.models.OrderItem;
import com.example.shopproject.models.User;
import com.example.shopproject.repositories.OrderRepository;
import com.example.shopproject.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final BasketService basketService;
    private final UserRepository userRepository;

    @Transactional
    public Order createOrder(String username) {
        Basket basket = basketService.getBasket(username);
        if (basket == null || basket.getItems().isEmpty()) {
            throw new RuntimeException("Корзина пуста");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Order order = new Order();
        order.setUser(user);

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (var bi : basket.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setGoods(bi.getGoods());
            oi.setQuantity(bi.getQuantity());
            oi.setPrice(bi.getGoods().getPrice());
            items.add(oi);

            total = total.add(
                    bi.getGoods().getPrice().multiply(BigDecimal.valueOf(bi.getQuantity()))
            );
        }

        order.setItems(items);
        order.setTotal(total);
        order = orderRepository.save(order);

        basketService.clearBasket(username);
        return order;
    }

    public List<Order> getOrders(String username) {
        return orderRepository.findByUsernameWithItems(username);
    }
}
