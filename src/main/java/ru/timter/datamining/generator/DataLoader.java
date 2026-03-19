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
        if (productRepo.count() > 0) return; // не дублировать при перезапуске

        // 1. Создаем товары
        Product yandexStation = productRepo.save(new Product("Умная колонка Яндекс Станция Мини"));
        Product yandexBulb = productRepo.save(new Product("Умная лампочка Яндекс"));
        Product yandexHub = productRepo.save(new Product("Умный хаб Zigbee"));
        Product yandexSocket = productRepo.save(new Product("Умная розетка Яндекс"));
        Product powerStrip = productRepo.save(new Product("Сетевой фильтр"));

        // генерируем 100 заказов с паттернами
        for (int i = 0; i < 100; i++) {
            Order order = orderRepo.save(new Order());

            // паттерн 1: Кто берет Яндекс Станцию, с вероятностью 80% берет Лампочку
            if (Math.random() > 0.5) {
                saveItem(order, yandexStation);
                if (Math.random() > 0.2) saveItem(order, yandexBulb);   // 80% шанс
                if (Math.random() > 0.5) saveItem(order, yandexSocket); // 50% шанс
            }

            // паттерн 2: Хаб часто берут для расширения системы умного дома
            if (Math.random() > 0.7) {
                saveItem(order, yandexHub);
            }

            // шум
            if (Math.random() > 0.9) saveItem(order, powerStrip);
        }
        System.out.println(">>> БАЗА ДАННЫХ ЗАПОЛНЕНА ТЕСТОВЫМИ ДАННЫМИ <<<");
    }

    private void saveItem(Order order, Product product) {
        OrderItem item = new OrderItem(order, product);
        orderItemRepo.save(item);
    }
}
