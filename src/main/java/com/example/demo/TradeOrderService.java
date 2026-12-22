package com.example.demo;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class TradeOrderService {
    private final TradeOrderRepository orderRepository;
    private final AppUserRepository userRepository;
    private final OrderExecutionRepository executionRepository;
    private final OrderHistoryRepository historyRepository;

    public TradeOrderService(TradeOrderRepository orderRepository,
                             AppUserRepository userRepository,
                             OrderExecutionRepository executionRepository,
                             OrderHistoryRepository historyRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.executionRepository = executionRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public TradeOrder addOrder(TradeOrder order, String username) {
        if (order.getTicker() != null) {
            order.setTicker(order.getTicker().trim().toUpperCase());
        }
        if (order.getPriority() == null || order.getPriority().isBlank()) {
            order.setPriority("Обычный");
        }
        order.setCreatedAt(LocalDateTime.now());
        userRepository.findByUsername(username).ifPresent(order::setUser);
        return orderRepository.save(order);
    }

    public List<TradeOrder> getOrders(String keyword, String category) {
        String kw = (keyword == null) ? "" : keyword.trim();
        String cat = (category == null || category.isBlank()) ? "Все" : category;
        return orderRepository.searchOrders(kw, cat);
    }

    public List<TradeOrder> getAllSorted(String sortBy) {
        if ("total".equalsIgnoreCase(sortBy)) {
            List<TradeOrder> list = orderRepository.findAll();
            list.sort(Comparator.comparingDouble(TradeOrder::getTotalAmount).reversed());
            return list;
        }
        Sort sort = switch (sortBy == null ? "id" : sortBy.toLowerCase()) {
            case "ticker" -> Sort.by("ticker").ascending();
            case "price" -> Sort.by("price").descending();
            default -> Sort.by("id").ascending();
        };
        return orderRepository.findAll(sort);
    }

    @Transactional
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    @Transactional
    public TradeOrder updateOrderStatus(Long id, boolean executed, String changedBy) {
        TradeOrder order = orderRepository.findById(id).orElseThrow();
        String oldStatus = order.isExecuted() ? "Исполнена" : "Ожидает";
        String newStatus = executed ? "Исполнена" : "Ожидает";
        order.setExecuted(executed);
        TradeOrder saved = orderRepository.save(order);
        historyRepository.save(new OrderHistory(oldStatus, newStatus, changedBy, saved));
        return saved;
    }

    @Transactional
    public void updateOrderComment(Long id, String comment) {
        TradeOrder order = orderRepository.findById(id).orElseThrow();
        order.setComment(comment);
        orderRepository.save(order);
    }

    @Transactional
    public void addExecutionStep(Long orderId, String description) {
        TradeOrder order = orderRepository.findById(orderId).orElseThrow();
        executionRepository.save(new OrderExecution(description, order));
    }
}