package com.example.shopproject.repositories;

import com.example.shopproject.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("select distinct o from Order o " +
            "left join fetch o.items i " +
            "left join fetch i.goods " +
            "where o.user.username = :username " +
            "order by o.createdAt desc")
    List<Order> findByUsernameWithItems(@Param("username") String username);


}
