package test;

import java.math.BigDecimal;
import java.time.YearMonth;

import model.MonthlyReport;

public class MonthlyReportTest {

    public static void main(String[] args) {

        MonthlyReport report = new MonthlyReport(
            YearMonth.of(2026, 3),
            new BigDecimal("25.00"),
            new BigDecimal("1500.00")
        );

        System.out.println(report);
    }
}
