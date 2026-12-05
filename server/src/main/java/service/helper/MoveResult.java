package service.helper;

import chess.ChessGame;

public record MoveResult(String username, ChessGame game, String opponentName, String status) {}