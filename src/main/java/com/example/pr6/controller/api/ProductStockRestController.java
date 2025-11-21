package com.example.pr6.controller.api;

import com.example.pr6.model.ProductStock;
import com.example.pr6.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class ProductStockRestController {

    private final StockService stockService;

    @GetMapping
    public List<ProductStock> getAllStocks() {
        return stockService.getAllStocks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductStock> getStockById(@PathVariable Long id) {
        ProductStock stock = stockService.getStockById(id);
        return stock != null ? ResponseEntity.ok(stock) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ProductStock createStock(@RequestBody ProductStock stock) {
        return stockService.saveStock(stock);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductStock> updateStock(@PathVariable Long id, @RequestBody ProductStock stock) {
        ProductStock existing = stockService.getStockById(id);
        if (existing == null) return ResponseEntity.notFound().build();
        stock.setId(id);
        return ResponseEntity.ok(stockService.saveStock(stock));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStock(@PathVariable Long id) {
        stockService.deleteStock(id);
        return ResponseEntity.ok().build();
    }
}
