package client;

import jakarta.websocket.*;
import websocket.commands.UserGameCommand;

import java.io.IOException;
import java.net.URI;
import com.google.gson.Gson;
import websocket.messages.*;

public class WebsocketCommunicator extends Endpoint {
    public Session session;
    private final ServerMessageObserver observer;
    private final Gson gson = new Gson();

    public WebsocketCommunicator(String url, ServerMessageObserver observer) throws Exception {
        this.observer = observer;
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        this.session = container.connectToServer(this, new URI(url));

        this.session.addMessageHandler(new MessageHandler.Whole<String>() {
            public void onMessage(String json) {
                observer.notify(parse(json));
            }
        });
    }
    public void send(UserGameCommand command) throws Exception {
        session.getBasicRemote().sendText(gson.toJson(command));
    }
    public void close() throws IOException {
        if (session != null && session.isOpen()) {
            session.close();
        }
    }
    private ServerMessage parse(String json) {
        ServerMessage base = gson.fromJson(json, ServerMessage.class);
        return switch (base.getServerMessageType()) {
            case LOAD_GAME -> gson.fromJson(json, LoadGameMessage.class);
            case ERROR -> gson.fromJson(json, ErrorMessage.class);
            case NOTIFICATION -> gson.fromJson(json, NotificationMessage.class);
        };
    }
    public void onOpen(Session session, EndpointConfig config) { }
}
