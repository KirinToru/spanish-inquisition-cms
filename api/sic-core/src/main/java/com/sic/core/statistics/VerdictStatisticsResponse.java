package com.sic.core.statistics;

import java.util.List;

/**
 * Aggregated court statistics payload computed via SQL COUNT and GROUP BY queries.
 *
 * @brief Response DTO for GET /api/v1/statistics/verdicts.
 * @param totalHeretics Total registered heretics.
 * @param baptizedCount Number of baptized heretics.
 * @param unbaptizedCount Number of unbaptized heretics.
 * @param totalInterrogations Total recorded interrogation sessions.
 * @param verdictCounts Breakdown of heretics grouped by verdict.
 * @param heresyTypeCounts Breakdown of accusations grouped by heresy type.
 */
public record VerdictStatisticsResponse(
        long totalHeretics,
        long baptizedCount,
        long unbaptizedCount,
        long totalInterrogations,
        List<VerdictCount> verdictCounts,
        List<HeresyTypeCount> heresyTypeCounts
) {
}
