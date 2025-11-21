package com.example.pr6.controller.api;

import com.example.pr6.model.ShopOrder;
import com.example.pr6.model.User;
import com.example.pr6.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderService orderService;

    @GetMapping
    public List<ShopOrder> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShopOrder> getOrderById(@PathVariable Long id) {
        ShopOrder order = orderService.getOrderById(id);
        return order != null ? ResponseEntity.ok(order) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ShopOrder createOrder(@RequestBody ShopOrder order) {
        return orderService.saveOrder(order);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShopOrder> updateOrder(@PathVariable Long id, @RequestBody ShopOrder order) {
        ShopOrder existing = orderService.getOrderById(id);
        if (existing == null) return ResponseEntity.notFound().build();
        order.setId(id);
        return ResponseEntity.ok(orderService.saveOrder(order));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.ok().build();
    }
}
