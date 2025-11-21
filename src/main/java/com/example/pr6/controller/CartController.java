package com.example.pr6.controller;

import com.example.pr6.model.*;
import com.example.pr6.service.OrderService;
import com.example.pr6.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class CartController {

    private final OrderService orderService;
    private final StockService stockService;

    // Simple session-based cart or just a form to buy one item for simplicity
    // "don't complicate things"
    
    @PostMapping("/order")
    public String createOrder(@AuthenticationPrincipal User user, 
                              @RequestParam Long productId, 
                              @RequestParam Long sizeId,
                              @RequestParam int quantity) {
        
        // Find stock
        ProductStock stock = stockService.findByProductAndSize(productId, sizeId);
        if (stock == null) {
            return redirectWithError("Товар с выбранным размером не найден");
        }
        
        if (stock.getQuantity() < quantity) {
            return redirectWithError("Недостаточно товара на складе (доступно: " + stock.getQuantity() + ")");
        }
        
        OrderItem item = new OrderItem();
        item.setProductStock(stock);
        item.setQuantity(quantity);
        
        List<OrderItem> items = new ArrayList<>();
        items.add(item);
        
        try {
            orderService.createOrder(user, items);
        } catch (Exception e) {
            return redirectWithError(e.getMessage());
        }
        
        return "redirect:/orders";
    }

    private String redirectWithError(String message) {
        return "redirect:/?error=" + java.net.URLEncoder.encode(message, java.nio.charset.StandardCharsets.UTF_8);
    }

    @GetMapping("/orders")
    public String myOrders(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("orders", orderService.getOrdersByUser(user.getId()));
        return "orders";
    }
}
