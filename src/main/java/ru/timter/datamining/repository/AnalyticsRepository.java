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

    /**
     * Расширенный анализ: помимо частоты совместных покупок считает три классические
     * метрики ассоциативных правил прямо на стороне СУБД (In-Database Mining):
     *  - support    (поддержка)    = доля всех чеков, где встречается связка X+Y
     *  - confidence (достоверность) = P(Y | X), вероятность купить Y при наличии X в корзине
     *  - lift       (лифт)          = confidence / P(Y); >1 — положительная корреляция, =1 — независимость
     */
    @Query(value = """
        SELECT
            p.id    AS productId,
            p.title AS productName,
            COUNT(*) AS frequency,
            CAST(ROUND(
                COUNT(*) * 100.0
                / (SELECT COUNT(DISTINCT order_id) FROM order_items)
            , 1) AS DOUBLE PRECISION) AS support,
            CAST(ROUND(
                COUNT(*) * 100.0
                / (SELECT COUNT(DISTINCT order_id) FROM order_items WHERE product_id = :productId)
            , 1) AS DOUBLE PRECISION) AS confidence,
            CAST(ROUND(
                (COUNT(*) * 1.0 / (SELECT COUNT(DISTINCT order_id) FROM order_items WHERE product_id = :productId))
                / (cy.cnt * 1.0 / (SELECT COUNT(DISTINCT order_id) FROM order_items))
            , 2) AS DOUBLE PRECISION) AS lift
        FROM order_items oi1
        JOIN order_items oi2 ON oi1.order_id = oi2.order_id
        JOIN products p ON oi2.product_id = p.id
        JOIN (
            SELECT product_id, COUNT(DISTINCT order_id) AS cnt
            FROM order_items
            GROUP BY product_id
        ) cy ON cy.product_id = oi2.product_id
        WHERE oi1.product_id = :productId
          AND oi2.product_id <> :productId
        GROUP BY p.id, p.title, cy.cnt
        ORDER BY frequency DESC
        LIMIT 10
        """, nativeQuery = true)
    List<InsightProjection> findInsights(@Param("productId") Long productId);

    interface InsightProjection {
        Long getProductId();
        String getProductName();
        Integer getFrequency();
        Double getSupport();
        Double getConfidence();
        Double getLift();
    }
}
