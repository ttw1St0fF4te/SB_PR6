package com.example.pr6.service;

import com.example.pr6.model.ProductStock;
import com.example.pr6.repository.ProductStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {
    private final ProductStockRepository productStockRepository;

    public List<ProductStock> getAllStocks() { return productStockRepository.findAll(); }
    public ProductStock getStockById(Long id) { return productStockRepository.findById(id).orElse(null); }
    public List<ProductStock> getStockByProductId(Long productId) { return productStockRepository.findByProductId(productId); }
    
    public ProductStock findByProductAndSize(Long productId, Long sizeId) {
        return productStockRepository.findByProductIdAndSizeId(productId, sizeId).orElse(null);
    }

    public ProductStock saveStock(ProductStock stock) { return productStockRepository.save(stock); }
    public void deleteStock(Long id) { productStockRepository.deleteById(id); }
}
