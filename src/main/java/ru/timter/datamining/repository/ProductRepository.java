package ru.timter.datamining.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.timter.datamining.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
