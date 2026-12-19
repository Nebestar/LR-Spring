package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class TradeOrderController {
    private final TradeOrderService orderService;

    @Autowired
    public TradeOrderController(TradeOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String category,
                        Authentication authentication,
                        Model model) {
        model.addAttribute("orders", orderService.getOrders(keyword, category));
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedCategory", category != null ? category : "Все");
        model.addAttribute("currentUsername", authentication.getName());
        model.addAttribute("currentRoles", authentication.getAuthorities().toString());
        return "index";
    }

    // Размещать заявки - клиент и админ
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    @PostMapping("/addOrder")
    public String addOrder(@ModelAttribute TradeOrder order) {
        orderService.addOrder(order);
        return "redirect:/";
    }

    // Удалять заявки - админ
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/deleteOrder/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return "redirect:/";
    }

    // Менять статус исполнения заявки - админ
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/updateOrder/{id}")
    public String updateOrder(@PathVariable Long id, @RequestParam boolean executed) {
        orderService.updateOrderStatus(id, executed);
        return "redirect:/";
    }

    // Оставлять/редактировать коммы - аналитик и админ
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @PostMapping("/commentOrder/{id}")
    public String commentOrder(@PathVariable Long id, @RequestParam String comment) {
        orderService.updateOrderComment(id, comment);
        return "redirect:/";
    }
}