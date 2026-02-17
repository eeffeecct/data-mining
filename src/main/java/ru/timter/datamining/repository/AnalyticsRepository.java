package ru.timter.datamining.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.timter.datamining.entity.Product;

@Repository
public interface AnalyticsRepository extends JpaRepository<Product, Long> {
}
