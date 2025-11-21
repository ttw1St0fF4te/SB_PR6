package com.example.pr6.controller;

import com.example.pr6.model.Product;
import com.example.pr6.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final SizeService sizeService;
    private final StockService stockService;

    @GetMapping("/products")
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "manager/products";
    }

    @GetMapping("/products/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("brands", brandService.getAllBrands());
        return "manager/product_form";
    }

    @PostMapping("/products")
    public String saveProduct(@Valid @ModelAttribute Product product, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("brands", brandService.getAllBrands());
            return "manager/product_form";
        }
        productService.saveProduct(product);
        return "redirect:/manager/products";
    }

    @GetMapping("/products/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("brands", brandService.getAllBrands());
        return "manager/product_form";
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
        } catch (Exception e) {
            String errorMessage = "Невозможно удалить товар, так как он используется в заказах или на складе";
            String encodedError = java.net.URLEncoder.encode(errorMessage, java.nio.charset.StandardCharsets.UTF_8);
            return "redirect:/manager/products?error=" + encodedError;
        }
        return "redirect:/manager/products";
    }

    // Stocks
    @GetMapping("/stocks")
    public String listStocks(Model model) {
        model.addAttribute("stocks", stockService.getAllStocks());
        return "manager/stocks";
    }

    @GetMapping("/stocks/new")
    public String newStockForm(Model model) {
        model.addAttribute("stock", new com.example.pr6.model.ProductStock());
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("sizes", sizeService.getAllSizes());
        return "manager/stock_form";
    }

    @GetMapping("/stocks/edit/{id}")
    public String editStock(@PathVariable Long id, Model model) {
        model.addAttribute("stock", stockService.getStockById(id));
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("sizes", sizeService.getAllSizes());
        return "manager/stock_form";
    }

    @PostMapping("/stocks")
    public String saveStock(@Valid @ModelAttribute com.example.pr6.model.ProductStock stock, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("products", productService.getAllProducts());
            model.addAttribute("sizes", sizeService.getAllSizes());
            return "manager/stock_form";
        }

        // Check if stock exists for this product and size
        if (stock.getId() == null) {
            com.example.pr6.model.ProductStock existing = stockService.findByProductAndSize(stock.getProduct().getId(), stock.getSize().getId());
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + stock.getQuantity());
                stockService.saveStock(existing);
                return "redirect:/manager/stocks";
            }
        }

        stockService.saveStock(stock);
        return "redirect:/manager/stocks";
    }

    @GetMapping("/stocks/delete/{id}")
    public String deleteStock(@PathVariable Long id) {
        try {
            stockService.deleteStock(id);
        } catch (Exception e) {
            String errorMessage = "Невозможно удалить запись склада, так как она используется в заказах";
            String encodedError = java.net.URLEncoder.encode(errorMessage, java.nio.charset.StandardCharsets.UTF_8);
            return "redirect:/manager/stocks?error=" + encodedError;
        }
        return "redirect:/manager/stocks";
    }
}
