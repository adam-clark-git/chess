package websocket.messages;


public class ErrorMessage extends ServerMessage {
    private String error;
    public ErrorMessage(String error) {
        super(ServerMessageType.LOAD_GAME);
        this.error = error;
    }

    public String getError() {
        return error;
    }
}
