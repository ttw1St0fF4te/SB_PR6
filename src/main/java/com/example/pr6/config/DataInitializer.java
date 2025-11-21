package com.example.pr6.config;

import com.example.pr6.model.*;
import com.example.pr6.repository.*;
import com.example.pr6.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final SizeRepository sizeRepository;
    private final ProductRepository productRepository;
    private final ProductStockRepository productStockRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            // Create Users
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin");
            admin.setRole(Role.ADMIN);
            userService.registerUser(admin);

            User manager = new User();
            manager.setUsername("manager");
            manager.setPassword("manager");
            manager.setRole(Role.MANAGER);
            userService.registerUser(manager);

            User user = new User();
            user.setUsername("user");
            user.setPassword("user");
            user.setRole(Role.USER);
            userService.registerUser(user);
        }

        if (categoryRepository.count() == 0) {
            Category c1 = new Category(); c1.setName("Shirts"); categoryRepository.save(c1);
            Category c2 = new Category(); c2.setName("Pants"); categoryRepository.save(c2);
            
            Brand b1 = new Brand(); b1.setName("Nike"); brandRepository.save(b1);
            Brand b2 = new Brand(); b2.setName("Adidas"); brandRepository.save(b2);
            
            Size s1 = new Size(); s1.setName("M"); sizeRepository.save(s1);
            Size s2 = new Size(); s2.setName("L"); sizeRepository.save(s2);
            
            Product p1 = new Product();
            p1.setName("Cool Shirt");
            p1.setDescription("Very cool shirt");
            p1.setPrice(new BigDecimal("29.99"));
            p1.setCategory(c1);
            p1.setBrand(b1);
            productRepository.save(p1);

            ProductStock stock = new ProductStock();
            stock.setProduct(p1);
            stock.setSize(s1);
            stock.setQuantity(10);
            productStockRepository.save(stock);
        }
    }
}
