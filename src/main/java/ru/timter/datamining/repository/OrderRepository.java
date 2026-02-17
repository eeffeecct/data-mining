package ru.timter.datamining.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.timter.datamining.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
