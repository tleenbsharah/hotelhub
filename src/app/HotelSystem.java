package app;

import java.util.Map;
import java.util.Set;

import audit.AuditLog;
import command.CommandHistory;
import housekeeping.HousekeepingService;
import notification.EmailSender;
import notification.SmsSender;
import pricing.PricingPolicy;
import pricing.PricingService;
import repository.BookingRepository;
import repository.RoomRepository;
import service.BookingLifecycleService;
import service.PaymentService;
import service.ReportExporter;
import service.ReportService;
import util.AdjustableClock;

/** Everything the UI needs, already wired by Main. */
public record HotelSystem(
        AdjustableClock clock,
        RoomRepository rooms,
        BookingRepository bookings,
        BookingLifecycleService lifecycle,
        PaymentService payments,
        Set<String> paymentProviders,
        PricingService pricing,
        Map<String, PricingPolicy> pricingPolicies,
        HousekeepingService housekeeping,
        CommandHistory history,
        ReportService reports,
        ReportExporter exporter,
        AuditLog audit,
        EmailSender email,
        SmsSender sms) {
}
