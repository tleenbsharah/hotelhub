package notification;

public class ConsoleSmsSender implements SmsSender {

    private int sent;

    @Override
    public void send(String phone, String text) {
        sent++;
        System.out.println("   [SMS]   To: " + phone + " | " + text);
    }

    @Override
    public int sentCount() { return sent; }
}
