package ru.timter.datamining.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.timter.datamining.entity.Product;

import java.util.List;

@Repository
public interface AnalyticsRepository extends JpaRepository<Product, Long> {
    @Query(value = """
        SELECT p.title as productName, COUNT(*) as frequency
        FROM order_items oi1
        JOIN order_items oi2 ON oi1.order_id = oi2.order_id
        JOIN products p ON oi2.product_id = p.id
        WHERE oi1.product_id = :productId 
          AND oi2.product_id != :productId
        GROUP BY p.title
        ORDER BY frequency DESC
        LIMIT 5
        """, nativeQuery = true)
    List<ProductProjection> findAssociatedProducts(@Param("productId") Long productId);

    interface ProductProjection {
        String getProductName();
        Integer getFrequency();
    }
}
