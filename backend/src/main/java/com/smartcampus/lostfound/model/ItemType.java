package com.smartcampus.lostfound.model;

/** Is this a report about something somebody LOST, or something somebody FOUND? */
public enum ItemType {
    LOST,
    FOUND;

    public ItemType opposite() {
        return this == LOST ? FOUND : LOST;
    }
}
