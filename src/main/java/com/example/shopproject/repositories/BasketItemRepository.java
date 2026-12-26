package com.example.shopproject.repositories;

import com.example.shopproject.models.BasketItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BasketItemRepository extends JpaRepository<BasketItem, Long> {
    Optional<BasketItem> findByBasketIdAndGoodsId(Long basketId, Long goodsId);
}
