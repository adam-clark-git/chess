package client;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPosition;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;
import websocket.messages.ServerMessage;

import java.util.Collection;
import java.util.List;
import java.util.Scanner;

import static client.BoardRenderer.printBoard;
import static client.BoardRenderer.printHighlightBoard;
import static ui.EscapeSequences.RESET_TEXT_COLOR;
import static ui.EscapeSequences.SET_TEXT_COLOR_BLUE;

public class GameplayUI implements ServerMessageObserver {

    private final ServerFacade facade;
    private final String authToken;
    private final int gameID;
    private final ChessGame.TeamColor color;
    private ChessGame game;
    public GameplayUI(ServerFacade facade, String authToken, int gameID, ChessGame.TeamColor color) {
        this.facade = facade;
        this.authToken = authToken;
        this.gameID = gameID;
        this.color = color;
    }
    public void run(Scanner scanner) throws ResponseException {
        facade.connect(authToken, gameID, this);
        // loop: print "[GAMEPLAY] >>> ", read a line, handle commands
        // return when the user leaves
        boolean result = true;
        while (result) {
            System.out.print("[CHESS] >>> ");
            String line = scanner.nextLine();
            String[] tokens = line.trim().split("\\s+");
            String command = tokens[0].toLowerCase();
            result = gameplay(command, tokens, scanner);
        }
        return;

    }
    private boolean gameplay(String command, String[] tokens, Scanner scanner) {
        switch (command) {
            case "help" -> {help();}
            case "highlight" -> {
                if (tokens.length < 2) {
                    System.out.println("Error: Missing details");
                    return true;
                }
                try {
                    Collection<ChessMove> moves = game.validMoves(interpretPosition(tokens[1]));
                    printHighlightBoard(game.getBoard(),perspective(),moves);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Could not understand position");
                }
            }
            case "resign" -> {
                System.out.println("Are you sure you want to resign? <YES> || <NO>");
                String line = scanner.nextLine();
                tokens = line.trim().split("\\s+");
                String newCommand = tokens[0].toLowerCase();
                if (!newCommand.equals("yes")) {
                    return true;
                }
                try {
                    facade.resign(authToken, gameID);
                    System.out.println("You have resigned.");
                } catch (ResponseException e) {
                    System.out.println(e.getMessage());
                }

            }
            case "move" -> {
                if (tokens.length < 3) {
                    System.out.println("Error: Missing details");
                    return true;
                }
                try {
                    ChessMove move = new ChessMove(interpretPosition(tokens[1]), interpretPosition(tokens[2]));
                    facade.makeMove(authToken, gameID, move);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Could not understand position");
                } catch (ResponseException e) {
                    System.out.println(e.getMessage());
                }
            }
            case "leave" -> {
                try {
                    facade.leave(authToken, gameID);
                    System.out.println("Left game.");
                } catch (ResponseException e) {
                    System.out.println(e.getMessage());
                }

                return false;
                }
            case "redraw" -> {
                if (game == null) {
                    System.out.println("Board not loaded.");
                    return true;
                }
                printBoard(game.getBoard(), perspective());}
            case null, default -> {
                System.out.println("Did not understand. Please type help to get a list of commands.");
            }
        }
        return true;
    }
    private ChessPosition interpretPosition(String position) throws NumberFormatException {
        char[] chars = position.toCharArray();
        if (chars.length != 2) {
            throw new NumberFormatException();
        }
        int col = chars[0] - 'a'+1;
        int row = chars[1] - '0';
        if (row < 1 || col < 1 || row > 8 || col > 8) {
            throw new NumberFormatException();
        }
        System.out.println(new ChessPosition(row, col).toString());
        return new ChessPosition(row, col);
    }
    @Override
    public void notify(ServerMessage message) {
        switch (message.getServerMessageType()) {
            case LOAD_GAME -> { game = ((LoadGameMessage) message).getGame();
                System.out.println();
                printBoard(game.getBoard(),perspective());
                System.out.print("[CHESS] >>> ");}
            case NOTIFICATION -> System.out.println(((NotificationMessage) message).getMessage());
            case ERROR -> System.out.println(((ErrorMessage) message).getError());
        }
    }
    private ChessGame.TeamColor perspective() {
        if (color != null) {
            return color;
        }
        return game.getTeamTurn();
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
