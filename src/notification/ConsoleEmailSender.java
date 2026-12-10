package notification;

public class ConsoleEmailSender implements EmailSender {

    private int sent;

    @Override
    public void send(String to, String subject, String body) {
        sent++;
        System.out.println("   [EMAIL] To: " + to + " | " + subject + " | " + body);
    }

    @Override
    public int sentCount() { return sent; }
}
