package model;

import java.math.BigDecimal;
import java.time.YearMonth;

public class MonthlyReport {

    private final YearMonth month;
    private final BigDecimal occupancyRate;
    private final BigDecimal revenue;

    public MonthlyReport(
            YearMonth month,
            BigDecimal occupancyRate,
            BigDecimal revenue) {

        this.month = month;
        this.occupancyRate = occupancyRate;
        this.revenue = revenue;
    }

    public YearMonth getMonth() {
        return month;
    }

    public BigDecimal getOccupancyRate() {
        return occupancyRate;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    @Override
    public String toString() {
        return "MONTHLY REPORT\n"
            + "Month: " + month + "\n"
            + "Occupancy: " + occupancyRate + "%\n"
            + "Revenue: " + revenue + " USD";
    }
}
