package notification;

public enum BookingEventType {
    CREATED("created", true),
    CONFIRMED("confirmed (payment received)", true),
    CHECKED_IN("checked in", true),
    CHECKED_OUT("checked out", true),
    CANCELLED("cancelled", true),
    NO_SHOW("marked as no-show", true),
    // corrections made by the receptionist (undo): audit + housekeeping only, the guest is not bothered
    CREATION_UNDONE("creation undone", false),
    CHECK_IN_UNDONE("check-in undone", false),
    CHECK_OUT_UNDONE("check-out undone", false),
    CANCELLATION_UNDONE("cancellation undone", false);

    private final String label;
    private final boolean notifiesGuest;

    BookingEventType(String label, boolean notifiesGuest) {
        this.label = label;
        this.notifiesGuest = notifiesGuest;
    }

    public String getLabel() { return label; }
    public boolean notifiesGuest() { return notifiesGuest; }
}
