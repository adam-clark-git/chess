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
        if (game.whiteUsername().equals(username)) {
            role = "white";
        }
        else if (game.blackUsername().equals(username)) {
            role = "black";
        }
        return new ConnectResult(username, game.game(), role);
    }
    public String leave(String authToken, int gameID) throws DataAccessException {
        var result = verifyGame(authToken, gameID);
        String username = result.username();
        GameData game =  result.game();
        GameData newGame = new GameData(game.gameID(),game.whiteUsername(),game.blackUsername(),game.gameName(),game.game());
        if (game.whiteUsername().equals(username)) {
            newGame = new GameData(game.gameID(), null,game.blackUsername(),game.gameName(),game.game());
        }
        else if (game.blackUsername().equals(username)) {
            newGame = new GameData(game.gameID(),game.whiteUsername(), null,game.gameName(),game.game());
        }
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
