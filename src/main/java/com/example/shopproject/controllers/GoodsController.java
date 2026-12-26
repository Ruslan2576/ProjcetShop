package com.example.shopproject.controllers;

import com.example.shopproject.dto.GoodsDTO;
import com.example.shopproject.dto.GoodsFilter;
import com.example.shopproject.models.Category;
import com.example.shopproject.models.Goods;
import com.example.shopproject.models.Photo;
import com.example.shopproject.models.User;
import com.example.shopproject.services.CategoryService;
import com.example.shopproject.services.GoodsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;


@Controller
@RequiredArgsConstructor
public class GoodsController {
    private final GoodsService goodsService;
    private final CategoryService categoryService;

    @GetMapping("/goods")
    public String showAllGoods(GoodsFilter goodsFilter, Model model) {
        Pageable pageable = PageRequest.of(goodsFilter.getPage(), goodsFilter.getSize(), Sort.by(goodsFilter.getSortBy()));
        Page<Goods> goodsPage = goodsService.search(goodsFilter.getCategory(), goodsFilter.getQuery(), pageable);

        model.addAttribute("goods", goodsPage.getContent());
        model.addAttribute("totalPages", goodsPage.getTotalPages());
        model.addAttribute("totalGoods", goodsPage.getTotalElements());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("selectedCategory", goodsFilter.getCategory());
        model.addAttribute("sortBy", goodsFilter.getSortBy());
        model.addAttribute("size", goodsFilter.getSize());
        model.addAttribute("currentPage", goodsFilter.getPage());
        model.addAttribute("query", goodsFilter.getQuery());
        return "index";
    }

    @GetMapping("/show-details")
    public String showDetailsOfGoods(@RequestParam Long id, GoodsFilter goodsFilter, Model model) {
        model.addAttribute("goods", goodsService.getGoodsById(id));
        model.addAttribute("size", goodsFilter.getSize());
        model.addAttribute("currentPage", goodsFilter.getPage());
        model.addAttribute("selectedCategory", goodsFilter.getCategory());
        model.addAttribute("sortBy", goodsFilter.getSortBy());
        return "show-details";
    }

    @GetMapping("/create")
    public String create(GoodsFilter goodsFilter, Model model) {
        model.addAttribute("goodsFilter", goodsFilter);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "add-goods";
    }

    @PostMapping("/add-goods")
    public String add(@Valid @ModelAttribute("form") GoodsDTO form,
                      @AuthenticationPrincipal UserDetails user,
                      GoodsFilter goodsFilter) {
        goodsService.saveGoods(form, user.getUsername());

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
}
