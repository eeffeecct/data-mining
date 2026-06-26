package ru.timter.datamining.generator;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.timter.datamining.entity.Order;
import ru.timter.datamining.entity.OrderItem;
import ru.timter.datamining.entity.Product;
import ru.timter.datamining.repository.OrderItemRepository;
import ru.timter.datamining.repository.OrderRepository;
import ru.timter.datamining.repository.ProductRepository;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final Random rnd = new Random();

    @Override
    public void run(String... args) {
        if (productRepo.count() > 0) return; // не дублировать при перезапуске

        // 1. Каталог товаров (ниша «Умный дом»)
        Product stationMini = save("Умная колонка Яндекс Станция Мини");
        Product station2    = save("Умная колонка Яндекс Станция 2");
        Product tvBox       = save("Умная ТВ-приставка");
        Product bulb        = save("Умная лампочка Яндекс E27");
        Product ledStrip    = save("Умная LED-лента 5 м");
        Product hub         = save("Умный хаб Zigbee");
        Product motion      = save("Датчик движения Aqara");
        Product leak        = save("Датчик протечки воды");
        Product door        = save("Датчик открытия двери и окон");
        Product socket      = save("Умная розетка Яндекс");
        Product pilot       = save("Сетевой фильтр Pilot");
        Product vacuum      = save("Робот-пылесос");
        Product thermostat  = save("Умный термостат");
        Product camera      = save("Умная камера видеонаблюдения");
        Product lock        = save("Умный дверной замок");

        // 2. Генерация 500 заказов с реалистичными паттернами совместных покупок.
        //    Каждый заказ строится по одному из «сценариев» использования умного дома,
        //    что создаёт устойчивые ассоциативные связи между товарами.
        for (int i = 0; i < 500; i++) {
            Order order = orderRepo.save(new Order());
            List<Product> cart = new ArrayList<>();

            switch (rnd.nextInt(7)) {
                case 0 -> { // Старт умного дома: колонка как центр управления
                    cart.add(stationMini);
                    if (chance(0.80)) cart.add(bulb);     // 80% берут лампочку
                    if (chance(0.50)) cart.add(socket);   // 50% — розетку
                    if (chance(0.40)) cart.add(hub);
                    if (chance(0.30)) cart.add(ledStrip);
                }
                case 1 -> { // Расширение системы Zigbee-датчиками
                    cart.add(hub);
                    if (chance(0.70)) cart.add(motion);
                    if (chance(0.55)) cart.add(leak);
                    if (chance(0.60)) cart.add(door);
                    if (chance(0.25)) cart.add(stationMini);
                }
                case 2 -> { // Сценарий освещения и подсветки
                    cart.add(bulb);
                    if (chance(0.60)) cart.add(ledStrip);
                    if (chance(0.45)) cart.add(stationMini);
                    if (chance(0.30)) cart.add(socket);
                }
                case 3 -> { // Безопасность дома
                    cart.add(camera);
                    if (chance(0.65)) cart.add(motion);
                    if (chance(0.50)) cart.add(door);
                    if (chance(0.40)) cart.add(lock);
                    if (chance(0.25)) cart.add(hub);
                }
                case 4 -> { // Уборка
                    cart.add(vacuum);
                    if (chance(0.50)) cart.add(stationMini);
                    if (chance(0.30)) cart.add(socket);
                }
                case 5 -> { // ТВ и развлечения
                    cart.add(tvBox);
                    if (chance(0.50)) cart.add(station2);
                    if (chance(0.45)) cart.add(ledStrip);
                    if (chance(0.20)) cart.add(bulb);
                }
                case 6 -> { // Климат
                    cart.add(thermostat);
                    if (chance(0.60)) cart.add(hub);
                    if (chance(0.30)) cart.add(motion);
                    if (chance(0.25)) cart.add(station2);
                }
            }

            // Статистический шум — случайные «ходовые» товары
            if (chance(0.12)) cart.add(pilot);
            if (chance(0.06)) cart.add(socket);

            // один товар встречается в заказе максимум один раз
            for (Product p : new LinkedHashSet<>(cart)) {
                orderItemRepo.save(new OrderItem(order, p));
            }
        }

        System.out.println(">>> БАЗА ДАННЫХ ЗАПОЛНЕНА: " + productRepo.count()
                + " товаров, " + orderRepo.count() + " заказов, "
                + orderItemRepo.count() + " позиций <<<");
    }

    private Product save(String title) {
        return productRepo.save(new Product(title));
    }

    private boolean chance(double p) {
        return rnd.nextDouble() < p;
    }
}
