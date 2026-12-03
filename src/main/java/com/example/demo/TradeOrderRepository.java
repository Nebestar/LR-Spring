package com.example.demo;

import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class TradeOrderRepository {
    private final List<TradeOrder> orderList = new ArrayList<>();

    public TradeOrderRepository() {
        // Стартовые демо-заявки для наглядности при первом запуске
        orderList.add(new TradeOrder("SBER", "Покупка", "Акции", 10, 285.50, "2026-12-31", "Лимитная заявка на просадке"));
        orderList.add(new TradeOrder("OFZ-26238", "Покупка", "Облигации", 5, 590.00, "2026-12-20", "Долгосрочный портфель"));
    }

    public void addOrder(TradeOrder order) {
        orderList.add(order);
    }

    public List<TradeOrder> getAllOrders() {
        return orderList;
    }

    public Optional<TradeOrder> findById(Long id) {
        return orderList.stream()
                .filter(order -> order.getId().equals(id))
                .findFirst();
    }

    public void deleteOrder(Long id) {
        orderList.removeIf(order -> order.getId().equals(id));
    }

    public List<TradeOrder> searchOrders(String keyword, String category) {
        return orderList.stream()
                .filter(order -> {
                    boolean matchesKeyword = (keyword == null || keyword.trim().isEmpty())
                            || (order.getTicker() != null && order.getTicker().toLowerCase().contains(keyword.toLowerCase()))
                            || (order.getComment() != null && order.getComment().toLowerCase().contains(keyword.toLowerCase()));
                    boolean matchesCategory = (category == null || category.trim().isEmpty() || category.equals("Все"))
                            || category.equals(order.getCategory());
                    return matchesKeyword && matchesCategory;
                })
                .collect(Collectors.toList());
    }
}