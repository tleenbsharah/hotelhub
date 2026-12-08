package model;

public class Guest {

    private final String name;
    private final Email email;
    private final String phone;
    private final MembershipLevel membership;

    public Guest(String name, Email email,
                 String phone,
                 MembershipLevel membership) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Guest name is required"
            );
        }

        if (email == null || membership == null) {
            throw new IllegalArgumentException(
                "Email and membership are required"
            );
        }

        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membership = membership;
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public MembershipLevel getMembership() {
        return membership;
    }

    public boolean hasPhone() {
        return phone != null && !phone.isBlank();
    }
}
