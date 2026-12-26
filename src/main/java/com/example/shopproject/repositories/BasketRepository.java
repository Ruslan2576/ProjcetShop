package com.example.shopproject.repositories;

import com.example.shopproject.models.Basket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BasketRepository extends JpaRepository<Basket, Long> {

    @Query("select b from Basket b left join fetch b.items i left join fetch i.goods where b.id = :id")
    Optional<Basket> findByIdWithItems(@Param("id") Long id);
}
