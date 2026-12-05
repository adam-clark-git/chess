package server.handlers;

import com.google.gson.Gson;
import io.javalin.websocket.*;
import model.endpoints.ConnectResult;
import server.exceptions.DataAccessException;
import service.GameplayService;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;
import websocket.messages.*;

public class WebSocketHandler {
    private final Gson gson = new Gson();
    private final GameplayService service;
    private final ConnectionManager connections = new ConnectionManager();
    public WebSocketHandler(GameplayService service) {
        this.service = service;
    }
    public void handleOpen(WsConnectContext ctx) {
        ctx.enableAutomaticPings();
    }

    public void handleMessage(WsMessageContext ctx) {
        // Change later
        try {
            UserGameCommand command = gson.fromJson(ctx.message(), UserGameCommand.class);
            if (command.getCommandType() == UserGameCommand.CommandType.MAKE_MOVE) {
                command = gson.fromJson(ctx.message(), MakeMoveCommand.class);
            }
            switch (command.getCommandType()) {
                case CONNECT -> connect(command, ctx);
                case MAKE_MOVE -> {
                    /*MakeMoveCommand movecommand = (MakeMoveCommand) command;
                    service.makeMove(movecommand.getAuthToken(), movecommand.getGameID(),movecommand.getMove()); */}
                case LEAVE -> {leave(command, ctx);}
                case RESIGN -> { /* later */ }
            }
        } catch (Exception e) {
            ctx.send(gson.toJson(new ErrorMessage("Error: " + e.getMessage())));
        }
    }
    private void connect(UserGameCommand command, WsMessageContext ctx)  throws DataAccessException {
        ConnectResult result = service.connect(command.getAuthToken(), command.getGameID());
        connections.add(command.getGameID(), ctx);
        ctx.send(gson.toJson(new LoadGameMessage(result.game())));
        String text = result.username() + " joined as " + result.role();
        connections.broadcast(command.getGameID(), ctx, gson.toJson(new NotificationMessage(text)));
    }
    private void leave(UserGameCommand command, WsMessageContext ctx) throws DataAccessException {
        String result = service.leave(command.getAuthToken(), command.getGameID());
        connections.remove(command.getGameID(), ctx);
        String text = result + " left the game.";
        connections.broadcast(command.getGameID(), ctx, gson.toJson(new NotificationMessage(text)));
    }
    public void handleClose(WsCloseContext ctx) {
        connections.remove(ctx);
    }
}
