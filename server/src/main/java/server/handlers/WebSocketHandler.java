package server.handlers;

import io.javalin.websocket.*;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    @Override
    public void handleConnect(WsConnectContext ctx) {
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleMessage(WsMessageContext ctx) {
        ctx.send("WebSocket response: " + ctx.message());
    }

    @Override
    public void handleClose(WsCloseContext ctx) {
        // IDK
    }
}
