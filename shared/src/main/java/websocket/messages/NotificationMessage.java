package websocket.messages;

public class NotificationMessage extends ServerMessage {
    private String message;
    public NotificationMessage(String notification) {
        super(ServerMessageType.NOTIFICATION);
        this.notification = notification;
    }

    public String getMessage() {
        return message;
    }
}
