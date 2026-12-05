package model.endpoints;

import chess.ChessGame;

public record ConnectResult(String username, ChessGame game, String role) {}
