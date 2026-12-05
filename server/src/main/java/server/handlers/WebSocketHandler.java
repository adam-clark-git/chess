package server.handlers;

import com.google.gson.Gson;
import dataaccess.AuthDAO;
import dataaccess.GameDAO;
import io.javalin.websocket.*;
import service.GamePlayService;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;
import websocket.messages.*;

public class WebSocketHandler {
    private final Gson gson = new Gson();
    private final GamePlayService service;
    public WebSocketHandler(GamePlayService service) {
        this.service = service;
    }
    public void handleConnect(WsConnectContext ctx) {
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
                case CONNECT -> service.connect(command.getAuthToken(), command.getGameID());
                case MAKE_MOVE -> {
                    MakeMoveCommand movecommand = (MakeMoveCommand) command;
                    service.makeMove(movecommand.getAuthToken(), movecommand.getGameID(),movecommand.getMove()); }
                case LEAVE -> { /* later */ }
                case RESIGN -> { /* later */ }
            }
        } catch (Exception e) {
            ctx.send(gson.toJson(new ErrorMessage("Error: " + e.getMessage())));
        }
    }

    public void handleClose(WsCloseContext ctx) {

    }
}
