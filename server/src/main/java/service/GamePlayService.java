package service;

import dataaccess.AuthDAO;
import dataaccess.GameDAO;

public class GamePlayService {
    private final AuthDAO authDAO;
    private final GameDAO gameDAO;
    public GameplayService(AuthDAO authDAO, GameDAO gameDAO) {
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }

}
