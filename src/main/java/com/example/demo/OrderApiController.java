package com.example.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderApiController {
    private final TradeOrderService orderService;

    public OrderApiController(TradeOrderService orderService) {
        this.orderService = orderService;
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'ANALYST', 'ADMIN')")
    public ResponseEntity<List<TradeOrder>> getAllOrders(
            @RequestParam(required = false, defaultValue = "id") String sort) {
        return ResponseEntity.ok(orderService.getAllSorted(sort));
    }

    // Создать новую заявку
    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    public ResponseEntity<TradeOrder> createOrder(@RequestBody TradeOrder order, Authentication auth) {
        return ResponseEntity.ok(orderService.addOrder(order, auth.getName()));
    }

    // Изменить статус
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TradeOrder> updateStatus(@PathVariable Long id,
                                                   @RequestParam boolean executed,
                                                   Authentication auth) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, executed, auth.getName()));
    }

    // Удалить
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}