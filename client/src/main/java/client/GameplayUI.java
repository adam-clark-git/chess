package client;

import chess.ChessGame;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;
import websocket.messages.ServerMessage;

import java.util.Scanner;

import static client.BoardRenderer.printBoard;
import static ui.EscapeSequences.RESET_TEXT_COLOR;
import static ui.EscapeSequences.SET_TEXT_COLOR_BLUE;

public class GameplayUI implements ServerMessageObserver {

    private final ServerFacade facade;
    private final String authToken;
    private final int gameID;
    private final ChessGame.TeamColor color;
    private ChessGame game;
    public GameplayUI(ServerFacade facade, String authToken, int gameID, ChessGame.TeamColor color, ChessGame game) {
        this.facade = facade;
        this.authToken = authToken;
        this.gameID = gameID;
        this.color = color;
        this.game = game;
    }
    public void run(Scanner scanner) throws ResponseException {
        facade.connect(authToken, gameID, this);
        // loop: print "[GAMEPLAY] >>> ", read a line, handle commands
        // return when the user leaves
        boolean result = true;
        while (result) {
            System.out.println("[CHESS] >>> ");
            String line = scanner.nextLine();
            String[] tokens = line.trim().split("\\s+");
            String command = tokens[0].toLowerCase();
            result = gameplay(command, tokens);
        }
        return;

    }
    private boolean gameplay(String command, String[] tokens) {
        switch (command) {
            case "help" -> {help();}
            case "highlight" -> {}
            case "resign" -> {
                try {
                    facade.resign(authToken, gameID);
                } catch (ResponseException e) {
                    System.out.println(e.getMessage());
                }
                System.out.println("You have resigned.");
            }
            case "move" -> {}
            case "leave" -> {
                try {
                    facade.leave(authToken, gameID);
                } catch (ResponseException e) {
                    System.out.println(e.getMessage());
                }
                System.out.println("Left game.");
                return false;
                }
            case "redraw" -> {printBoard(game.getBoard(), color);}
        }
        return true;
    }
    @Override
    public void notify(ServerMessage message) {
        switch (message.getServerMessageType()) {
            case LOAD_GAME -> { game = ((LoadGameMessage) message).getGame(); printBoard(game.getBoard(),color); }
            case NOTIFICATION -> System.out.println(((NotificationMessage) message).getMessage());
            case ERROR -> System.out.println(((ErrorMessage) message).getError());
        }
    }
    private void help() {
        System.out.println(SET_TEXT_COLOR_BLUE + "redraw" + RESET_TEXT_COLOR + " - Redraws the chess board\n" +
                    SET_TEXT_COLOR_BLUE + "leave" + RESET_TEXT_COLOR + " - Removes the player from the game\n" +
                    SET_TEXT_COLOR_BLUE + "move <START_POSITION> <END_POSITION>" + RESET_TEXT_COLOR + " - Moves a piece to a position if it's your turn\n" +
                    SET_TEXT_COLOR_BLUE + "resign" + RESET_TEXT_COLOR + " - Forfeit the game\n" +
                    SET_TEXT_COLOR_BLUE + "help" + RESET_TEXT_COLOR + " - Displays possible commands\n" +
                    SET_TEXT_COLOR_BLUE + "highlight <START_POSITION>" + RESET_TEXT_COLOR + " - Highlights all positions targeted piece can move.\n" );
    }

}
