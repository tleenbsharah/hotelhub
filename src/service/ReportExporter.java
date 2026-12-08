package service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import model.MonthlyReport;

public class ReportExporter {

    public void export(MonthlyReport report,
                       String fileName)
            throws IOException {

        Files.writeString(
            Path.of(fileName),
            report.toString()
        );
    }
}
