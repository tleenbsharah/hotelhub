package ui;

public class ConsoleMenu extends Menu {

    public ConsoleMenu(Prompter in, ReceptionistMenu receptionist, HousekeepingMenu housekeeping,
                       ManagerMenu manager, AcceptanceScenarios scenarios) {
        super(in, "HOTELHUB - Nablus Grand Hotel");
        add("Receptionist", receptionist::run);
        add("Housekeeping", housekeeping::run);
        add("Manager", manager::run);
        add("Run acceptance scenarios", scenarios::run);
    }
}
