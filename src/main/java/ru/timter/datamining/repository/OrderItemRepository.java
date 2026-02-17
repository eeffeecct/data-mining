package ru.timter.datamining.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.timter.datamining.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
