package com.example.pr6.repository;

import com.example.pr6.model.ProductStock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductStockRepository extends JpaRepository<ProductStock, Long> {
    List<ProductStock> findByProductId(Long productId);
    Optional<ProductStock> findByProductIdAndSizeId(Long productId, Long sizeId);
}
