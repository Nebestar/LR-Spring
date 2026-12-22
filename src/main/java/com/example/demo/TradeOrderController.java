package com.example.demo;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class TradeOrderController {
    private final TradeOrderService orderService;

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

    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    @PostMapping("/addOrder")
    public String addOrder(@ModelAttribute TradeOrder order, Authentication authentication) {
        orderService.addOrder(order, authentication.getName());
        return "redirect:/";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/deleteOrder/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return "redirect:/";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/updateOrder/{id}")
    public String updateOrder(@PathVariable Long id, @RequestParam boolean executed, Authentication authentication) {
        orderService.updateOrderStatus(id, executed, authentication.getName());
        return "redirect:/";
    }

    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @PostMapping("/commentOrder/{id}")
    public String commentOrder(@PathVariable Long id, @RequestParam String comment) {
        orderService.updateOrderComment(id, comment);
        return "redirect:/";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/addExecution/{id}")
    public String addExecution(@PathVariable Long id, @RequestParam String description) {
        orderService.addExecutionStep(id, description);
        return "redirect:/";
    }
}