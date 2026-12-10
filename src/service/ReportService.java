package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import model.Booking;
import model.DateRange;
import model.MonthlyReport;
import refund.RefundLedger;
import repository.BookingRepository;
import repository.RoomRepository;
import state.BookingStatus;

public class ReportService {

    private static final Set<BookingStatus> COUNTED =
        EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN, BookingStatus.CHECKED_OUT);

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final RefundLedger refunds;

    public ReportService(BookingRepository bookings, RoomRepository rooms, RefundLedger refunds) {
        this.bookings = Objects.requireNonNull(bookings);
        this.rooms = Objects.requireNonNull(rooms);
        this.refunds = Objects.requireNonNull(refunds);
    }

    public MonthlyReport generate(YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.plusMonths(1).atDay(1);   // exclusive

        long bookedNights = 0;
        BigDecimal revenue = BigDecimal.ZERO;

        for (Booking b : bookings.findAll()) {
            DateRange dates = b.getDates();
            boolean startsInMonth = YearMonth.from(dates.getCheckIn()).equals(month);

            if (COUNTED.contains(b.getStatus())) {
                LocalDate from = dates.getCheckIn().isAfter(monthStart) ? dates.getCheckIn() : monthStart;
                LocalDate to = dates.getCheckOut().isBefore(monthEnd) ? dates.getCheckOut() : monthEnd;
                if (from.isBefore(to)) {
                    bookedNights += ChronoUnit.DAYS.between(from, to);
                }
                if (startsInMonth) {
                    revenue = revenue.add(b.getTotalPrice().getAmount());
                }
            }
            if (startsInMonth) {
                // PDF: "revenue = sum of totals of CONFIRMED/CHECKED_IN/CHECKED_OUT bookings, minus refunds"
                revenue = revenue.subtract(refunds.refundedFor(b.getId()).getAmount());
            }
        }

        long capacity = (long) rooms.findAll().size() * month.lengthOfMonth();
        BigDecimal occupancy = capacity == 0 ? BigDecimal.ZERO
            : BigDecimal.valueOf(bookedNights).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(capacity), 2, RoundingMode.HALF_UP);

        return new MonthlyReport(month, occupancy, revenue.setScale(2, RoundingMode.HALF_UP));
    }
}
