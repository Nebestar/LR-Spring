package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TradeOrderService {
    private final TradeOrderRepository orderRepository;

    @Autowired
    public TradeOrderService(TradeOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void addOrder(TradeOrder order) {
        if (order.getTicker() != null) {
            order.setTicker(order.getTicker().trim().toUpperCase());
        }
        orderRepository.addOrder(order);
    }

    public List<TradeOrder> getOrders(String keyword, String category) {
        if ((keyword == null || keyword.trim().isEmpty()) &&
                (category == null || category.trim().isEmpty() || category.equals("Все"))) {
            return orderRepository.getAllOrders();
        }
        return orderRepository.searchOrders(keyword, category);
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteOrder(id);
    }

    public void updateOrderStatus(Long id, boolean executed) {
        orderRepository.findById(id).ifPresent(order -> order.setExecuted(executed));
    }

    public void updateOrderComment(Long id, String comment) {
        orderRepository.findById(id).ifPresent(order -> order.setComment(comment));
    }
}