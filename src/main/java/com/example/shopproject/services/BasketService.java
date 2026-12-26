package com.example.shopproject.services;

import com.example.shopproject.models.Basket;
import com.example.shopproject.models.BasketItem;
import com.example.shopproject.models.Goods;
import com.example.shopproject.models.User;
import com.example.shopproject.repositories.BasketItemRepository;
import com.example.shopproject.repositories.BasketRepository;
import com.example.shopproject.repositories.GoodsRepository;
import com.example.shopproject.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BasketService {
    private final BasketRepository basketRepository;
    private final BasketItemRepository basketItemRepository;
    private final GoodsRepository goodsRepository;
    private final UserRepository userRepository;

    @Transactional
    public void addToBasket(Long goodsId, String username) {
        Basket basket = getOrCreateBasket(username);
        Goods goods = goodsRepository.findById(goodsId)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        BasketItem item = basketItemRepository
                .findByBasketIdAndGoodsId(basket.getId(), goodsId)
                .orElse(null);

        if (item == null) {
            item = new BasketItem();
            item.setBasket(basket);
            item.setGoods(goods);
            item.setQuantity(1);
        } else {
            item.setQuantity(item.getQuantity() + 1);
        }

        basketItemRepository.save(item);
    }


    @Transactional
    public void removeFromBasket(Long goodsId, String username) {
        Basket basket = getBasket(username);
        if (basket == null) return;

        basket.getItems().removeIf(g -> g.getGoods().getId().equals(goodsId));
        basketRepository.save(basket);
    }

    @Transactional
    public void updateQuantity(Long goodsId, int quantity, String username) {
        Basket basket = getBasket(username);
        if (basket == null) return;

        BasketItem item = basket.getItems().stream()
                .filter(i -> i.getGoods().getId().equals(goodsId))
                .findFirst()
                .orElse(null);

        if (item == null) return;

        if (quantity <= 0) {
            basket.getItems().remove(item);
            basketRepository.save(basket);
        } else {
            item.setQuantity(quantity);
            basketItemRepository.save(item);
        }
    }

    public Basket getOrCreateBasket(String username) {
        User user = findUser(username);

        if (user.getBasket() != null) {
            return basketRepository.findById(user.getBasket().getId()).orElseThrow();
        }

        Basket basket = new Basket();
        basket = basketRepository.save(basket);
        user.setBasket(basket);
        userRepository.save(user);
        return basket;
    }

    public Basket getBasket(String username) {
        User user = findUser(username);
        if (user.getBasket() == null) return null;

        Basket basket = basketRepository.findByIdWithItems(user.getBasket().getId()).orElse(null);
        if (basket != null) {
            basket.getItems().removeIf(i -> i.getGoods().isDeleted());
            basketRepository.save(basket);
        }
        return basket;
    }

    @Transactional
    public void clearBasket(String username) {
        Basket basket = getBasket(username);
        if (basket == null) return;

        basket.getItems().clear();
        basketRepository.save(basket);
    }

    public User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
    }

    public BigDecimal calculate(Basket basket) {
        return basket.getItems().stream()
                .map(i -> i.getGoods().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
