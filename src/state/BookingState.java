package state;

import java.time.LocalDate;

public interface BookingState {
    BookingStatus status();
    BookingState pay();
    BookingState checkIn(LocalDate today, LocalDate checkInDate);
    BookingState checkOut();
    BookingState cancel();
    BookingState markNoShow(LocalDate today, LocalDate checkInDate);
}