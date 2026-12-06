package com.sic.core.statistics;

/**
 * Simple aggregation entry pairing a heresy type label with its accusation count.
 *
 * @brief Heresy type count record for statistics responses.
 * @param heresyType Cataloged heresy type string.
 * @param count Number of heretic-sin accusations linked to this heresy type.
 */
public record HeresyTypeCount(
        String heresyType,
        long count
) {
}
