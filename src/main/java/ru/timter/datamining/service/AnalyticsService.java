package ru.timter.datamining.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.timter.datamining.repository.AnalyticsRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final AnalyticsRepository analyticsRepository;

    public List<AnalyticsRepository.ProductProjection> getRecommendations(Long productId) {
        return analyticsRepository.findAssociatedProducts(productId);
    }

    public List<AnalyticsRepository.InsightProjection> getInsights(Long productId) {
        return analyticsRepository.findInsights(productId);
    }
}
