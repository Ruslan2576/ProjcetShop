package com.example.shopproject.controllers;

import com.example.shopproject.dto.PaymentDTO;
import com.example.shopproject.models.Basket;
import com.example.shopproject.models.Order;
import com.example.shopproject.services.BasketService;
import com.example.shopproject.services.EmailService;
import com.example.shopproject.services.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class PaymentController {
    private final BasketService basketService;
    private final OrderService orderService;
    private final EmailService emailService;

    @GetMapping("/payment")
    public String paymentPage(@AuthenticationPrincipal UserDetails user, Model model) {
        Basket basket = basketService.getBasket(user.getUsername());
        if (basket == null || basket.getItems().isEmpty()) {
            return "redirect:/basket";
        }

        BigDecimal total = basketService.calculate(basket);

        model.addAttribute("total", total);
        model.addAttribute("payment", new PaymentDTO());
        return "payment";
    }

    @PostMapping("/payment")
    public String pay(@Valid @ModelAttribute("payment") PaymentDTO payment,
                      BindingResult bd,
                      @AuthenticationPrincipal UserDetails user,
                      Model model) {

        if (bd.hasErrors()) {
            return paymentError(user, model);
        }

        Order order = orderService.createOrder(user.getUsername());
        emailService.sendOrderReceipt(order);

        return "redirect:/order/success";
    }

    private String paymentError(UserDetails user, Model model) {
        Basket basket = basketService.getBasket(user.getUsername());
        BigDecimal total = basketService.calculate(basket);
        model.addAttribute("total", total);
        return "payment";
    }
}