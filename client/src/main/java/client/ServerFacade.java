package client;
import chess.ChessGame;
import chess.ChessMove;
import com.google.gson.Gson;
import model.AuthData;
import model.endpoints.*;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.*;
import java.net.http.HttpRequest.*;
import java.util.Map;

public class ServerFacade {
    private final String serverUrl;
    private final String wsUrl;
    private WebsocketCommunicator communicator;
    private final Gson gson = new Gson();
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    public ServerFacade(int port) {
        serverUrl = "http://localhost:" + port;
        wsUrl = "ws://localhost:" + port + "/ws";
    }

    public RegisterResult register(String username, String password, String email)  throws ResponseException {
        String url = serverUrl + "/user";
        String body = gson.toJson(new RegisterRequest(username, password, email));
        var result = sendRequest(url, "POST", body, null);
        return receiveResponse(result, RegisterResult.class);
    }
    public RegisterResult login(String username, String password) throws ResponseException {
        String url = serverUrl + "/session";
        String body = gson.toJson(new LoginRequest(username, password));
        var result = sendRequest(url, "POST", body, null);
        return receiveResponse(result, RegisterResult.class);
    }
    public void logout(String authToken) throws ResponseException {
        String url = serverUrl + "/session";
        var result = sendRequest(url, "DELETE", null, authToken);
        receiveResponse(result, null);
    }
    public ListGamesResult listGames(String authToken) throws ResponseException {
        String url = serverUrl + "/game";
        var result = sendRequest(url, "GET", null, authToken);
        return receiveResponse(result, ListGamesResult.class);
    }
    public CreateGameResult createGame(String authToken, String gameName) throws ResponseException {
        String url = serverUrl + "/game";
        String body = gson.toJson(new GameRequest(gameName));
        var result = sendRequest(url, "POST", body, authToken);
        return receiveResponse(result, CreateGameResult.class);
    }
    public void joinGame(String authToken, ChessGame.TeamColor playerColor, int gameID) throws ResponseException {
        String url = serverUrl + "/game";
        String body = gson.toJson(new JoinGameRequest(playerColor, gameID));
        var result = sendRequest(url, "PUT", body, authToken);
        receiveResponse(result, null);
    }
    public void clear() throws ResponseException {
        String url = serverUrl + "/db";
        var result = sendRequest(url, "DELETE", null, null);
        receiveResponse(result, null);
    }

    public void connect(String authToken, int gameID, ServerMessageObserver observer) throws ResponseException {
        try {
            communicator = new WebsocketCommunicator(wsUrl, observer);
        } catch (Exception e) {
            throw new ResponseException("Could not connect to the game.");
        }
        sendCommand(new UserGameCommand(UserGameCommand.CommandType.CONNECT, authToken, gameID));
    }
    public void makeMove(String authToken, int gameID, ChessMove move) throws ResponseException {
        sendCommand(new MakeMoveCommand(authToken,gameID,move));
    }
    public void resign(String authToken, int gameID) throws ResponseException {
        sendCommand(new UserGameCommand(UserGameCommand.CommandType.RESIGN, authToken, gameID));
    }
    public void leave(String authToken, int gameID) throws ResponseException {
        sendCommand(new UserGameCommand(UserGameCommand.CommandType.LEAVE, authToken, gameID));
        try {
            communicator.close();
        } catch (IOException e) {
            throw new ResponseException("Could not close.");
        } finally {
            communicator = null;
        }
    }


    private void sendCommand(UserGameCommand command) throws ResponseException {
        try {
            communicator.send(command);
        } catch (Exception e) {
            throw new ResponseException("Could not reach the server.");
        }
    }
    private static HttpResponse<String> sendRequest(String url, String method, String body, String authToken)
            throws ResponseException {
        try {
            var builder = HttpRequest.newBuilder(URI.create(url))
                    .method(method, requestBodyPublisher(body));
            if (authToken != null) {
                builder.header("authorization", authToken);
            }
            return CLIENT.send(builder.build(), BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new ResponseException("Could not reach the server.");
        }
    }

    private static BodyPublisher requestBodyPublisher(String body) {
        if (body != null) {
            return BodyPublishers.ofString(body);
        } else {
            return BodyPublishers.noBody();
        }
    }

    private <T> T receiveResponse(HttpResponse<String> response, Class<T> responseClass) throws ResponseException {
        int statusCode = response.statusCode();
        if (statusCode < 200 || statusCode >= 300) {
            String message = "Request Failed.";
            var error = gson.fromJson(response.body(), Map.class);
            if (error != null && error.get("message") != null) {
                message = error.get("message").toString();
            }
            throw new ResponseException(message);
        }
        if (responseClass == null) {
            return null;
        }
        return gson.fromJson(response.body(), responseClass);
    }
}
