package com.ecotrack.model.enums;

import java.util.EnumSet;
import java.util.Set;

/** Waste lifecycle: REPORTED -> SCHEDULED -> COLLECTED -> SORTED -> RECYCLED / DISPOSED. */
public enum BatchStatus {
    REPORTED, SCHEDULED, COLLECTED, SORTED, RECYCLED, DISPOSED;

    public Set<BatchStatus> allowedNext() {
        return switch (this) {
            case REPORTED -> EnumSet.of(SCHEDULED);
            case SCHEDULED -> EnumSet.of(COLLECTED);
            case COLLECTED -> EnumSet.of(SORTED);
            case SORTED -> EnumSet.of(RECYCLED, DISPOSED);
            case RECYCLED, DISPOSED -> EnumSet.noneOf(BatchStatus.class);
        };
    }

    public boolean canTransitionTo(BatchStatus next) {
        return allowedNext().contains(next);
    }

    public boolean isFinal() {
        return this == RECYCLED || this == DISPOSED;
    }
}
