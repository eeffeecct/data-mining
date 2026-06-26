package ru.timter.datamining.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.timter.datamining.repository.AnalyticsRepository;
import ru.timter.datamining.service.AnalyticsService;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // GET http://localhost:8080/api/analytics/recommend/1
    @GetMapping("/recommend/{productId}")
    public List<AnalyticsRepository.ProductProjection> recommend(@PathVariable Long productId) {
        return analyticsService.getRecommendations(productId);
    }

    // GET http://localhost:8080/api/analytics/insights/1
    // Рекомендации + метрики ассоциативных правил (support / confidence / lift)
    @GetMapping("/insights/{productId}")
    public List<AnalyticsRepository.InsightProjection> insights(@PathVariable Long productId) {
        return analyticsService.getInsights(productId);
    }
}