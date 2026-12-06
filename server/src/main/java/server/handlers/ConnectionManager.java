package server.handlers;

import io.javalin.websocket.WsContext;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConnectionManager {
    // Ties the gameID to the Websocket;
    private final Map<Integer, Set<WsContext>> games = new ConcurrentHashMap<>();
    public void add(int gameID, WsContext ctx) {
        games.computeIfAbsent(gameID, k -> ConcurrentHashMap.newKeySet()).add(ctx);
    }
    // Just removes a user from all connected websockets.
    public void remove(WsContext ctx) {
        for (Set<WsContext> game : games.values()) {
            game.remove(ctx);
        }
    }
    public void remove(int gameID, WsContext ctx) {
        Set<WsContext> game = games.get(gameID);
        if (game != null) {
            game.remove(ctx);
        }
    }
    public void broadcast(int gameID, WsContext exclude, String json) {
        Set<WsContext> game = games.get(gameID);
        if (game == null) {
            return;
        }
        for (WsContext connection : game) {
            if (connection.session.isOpen() && (exclude == null || !connection.equals(exclude))) {
                connection.send(json);
            }
        }
    }
}
