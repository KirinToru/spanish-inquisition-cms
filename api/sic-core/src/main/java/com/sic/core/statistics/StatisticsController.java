package com.sic.core.statistics;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing stake and verdict statistics endpoints.
 *
 * @brief Endpoints under /api/v1/statistics.
 */
@RestController
@RequestMapping("/api/v1/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * Constructs the statistics controller.
     *
     * @brief Inject StatisticsService.
     * @param statisticsService Business service for database-side aggregations.
     */
    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * Returns aggregated statistics of verdicts, baptisms, interrogations, and heresy types.
     *
     * @brief Handle GET /api/v1/statistics/verdicts.
     * @return VerdictStatisticsResponse DTO.
     */
    @GetMapping("/verdicts")
    public VerdictStatisticsResponse getVerdictStatistics() {
        return statisticsService.getVerdictStatistics();
    }
}
