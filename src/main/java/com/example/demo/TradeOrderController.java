package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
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

    // Главная страница
    @GetMapping("/")
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String category,
                        Model model) {
        model.addAttribute("orders", orderService.getOrders(keyword, category));
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedCategory", category != null ? category : "Все");
        return "index";
    }

    // Добавление новой заявки
    @PostMapping("/addOrder")
    public String addOrder(@ModelAttribute TradeOrder order) {
        orderService.addOrder(order);
        return "redirect:/";
    }

    // Удаление
    @GetMapping("/deleteOrder/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return "redirect:/";
    }
    // статус заявки
    @PostMapping("/updateOrder/{id}")
    public String updateOrder(@PathVariable Long id, @RequestParam boolean executed) {
        orderService.updateOrderStatus(id, executed);
        return "redirect:/";
    }
    // Добавление или изменение комментария к заявке
    @PostMapping("/commentOrder/{id}")
    public String commentOrder(@PathVariable Long id, @RequestParam String comment) {
        orderService.updateOrderComment(id, comment);
        return "redirect:/";
    }
}