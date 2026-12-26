package com.example.shopproject.controllers;

import com.example.shopproject.services.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AdminController {
    private final GoodsService goodsService;

    @GetMapping("/admin")
    public String adminPage(Model model) {
        model.addAttribute("goods", goodsService.getAllGoods());
        return "admin-page";
    }

    @PostMapping("/admin/delete/{id}")
    public String delete(@PathVariable Long id) {
        goodsService.deleteGoods(id);
        return "redirect:/admin";
    }
}
