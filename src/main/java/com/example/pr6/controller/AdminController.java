package com.example.pr6.controller;

import com.example.pr6.model.*;
import com.example.pr6.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final SizeService sizeService;
    private final OrderService orderService;

    // Users
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.getUserById(id));
        return "admin/user_form";
    }

    @PostMapping("/users")
    public String saveUser(@Valid @ModelAttribute User user, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/user_form";
        }
        userService.updateUser(user);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    // Categories
    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/categories";
    }

    @GetMapping("/categories/new")
    public String newCategory(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category_form";
    }

    @GetMapping("/categories/edit/{id}")
    public String editCategory(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.getCategoryById(id));
        return "admin/category_form";
    }

    @PostMapping("/categories")
    public String saveCategory(@Valid @ModelAttribute Category category, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/category_form";
        }
        categoryService.saveCategory(category);
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
        } catch (Exception e) {
            String errorMessage = "Невозможно удалить категорию, так как к ней привязаны товары";
            String encodedError = java.net.URLEncoder.encode(errorMessage, java.nio.charset.StandardCharsets.UTF_8);
            return "redirect:/admin/categories?error=" + encodedError;
        }
        return "redirect:/admin/categories";
    }

    // Brands
    @GetMapping("/brands")
    public String listBrands(Model model) {
        model.addAttribute("brands", brandService.getAllBrands());
        return "admin/brands";
    }

    @GetMapping("/brands/new")
    public String newBrand(Model model) {
        model.addAttribute("brand", new Brand());
        return "admin/brand_form";
    }

    @GetMapping("/brands/edit/{id}")
    public String editBrand(@PathVariable Long id, Model model) {
        model.addAttribute("brand", brandService.getBrandById(id));
        return "admin/brand_form";
    }

    @PostMapping("/brands")
    public String saveBrand(@Valid @ModelAttribute Brand brand, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/brand_form";
        }
        brandService.saveBrand(brand);
        return "redirect:/admin/brands";
    }

    @GetMapping("/brands/delete/{id}")
    public String deleteBrand(@PathVariable Long id) {
        try {
            brandService.deleteBrand(id);
        } catch (Exception e) {
            String errorMessage = "Невозможно удалить бренд, так как к нему привязаны товары";
            String encodedError = java.net.URLEncoder.encode(errorMessage, java.nio.charset.StandardCharsets.UTF_8);
            return "redirect:/admin/brands?error=" + encodedError;
        }
        return "redirect:/admin/brands";
    }

    // Sizes
    @GetMapping("/sizes")
    public String listSizes(Model model) {
        model.addAttribute("sizes", sizeService.getAllSizes());
        return "admin/sizes";
    }

    @GetMapping("/sizes/new")
    public String newSize(Model model) {
        model.addAttribute("size", new Size());
        return "admin/size_form";
    }

    @GetMapping("/sizes/edit/{id}")
    public String editSize(@PathVariable Long id, Model model) {
        model.addAttribute("size", sizeService.getSizeById(id));
        return "admin/size_form";
    }

    @PostMapping("/sizes")
    public String saveSize(@Valid @ModelAttribute Size size, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/size_form";
        }
        sizeService.saveSize(size);
        return "redirect:/admin/sizes";
    }

    @GetMapping("/sizes/delete/{id}")
    public String deleteSize(@PathVariable Long id) {
        try {
            sizeService.deleteSize(id);
        } catch (Exception e) {
            String errorMessage = "Невозможно удалить размер, так как он используется на складе";
            String encodedError = java.net.URLEncoder.encode(errorMessage, java.nio.charset.StandardCharsets.UTF_8);
            return "redirect:/admin/sizes?error=" + encodedError;
        }
        return "redirect:/admin/sizes";
    }

    // Orders
    @GetMapping("/orders")
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/orders";
    }

    @GetMapping("/orders/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return "redirect:/admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        orderService.updateOrderStatus(id, status);
        return "redirect:/admin/orders";
    }
}
