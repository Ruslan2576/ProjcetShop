package com.example.shopproject.controllers;

import com.example.shopproject.dto.GoodsFilter;
import com.example.shopproject.models.Basket;
import com.example.shopproject.services.BasketService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class BasketController {
    private final BasketService basketService;

    @PostMapping("/basket/add")
    public String add(Long id, GoodsFilter goodsFilter,
                      @AuthenticationPrincipal UserDetails user) {
        basketService.addToBasket(id, user.getUsername());

        String redirectUrl = UriComponentsBuilder.fromPath("/goods")
                .queryParam("size", goodsFilter.getSize())
                .queryParam("page", goodsFilter.getPage())
                .queryParam("sortBy", goodsFilter.getSortBy())
                .queryParam("category", goodsFilter.getCategory())
                .build()
                .encode()
                .toUriString();

        return "redirect:" + redirectUrl;
    }

    @GetMapping("/basket")
    public String basket(@AuthenticationPrincipal UserDetails user, Model model) {
        Basket basket = basketService.getBasket(user.getUsername());
        model.addAttribute("basket", basket);

        BigDecimal total = basket == null || basket.getItems() == null
                ? BigDecimal.ZERO
                : basket.getItems().stream()
                .map(i -> i.getGoods().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("total", total);
        return "basket";
    }

    @PostMapping("/basket/remove/{goodsId}")
    public String remove(@PathVariable Long goodsId,
                         @AuthenticationPrincipal UserDetails user) {
        basketService.removeFromBasket(goodsId, user.getUsername());
        return "redirect:/basket";
    }

    @PostMapping("/basket/update/{goodsId}")
    public String update(@PathVariable Long goodsId,
                         @RequestParam int quantity,
                         @AuthenticationPrincipal UserDetails user) {

        basketService.updateQuantity(goodsId, quantity, user.getUsername());
        return "redirect:/basket";
    }
}
