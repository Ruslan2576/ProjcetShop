package com.example.shopproject.services;

import com.example.shopproject.dto.GoodsDTO;
import com.example.shopproject.exception.GoodsNotFoundException;
import com.example.shopproject.models.Category;
import com.example.shopproject.models.Goods;
import com.example.shopproject.models.Photo;
import com.example.shopproject.models.User;
import com.example.shopproject.repositories.CategoryRepository;
import com.example.shopproject.repositories.GoodsRepository;
import com.example.shopproject.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GoodsService {
    private final GoodsRepository goodsRepository;
    private final CategoryRepository categoryRepository;
    private final StorageService storageService;
    private final UserRepository userRepository;

    public List<Goods> getAllGoods() {
        return goodsRepository.findByDeletedFalse(Pageable.unpaged()).getContent();
    }

    public Goods getGoodsById(Long id) {
        return goodsRepository.findById(id).orElseThrow(GoodsNotFoundException::new);
    }

    public void saveGoods(GoodsDTO form, String username) {
        Category category = categoryRepository
                .findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));

        User managedUser = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        Goods goods = new Goods();
        goods.setPrice(form.getPrice());
        goods.setTitle(form.getTitle());
        goods.setDescription(form.getDescription());
        goods.setCategory(category);
        goods.setUser(managedUser);

        List<Photo> photos = new ArrayList<>();
        if (form.getPhotos() != null) {
            for (var file : form.getPhotos()) {
                if (!file.isEmpty()) {
                    String path = storageService.save(file);
                    Photo photo = new Photo();
                    photo.setPhotoPath(path);
                    photo.setGoods(goods);
                    photos.add(photo);
                }
            }
        }

        goods.setPhotos(photos);
        goodsRepository.save(goods);
    }

    public Page<Goods> search(String category, String query, Pageable pageable) {
        boolean hasQuery = query != null && !query.isBlank();
        boolean hasCategory = category != null && !category.isBlank();

        if (hasCategory && hasQuery) {
            return goodsRepository.findByCategoryAndQuery(category, query, pageable);
        }

        if (hasQuery) {
            return goodsRepository.findByQuery(query, pageable);
        }

        if (hasCategory) {
            return goodsRepository.findByCategoryNameAndDeletedFalse(category, pageable);
        }

        return goodsRepository.findByDeletedFalse(pageable);
    }

    @Transactional
    public void deleteGoods(Long id) {
        Goods goods = goodsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        goods.setDeleted(true);
        goodsRepository.save(goods);
    }
}