package notification;

public interface SmsSender {
    void send(String phone, String text);
    int sentCount();
}
