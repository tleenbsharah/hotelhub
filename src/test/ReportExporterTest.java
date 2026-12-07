package test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;

import model.MonthlyReport;
import service.ReportExporter;

public class ReportExporterTest {

    public static void main(String[] args) {

        MonthlyReport report = new MonthlyReport(
            YearMonth.of(2026, 3),
            new BigDecimal("25.00"),
            new BigDecimal("1500.00")
        );

        ReportExporter exporter =
            new ReportExporter();

        try {

            exporter.export(
                report, "report.txt"
            );

            System.out.println(report);

            System.out.println(
                "Report exported successfully"
            );

        } catch (IOException e) {

            System.out.println(
                "Error exporting report: "
                + e.getMessage()
            );
        }
    }
}
