package com.sic.core.statistics;

import com.sic.core.heretic.HereticRepository;
import com.sic.core.heretic.HereticSinRepository;
import com.sic.core.interrogation.InterrogationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business service aggregating verdict, baptism, interrogation, and heresy statistics directly in PostgreSQL.
 *
 * @brief Service providing database-side statistical summaries without loading entity graphs.
 */
@Service
public class StatisticsService {

    private final HereticRepository hereticRepository;
    private final HereticSinRepository hereticSinRepository;
    private final InterrogationRepository interrogationRepository;

    /**
     * Constructs the statistics service.
     *
     * @brief Inject repositories supplying database-level COUNT and GROUP BY queries.
     * @param hereticRepository Repository for Heretic aggregations.
     * @param hereticSinRepository Repository for HereticSin aggregations.
     * @param interrogationRepository Repository for Interrogation counts.
     */
    public StatisticsService(
            HereticRepository hereticRepository,
            HereticSinRepository hereticSinRepository,
            InterrogationRepository interrogationRepository) {
        this.hereticRepository = hereticRepository;
        this.hereticSinRepository = hereticSinRepository;
        this.interrogationRepository = interrogationRepository;
    }

    /**
     * Computes aggregated stake, verdict, baptism, interrogation, and heresy type statistics.
     *
     * @brief Execute database-side aggregate queries and return VerdictStatisticsResponse.
     * @return Populated VerdictStatisticsResponse DTO.
     */
    @Transactional(readOnly = true)
    public VerdictStatisticsResponse getVerdictStatistics() {
        long totalHeretics = hereticRepository.count();
        long baptizedCount = hereticRepository.countByBaptized(true);
        long unbaptizedCount = hereticRepository.countByBaptized(false);
        long totalInterrogations = interrogationRepository.count();

        List<VerdictCount> verdictCounts = hereticRepository.countGroupedByVerdict().stream()
                .map(row -> new VerdictCount(row.getVerdict(), row.getCount()))
                .toList();

        List<HeresyTypeCount> heresyTypeCounts = hereticSinRepository.countGroupedByHeresyType().stream()
                .map(row -> new HeresyTypeCount(row.getHeresyType(), row.getCount()))
                .toList();

        return new VerdictStatisticsResponse(
                totalHeretics,
                baptizedCount,
                unbaptizedCount,
                totalInterrogations,
                verdictCounts,
                heresyTypeCounts
        );
    }
}
