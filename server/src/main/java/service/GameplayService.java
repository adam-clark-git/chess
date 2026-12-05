package service;

import chess.ChessGame;
import dataaccess.AuthDAO;
import dataaccess.GameDAO;
import model.AuthData;
import model.GameData;
import model.endpoints.ConnectResult;
import server.exceptions.AuthException;
import server.exceptions.DataAccessException;

public class GameplayService {
    private final AuthDAO authDAO;
    private final GameDAO gameDAO;
    public GameplayService(AuthDAO authDAO, GameDAO gameDAO) {
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }
    public ConnectResult connect(String authToken, int gameID) throws DataAccessException {
        AuthData auth = authDAO.checkAuth(authToken);
        if (auth == null) {
            throw new AuthException("Error: Unauthorized");
        }
        String username = auth.username();
        GameData game = gameDAO.getGame(gameID);
        String role = "observer";
        if (game.whiteUsername().equals(username)) {
            role = "white";
        }
        else if (game.blackUsername().equals(username)) {
            role = "black";
        }
        return new ConnectResult(username, game.game(), role);
    }
}
