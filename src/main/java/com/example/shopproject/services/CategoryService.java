package com.example.shopproject.services;

import com.example.shopproject.models.Category;
import com.example.shopproject.repositories.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repository;

    public List<Category> getAllCategories() {
        return repository.findAll();
    }
}
