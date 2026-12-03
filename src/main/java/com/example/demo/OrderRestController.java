package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
public class OrderRestController {

    private final List<String> tradeOrders = new ArrayList<>();
    private static final int MAX_ORDERS = 5;

    @GetMapping("/api")
    public String welcome() {
        return "Securities Trading System API is running! Use /orders to manage trade orders.";
    }
    // Получить список всех торговых заявок
    @GetMapping("/orders")
    public List<String> getAllOrders() {
        return tradeOrders;
    }
    // Создать новую заявку на покупку/продажу ценных бумаг
    @PostMapping("/orders")
    public String createOrder(@RequestBody(required = false) String order) {
        if (order == null || order.trim().isEmpty()) {
            return "Error: Trade order cannot be empty!";
        }
        if (tradeOrders.size() >= MAX_ORDERS) {
            tradeOrders.remove(0); // Удаление самой старой заявки при превышении лимита
        }
        tradeOrders.add(order);
        return "Trade order created successfully!";
    }
    // Обновить заявку по индексу
    @PutMapping("/orders/{index}")
    public String updateOrder(@PathVariable int index, @RequestBody(required = false) String order) {
        if (order == null || order.trim().isEmpty()) {
            return "Error: Updated order cannot be empty!";
        }
        if (index >= 0 && index < tradeOrders.size()) {
            tradeOrders.set(index, order);
            return "Trade order updated successfully!";
        }
        return "Trade order not found at index " + index;
    }
    // Удалить заявку по индексу
    @DeleteMapping("/orders/{index}")
    public String deleteOrder(@PathVariable int index) {
        if (index >= 0 && index < tradeOrders.size()) {
            tradeOrders.remove(index);
            return "Trade order deleted successfully!";
        }
        return "Trade order not found at index " + index;
    }
    // Очистить книгу заявок
    @DeleteMapping("/orders/clear")
    public String clearAllOrders() {
        tradeOrders.clear();
        return "All trade orders cleared successfully!";
    }
    // Получить заявку по индексу
    @GetMapping("/orders/{index}")
    public String getOrderByIndex(@PathVariable int index) {
        if (index >= 0 && index < tradeOrders.size()) {
            return tradeOrders.get(index);
        }
        return "Trade order not found at index " + index;
    }
    // Подсчитать общее количество активных заявок
    @GetMapping("/orders/count")
    public int countOrders() {
        return tradeOrders.size();
    }
}