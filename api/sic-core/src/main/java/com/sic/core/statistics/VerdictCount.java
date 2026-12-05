package com.sic.core.statistics;

/**
 * Simple aggregation entry pairing a court verdict label with its heretic count.
 *
 * @brief Verdict count record for statistics responses.
 * @param verdict Verdict string (or UNDECIDED when null/blank).
 * @param count Number of heretics with this verdict.
 */
public record VerdictCount(
        String verdict,
        long count
) {
}
