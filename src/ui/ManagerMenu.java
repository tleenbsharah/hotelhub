package ui;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;

import app.HotelSystem;
import model.MonthlyReport;

public class ManagerMenu extends Menu {

    private final HotelSystem hotel;

    public ManagerMenu(Prompter in, HotelSystem hotel) {
        super(in, "MANAGER");
        this.hotel = hotel;
        add("Show current settings", this::settings);
        add("Switch pricing policy (Standard / Ramadan)", this::switchPolicy);
        add("Switch payment provider (PayFast / GlobalPay)", this::switchProvider);
        add("Set the hotel's date (to demo date rules)", this::setDate);
        add("Use the real date again", this::realDate);
        add("Monthly report (print + export)", this::report);
        add("Show audit log", this::audit);
    }

    private void settings() {
        in.say(" Date            : " + LocalDate.now(hotel.clock()));
        in.say(" Payment provider: " + hotel.payments().getActiveProvider()
            + "  (available: " + hotel.paymentProviders() + ")");
        in.say(" Pricing policies: " + hotel.pricingPolicies().keySet());
    }

    private void switchPolicy() {
        String name = in.ask("Policy " + hotel.pricingPolicies().keySet()).toUpperCase();
        var policy = hotel.pricingPolicies().get(name);
        if (policy == null) throw new IllegalArgumentException("Unknown policy: " + name);
        hotel.pricing().setPolicy(policy);
        in.say("Active pricing policy: " + name + " (existing bookings keep their price)");
    }

    private void switchProvider() {
        String name = in.ask("Provider " + hotel.paymentProviders()).toUpperCase();
        hotel.payments().switchProvider(name);
        in.say("Active payment provider: " + name);
    }

    private void setDate() {
        hotel.clock().setDate(in.askDate("New date"));
        in.say("Hotel date is now " + LocalDate.now(hotel.clock()));
    }

    private void realDate() {
        hotel.clock().useRealTime();
        in.say("Hotel date is now " + LocalDate.now(hotel.clock()));
    }

    private void report() {
        YearMonth month;
        try {
            month = YearMonth.parse(in.ask("Month (yyyy-MM)"));
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Use the format yyyy-MM");
        }
        MonthlyReport report = hotel.reports().generate(month);
        in.say(report.toString());
        String file = "report-" + month + ".txt";
        try {
            hotel.exporter().export(report, file);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        in.say("Exported to " + file);
    }

    private void audit() {
        if (hotel.audit().entries().isEmpty()) in.say(" (empty)");
        hotel.audit().entries().forEach(e -> in.say(" " + e));
    }
}
