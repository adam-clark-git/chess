package service;

import chess.ChessGame;
import chess.ChessMove;
import chess.InvalidMoveException;
import dataaccess.AuthDAO;
import dataaccess.GameDAO;
import model.AuthData;
import model.GameData;
import model.endpoints.ConnectResult;
import server.exceptions.AuthException;
import server.exceptions.DataAccessException;
import server.exceptions.GameNotFoundException;
import service.helper.GameplayHelper;
import service.helper.MoveResult;

public class GameplayService {
    private final AuthDAO authDAO;
    private final GameDAO gameDAO;
    public GameplayService(AuthDAO authDAO, GameDAO gameDAO) {
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }
    public ConnectResult connect(String authToken, int gameID) throws DataAccessException {
        var result = verifyGame(authToken, gameID);
        String username = result.username();
        GameData game =  result.game();

        String role = "observer";
        if (username.equals(game.whiteUsername())) {
            role = "white";
        }
        else if (username.equals(game.blackUsername())) {
            role = "black";
        }
        return new ConnectResult(username, game.game(), role);
    }
    public String leave(String authToken, int gameID) throws DataAccessException {
        var result = verifyGame(authToken, gameID);
        String username = result.username();
        GameData game =  result.game();
        GameData newGame = new GameData(game.gameID(),game.whiteUsername(),game.blackUsername(),game.gameName(),game.game());
        if (username.equals(game.whiteUsername())) {
            newGame = new GameData(game.gameID(), null,game.blackUsername(),game.gameName(),game.game());
        }
        else if (username.equals(game.blackUsername())) {
            newGame = new GameData(game.gameID(),game.whiteUsername(), null,game.gameName(),game.game());
        }
        gameDAO.updateGame(newGame);
        return username;
    }
    public String resign(String authToken, int gameID) throws DataAccessException {
        var result = verifyGame(authToken, gameID);
        String username = result.username();
        GameData game = result.game();
        if (!username.equals(game.whiteUsername()) && !username.equals(game.blackUsername())) {
            throw new DataAccessException("Observers can't resign");
        }
        if (game.game().isGameOver()) {
            throw new DataAccessException("Game is already over");
        }
        ChessGame chessGame = game.game();
        chessGame.setGameOver(true);
        GameData newGame = new GameData(game.gameID(), game.whiteUsername(),game.blackUsername(),game.gameName(),chessGame);
        gameDAO.updateGame(newGame);


        return username;
    }
    public MoveResult makeMove(String authToken, int gameID, ChessMove move) throws DataAccessException {
        var result = verifyGame(authToken, gameID);
        String username = result.username();
        GameData game = result.game();
        ChessGame trueGame = game.game();
        if (!username.equals(game.whiteUsername()) && !username.equals(game.blackUsername())) {
            throw new DataAccessException("Observers can't make a move");
        }
        if (game.game().isGameOver()) {
            throw new DataAccessException("Game is already over");
        }
        String opponent;
        if (username.equals(game.blackUsername())) {
            opponent = game.whiteUsername();
            if (trueGame.getTeamTurn().equals(ChessGame.TeamColor.WHITE)) {
                throw new DataAccessException("It is not your turn");
            }
        }
        else  {
            opponent = game.blackUsername();
            if (trueGame.getTeamTurn().equals(ChessGame.TeamColor.BLACK)) {
                throw new DataAccessException("It is not your turn");
            }
        }


        try {
            trueGame.makeMove(move);
        } catch (InvalidMoveException e) {
            throw new DataAccessException("Move is invalid");
        }


        String status = "normal";
        if (trueGame.isInCheck(trueGame.getTeamTurn())) {
            status = "check";
        }
        if (trueGame.isInStalemate(trueGame.getTeamTurn()) ) {
            trueGame.setGameOver(true);
            status = "stalemate";
        }
        if (trueGame.isInCheckmate(trueGame.getTeamTurn())) {
            trueGame.setGameOver(true);
            status = "checkmate";
        }
        GameData newGame = new GameData(gameID, game.whiteUsername(), game.blackUsername(), game.gameName(), trueGame);
        gameDAO.updateGame(newGame);
        return new MoveResult(username, trueGame, opponent, status);
    }
    private GameplayHelper verifyGame(String authToken, int gameID) throws DataAccessException {
        AuthData auth = authDAO.checkAuth(authToken);
        if (auth == null) {
            throw new AuthException("Error: Unauthorized");
        }
        String username = auth.username();
        GameData game = gameDAO.getGame(gameID);
        if (game == null) {
            throw new GameNotFoundException("Error: No Game found");
        }
        return new GameplayHelper(username, game);
    }
}
