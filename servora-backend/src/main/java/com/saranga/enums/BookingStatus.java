package com.saranga.enums;

public enum BookingStatus {
    REQUESTED, ACCEPTED, COMPLETED, REJECTED, CANCELLED;

    public boolean canTransitionTo(BookingStatus next)
    {
        return switch (this) {
            case REQUESTED -> next == ACCEPTED || next == REJECTED;
            case ACCEPTED -> next == COMPLETED;
            case CANCELLED, REJECTED , COMPLETED -> false;
        };
    }
}
