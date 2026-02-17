package ru.timter.datamining.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.timter.datamining.repository.AnalyticsRepository;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final AnalyticsRepository analyticsRepository;
}
