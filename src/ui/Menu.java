package ui;

import java.util.ArrayList;
import java.util.List;

/** Table-driven menu: options are (label, action) pairs, so there is no switch on the choice. */
abstract class Menu {

    private record Option(String label, Runnable action) { }

    protected final Prompter in;
    private final String title;
    private final List<Option> options = new ArrayList<>();

    Menu(Prompter in, String title) {
        this.in = in;
        this.title = title;
    }

    protected void add(String label, Runnable action) {
        options.add(new Option(label, action));
    }

    public void run() {
        while (true) {
            in.say("\n===== " + title + " =====");
            for (int i = 0; i < options.size(); i++) {
                in.say(" " + (i + 1) + ". " + options.get(i).label());
            }
            in.say(" 0. Back");
            try {
                int choice = in.askInt("Choose");
                if (choice == 0) return;
                if (choice < 1 || choice > options.size()) {
                    in.say("Invalid option.");
                    continue;
                }
                options.get(choice - 1).action().run();
            } catch (IllegalStateException e) {
                if ("End of input".equals(e.getMessage())) return;
                in.say("ERROR: " + e.getMessage());
            } catch (RuntimeException e) {
                in.say("ERROR: " + e.getMessage());
            }
        }
    }
}
