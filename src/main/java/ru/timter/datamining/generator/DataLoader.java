package ru.timter.datamining.generator;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.timter.datamining.entity.Order;
import ru.timter.datamining.entity.OrderItem;
import ru.timter.datamining.entity.Product;
import ru.timter.datamining.repository.OrderItemRepository;
import ru.timter.datamining.repository.OrderRepository;
import ru.timter.datamining.repository.ProductRepository;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;

    @Override
    public void run(String... args) {
        if (productRepo.count() > 0) return; // Не дублировать при перезапуске

        // 1. Создаем товары
        Product iphone = productRepo.save(new Product("iPhone 15"));
        Product caseMagsafe = productRepo.save(new Product("Чехол MagSafe"));
        Product airpods = productRepo.save(new Product("AirPods Pro"));
        Product charger = productRepo.save(new Product("Зарядка 20W"));
        Product bread = productRepo.save(new Product("Хлеб"));

        // 2. Генерируем 100 заказов с паттернами
        for (int i = 0; i < 100; i++) {
            Order order = orderRepo.save(new Order());

            // Паттерн 1: Кто берет iPhone, с вероятностью 80% берет Чехол
            if (Math.random() > 0.5) {
                saveItem(order, iphone);
                if (Math.random() > 0.2) saveItem(order, caseMagsafe); // 80% шанс
                if (Math.random() > 0.5) saveItem(order, charger);     // 50% шанс
            }

            // Паттерн 2: AirPods часто берут с iPhone, но реже
            if (Math.random() > 0.7) {
                saveItem(order, airpods);
            }

            // Шум (случайные покупки)
            if (Math.random() > 0.9) saveItem(order, bread);
        }
        System.out.println(">>> БАЗА ДАННЫХ ЗАПОЛНЕНА ТЕСТОВЫМИ ДАННЫМИ <<<");
    }

    private void saveItem(Order order, Product product) {
        OrderItem item = new OrderItem(order, product);
        orderItemRepo.save(item);
    }
}
