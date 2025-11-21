Индивидуальный проект "Интернет-магазин одежды"

Тема индивидуального проекта
Создание веб-приложения "Интернет-магазин одежды" с использованием Spring Boot, Thymeleaf и PostgreSQL

Цель работы – разработать полнофункциональное веб-приложение для управления интернет-магазином одежды с многоуровневой системой ролей пользователей, каталогом товаров, управлением складскими запасами и системой заказов.

Описание предметной области

Интернет-магазин одежды представляет собой систему электронной коммерции, предназначенную для продажи одежды различных брендов и категорий. Система включает в себя следующие основные компоненты:

Основные сущности предметной области:

1. Пользователи (Users) - система поддерживает три роли:
   - USER - обычные покупатели
   - MANAGER - менеджеры, управляющие товарами и складом
   - ADMIN - администраторы с полными правами доступа

2. Товары (Products) - основной каталог одежды с информацией о названии, описании, цене, категории и бренде

3. Категории (Categories) - классификация товаров (например, "Рубашки", "Брюки")

4. Бренды (Brands) - производители одежды (например, "Nike", "Adidas")

5. Размеры (Sizes) - доступные размеры одежды (S, M, L, XL и т.д.)

6. Складские запасы (ProductStock) - информация о наличии конкретного товара определенного размера на складе

7. Заказы (ShopOrder) - заказы пользователей с информацией о статусе, сумме и дате

8. Элементы заказа (OrderItem) - детализация заказов с указанием товара, размера и количества

Бизнес-процессы:

- Просмотр каталога - пользователи могут просматривать доступные товары
- Оформление заказов - пользователи с ролью USER могут выбирать товары, размеры и оформлять заказы
- Управление товарами - менеджеры могут добавлять/редактировать/удалять товары
- Управление складом - менеджеры контролируют наличие товаров на складе
- Администрирование - администраторы управляют пользователями, категориями, брендами и заказами





Продемонстрировать часть реализации программы

Архитектура приложения

Приложение построено на основе Spring Boot 3.5.7 с использованием следующих технологий:

- Spring Boot - основной фреймворк
- Spring Security - аутентификация и авторизация  
- Spring Data JPA - работа с базой данных
- Thymeleaf - шаблонизатор для веб-интерфейса
- PostgreSQL - система управления базой данных
- Bootstrap - CSS-фреймворк для интерфейса
- Lombok - сокращение boilerplate кода

1. Модели данных (Entity)

Пример сущности User:
```java
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Имя пользователя не может быть пустым")
    @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 4, message = "Пароль должен быть не менее 4 символов")
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<ShopOrder> orders;
    
    // Методы UserDetails...
}
```

Пример сущности Product с связями:
```java
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название не может быть пустым")
    private String name;
    
    private String description;

    @NotNull(message = "Цена обязательна")
    @Min(value = 0, message = "Цена должна быть положительной")
    private BigDecimal price;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<ProductStock> stocks;
}
```

2. Слой данных (Repository)

```java
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Базовые CRUD операции наследуются от JpaRepository
}

public interface ProductStockRepository extends JpaRepository<ProductStock, Long> {
    List<ProductStock> findByProductId(Long productId);
    Optional<ProductStock> findByProductIdAndSizeId(Long productId, Long sizeId);
}

public interface ShopOrderRepository extends JpaRepository<ShopOrder, Long> {
    List<ShopOrder> findByUserId(Long userId);
}
```

3. Бизнес-логика (Service)

Пример сервиса для работы с заказами:
```java
@Service
@RequiredArgsConstructor
public class OrderService {
    private final ShopOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductStockRepository productStockRepository;

    @Transactional
    public ShopOrder createOrder(User user, List<OrderItem> items) {
        ShopOrder order = new ShopOrder();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        
        BigDecimal total = BigDecimal.ZERO;
        order = orderRepository.save(order);

        for (OrderItem item : items) {
            ProductStock stock = productStockRepository.findById(item.getProductStock().getId())
                    .orElseThrow(() -> new RuntimeException("Stock not found"));
            
            if (stock.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("Недостаточно товара на складе: " + stock.getProduct().getName());
            }
            
            // Уменьшаем количество на складе
            stock.setQuantity(stock.getQuantity() - item.getQuantity());
            productStockRepository.save(stock);
            
            item.setOrder(order);
            item.setPrice(stock.getProduct().getPrice());
            orderItemRepository.save(item);
            
            total = total.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }
}
```

4. Контроллеры

Web-контроллер для главной страницы:
```java
@Controller
@RequiredArgsConstructor
public class MainController {
    private final ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "home";
    }
}
```

Контроллер для работы с заказами:
```java
@Controller
@RequiredArgsConstructor
public class CartController {
    private final OrderService orderService;
    private final StockService stockService;
    
    @PostMapping("/order")
    public String createOrder(@AuthenticationPrincipal User user, 
                              @RequestParam Long productId, 
                              @RequestParam Long sizeId,
                              @RequestParam int quantity) {
        
        ProductStock stock = stockService.findByProductAndSize(productId, sizeId);
        if (stock == null) {
            return redirectWithError("Товар с выбранным размером не найден");
        }
        
        if (stock.getQuantity() < quantity) {
            return redirectWithError("Недостаточно товара на складе");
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
}
```

5. REST API

Система также предоставляет REST API для всех основных сущностей:

```java
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductRestController {
    private final ProductService productService;

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return product != null ? ResponseEntity.ok(product) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.saveProduct(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Product existing = productService.getProductById(id);
        if (existing == null) return ResponseEntity.notFound().build();
        product.setId(id);
        return ResponseEntity.ok(productService.saveProduct(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }
}
```

6. Система безопасности

Конфигурация Spring Security с ролевой моделью доступа:

```java
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final UserDetailsServiceImpl userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/register", "/login", "/css/**", "/js/**", "/api/**", "/error", "/images/**", "/favicon.ico").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/manager/**").hasRole("MANAGER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );
        
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

7. Веб-интерфейс (Thymeleaf)

Пример главной страницы с каталогом товаров:
```html
<div th:fragment="content">
    <h1>Добро пожаловать в наш Магазин Одежды</h1>
    
    <div th:if="${param.error}" class="alert alert-danger" th:text="${param.error}"></div>

    <div class="row">
        <div class="col-md-4 mb-4" th:each="product : ${products}">
            <div class="card">
                <div class="card-body">
                    <h5 class="card-title" th:text="${product.name}">Product Name</h5>
                    <p class="card-text" th:text="${product.description}">Description</p>
                    <p class="card-text">Цена: <span th:text="${product.price}">0.00</span> руб.</p>
                    <form th:action="@{/order}" method="post" sec:authorize="hasRole('USER')">
                        <input type="hidden" name="productId" th:value="${product.id}">
                        
                        <div class="mb-3">
                            <select name="sizeId" class="form-select" required>
                                <option value="" disabled selected>Выберите размер</option>
                                <option th:each="stock : ${product.stocks}" 
                                        th:value="${stock.size.id}" 
                                        th:text="${stock.size.name} + ' (в наличии: ' + ${stock.quantity} + ')'"
                                        th:if="${stock.quantity > 0}">
                                </option>
                            </select>
                        </div>

                        <div class="d-flex align-items-center gap-2">
                            <input type="number" name="quantity" value="1" min="1" class="form-control" style="width: 80px;">
                            <button type="submit" class="btn btn-primary w-100">Купить</button>
                        </div>
                    </form>
                    <span sec:authorize="!hasRole('USER')" class="text-muted">Войдите как Пользователь, чтобы купить</span>
                </div>
            </div>
        </div>
    </div>
</div>
```

8. База данных

Используется PostgreSQL с автоматическим созданием схемы через Hibernate:

```properties
# PostgreSQL Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/sb_pr6
spring.datasource.username=postgres
spring.datasource.password=postgres

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Основные таблицы:
- `users` - пользователи системы
- `categories` - категории товаров  
- `brands` - бренды
- `sizes` - размеры
- `products` - товары
- `product_stocks` - складские запасы
- `shop_orders` - заказы
- `order_items` - элементы заказов





Использованные технологии и аннотации

Spring Boot аннотации:
- `@SpringBootApplication` - главный класс приложения
- `@Entity`, `@Table`, `@Id`, `@GeneratedValue` - JPA сущности
- `@OneToMany`, `@ManyToOne` - связи между сущностями
- `@RestController`, `@Controller` - веб-контроллеры
- `@Service`, `@Repository` - слои приложения
- `@Configuration` - конфигурационные классы

Spring Security:
- `@EnableWebSecurity` - включение безопасности
- `@AuthenticationPrincipal` - получение текущего пользователя
- `sec:authorize` - условная отрисовка в Thymeleaf

Валидация:
- `@Valid` - включение валидации
- `@NotBlank`, `@NotNull`, `@Min`, `@Size` - правила валидации

Lombok:
- `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor` - генерация кода
- `@RequiredArgsConstructor` - конструктор с final полями
- `@ToString.Exclude` - исключение из toString (избежание рекурсии)





Заключение

В результате работы создано полнофункциональное веб-приложение "Интернет-магазин одежды" с многоуровневой системой ролей, полным CRUD функционалом, современным пользовательским интерфейсом и REST API. 

Ключевые достижения:
- Реализована сложная предметная область с 8 связанными сущностями
- Создана система ролей с тремя уровнями доступа (USER, MANAGER, ADMIN)
- Разработан интуитивный веб-интерфейс с адаптивным дизайном
- Реализована бизнес-логика управления складскими запасами
- Создан полноценный REST API для всех сущностей
- Добавлена комплексная система валидации и обработки ошибок
- Интегрирована система безопасности Spring Security

Приложение готово к развертыванию и может служить основой для реального интернет-магазина с дальнейшим расширением функционала (добавление изображений товаров, платежных систем, уведомлений и т.д.).

