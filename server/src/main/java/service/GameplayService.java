package service;

import chess.ChessGame;
import dataaccess.AuthDAO;
import dataaccess.GameDAO;
import model.AuthData;
import model.GameData;
import model.endpoints.ConnectResult;
import server.exceptions.AuthException;
import server.exceptions.DataAccessException;
import server.exceptions.GameNotFoundException;
import service.helper.GameplayHelper;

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
