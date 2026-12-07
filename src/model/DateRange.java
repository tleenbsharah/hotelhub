package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class DateRange {

    private final LocalDate checkIn;
    private final LocalDate checkOut;

    public DateRange(LocalDate checkIn,
                     LocalDate checkOut) {

        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException(
                "Dates are required"
            );
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException(
                "Check-out must be after check-in"
            );
        }

        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(
            checkIn, checkOut
        );
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut)
            && other.checkIn.isBefore(checkOut);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != DateRange.class) {
            return false;
        }

        DateRange other = (DateRange) obj;

        return checkIn.equals(other.checkIn)
            && checkOut.equals(other.checkOut);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(checkIn, checkOut);
    }
}
