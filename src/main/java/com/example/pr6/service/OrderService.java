package com.example.pr6.service;

import com.example.pr6.model.*;
import com.example.pr6.repository.OrderItemRepository;
import com.example.pr6.repository.ProductStockRepository;
import com.example.pr6.repository.ShopOrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final ShopOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductStockRepository productStockRepository;

    public List<ShopOrder> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<ShopOrder> getAllOrders() { return orderRepository.findAll(); }
    public ShopOrder getOrderById(Long id) { return orderRepository.findById(id).orElse(null); }
    public void deleteOrder(Long id) { orderRepository.deleteById(id); }
    public ShopOrder saveOrder(ShopOrder order) { return orderRepository.save(order); }

    public void updateOrderStatus(Long id, OrderStatus status) {
        ShopOrder order = getOrderById(id);
        if (order != null) {
            order.setStatus(status);
            orderRepository.save(order);
        }
    }

    @Transactional
    public ShopOrder createOrder(User user, List<OrderItem> items) {
        ShopOrder order = new ShopOrder();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        
        BigDecimal total = BigDecimal.ZERO;
        
        // Save order first to get ID? No, we need to save items with order reference.
        // But we can set the order in items.
        
        order = orderRepository.save(order);

        for (OrderItem item : items) {
            ProductStock stock = productStockRepository.findById(item.getProductStock().getId())
                    .orElseThrow(() -> new RuntimeException("Stock not found"));
            
            if (stock.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("Недостаточно товара на складе: " + stock.getProduct().getName());
            }
            
            stock.setQuantity(stock.getQuantity() - item.getQuantity());
            productStockRepository.save(stock);
            
            item.setOrder(order);
            item.setPrice(stock.getProduct().getPrice()); // Set price at time of order
            orderItemRepository.save(item);
            
            total = total.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }
}
