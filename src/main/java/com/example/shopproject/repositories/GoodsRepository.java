package com.example.shopproject.repositories;


import com.example.shopproject.models.Goods;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface GoodsRepository extends JpaRepository<Goods, Long> {
    Page<Goods> findByCategoryNameAndDeletedFalse(String category, Pageable pageable);

    @Query("select g from Goods g where g.deleted = false and (" +
            "lower(g.title) like lower(concat('%', :query, '%')) or " +
            "lower(g.description) like lower(concat('%', :query, '%')))"
    )
    Page<Goods> findByQuery(@Param("query") String query, Pageable pageable);

    @Query("select g from Goods g where g.deleted = false and (" +
            "g.category.name = :category and (" +
            "lower(g.title) like lower(concat('%', :query, '%')) or " +
            "lower(g.description) like lower(concat('%', :query, '%'))))"
    )
    Page<Goods> findByCategoryAndQuery(@Param("category") String category,
                                           @Param("query") String query,
                                           Pageable pageable);

    Page<Goods> findByDeletedFalse(Pageable pageable);
}
