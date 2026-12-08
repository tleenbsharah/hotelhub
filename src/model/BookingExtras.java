package model;

public final class BookingExtras {

    private final boolean extraBed;
    private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String specialRequests;

    public BookingExtras(boolean extraBed, boolean airportPickup,
                         boolean lateCheckout, String specialRequests) {
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.specialRequests = specialRequests;
    }

    public static BookingExtras none() {
        return new BookingExtras(false, false, false, null);
    }

    public boolean hasExtraBed() { return extraBed; }
    public boolean hasAirportPickup() { return airportPickup; }
    public boolean hasLateCheckout() { return lateCheckout; }
    public String getSpecialRequests() { return specialRequests; }
}