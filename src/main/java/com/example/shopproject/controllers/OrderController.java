package com.example.shopproject.controllers;

import com.example.shopproject.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/order/create")
    public String create(@AuthenticationPrincipal UserDetails user) {
        orderService.createOrder(user.getUsername());

        return "redirect:/order/success";
    }

    @GetMapping("/order/success")
    public String success() {
        return "order-success";
    }

    @GetMapping("/orders")
    public String orders(@AuthenticationPrincipal UserDetails user, Model model) {
        model.addAttribute("orders", orderService.getOrders(user.getUsername()));
        return "orders";
    }
}
