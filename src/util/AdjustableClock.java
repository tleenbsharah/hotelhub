package util;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * A Clock that follows real time until a date is set, so date-dependent rules
 * (summer season, refunds, check-in date) can be demonstrated on any date.
 */
public class AdjustableClock extends Clock {

    private final Clock real;
    private Instant fixed;   // null = follow real time

    public AdjustableClock(Clock real) {
        this.real = real;
    }

    public void setDate(LocalDate date) {
        this.fixed = date.atTime(12, 0).toInstant(ZoneOffset.UTC);
    }

    public void useRealTime() {
        this.fixed = null;
    }

    @Override
    public ZoneId getZone() {
        return fixed == null ? real.getZone() : ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return fixed == null ? real.instant() : fixed;
    }
}
