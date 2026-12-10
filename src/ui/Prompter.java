package ui;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.Scanner;

public class Prompter {

    private final Scanner scanner;
    private final PrintStream out;

    public Prompter(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    public void say(String text) { out.println(text); }

    public String ask(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("End of input");
        }
        return scanner.nextLine().trim();
    }

    public int askInt(String prompt) {
        String text = ask(prompt);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a number");
        }
    }

    public LocalDate askDate(String prompt) {
        String text = ask(prompt + " (yyyy-MM-dd)");
        try {
            return LocalDate.parse(text);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("'" + text + "' is not a valid date (use yyyy-MM-dd)");
        }
    }

    public boolean askYesNo(String prompt) {
        return ask(prompt + " (y/n)").toLowerCase().startsWith("y");
    }
}
