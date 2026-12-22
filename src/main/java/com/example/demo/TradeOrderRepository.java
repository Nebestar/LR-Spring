package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TradeOrderRepository extends JpaRepository<TradeOrder, Long> {
    @Query("SELECT o FROM TradeOrder o WHERE " +
            "(:keyword = '' OR LOWER(o.ticker) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(COALESCE(o.comment, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:category = 'Все' OR o.category = :category) " +
            "ORDER BY o.id ASC")
    List<TradeOrder> searchOrders(@Param("keyword") String keyword, @Param("category") String category);
}