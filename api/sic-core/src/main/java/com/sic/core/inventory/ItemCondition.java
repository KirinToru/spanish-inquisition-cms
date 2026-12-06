package com.sic.core.inventory;

/**
 * Physical condition of an inventory tool matching the CHECK constraint in V2.
 *
 * @brief Equipment condition levels.
 */
public enum ItemCondition {
    NEW,
    GOOD,
    WORN,
    DAMAGED,
    UNUSABLE
}
