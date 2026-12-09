package com.smartcampus.lostfound.model;

/**
 * Life cycle of a report:
 * LOST / FOUND  -> the report is open (starts with the same value as its type)
 * MATCHED       -> a lost report and a found report were linked together
 * RETURNED      -> the item is back with its owner (case closed)
 */
public enum ItemStatus {
    LOST,
    FOUND,
    MATCHED,
    RETURNED;

    public boolean isOpen() {
        return this == LOST || this == FOUND;
    }

    /** The status a new report starts with. */
    public static ItemStatus initialFor(ItemType type) {
        return type == ItemType.LOST ? LOST : FOUND;
    }
}
