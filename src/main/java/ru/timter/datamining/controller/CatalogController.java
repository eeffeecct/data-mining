package ru.timter.datamining.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.timter.datamining.entity.Product;
import ru.timter.datamining.repository.OrderItemRepository;
import ru.timter.datamining.repository.OrderRepository;
import ru.timter.datamining.repository.ProductRepository;

import java.util.List;
import java.util.Map;

/**
 * Вспомогательные эндпоинты для веб-витрины (демо):
 *  - GET /api/products — каталог товаров;
 *  - GET /api/stats    — размер обучающей выборки (заказы / товары / позиции).
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @GetMapping("/products")
    public List<Product> products() {
        return productRepository.findAll();
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return Map.of(
                "products", productRepository.count(),
                "orders", orderRepository.count(),
                "items", orderItemRepository.count()
        );
    }
}
