package com.dio.bingo.exception;

public class PlayerAlreadyHasCardException extends BusinessException {
    public PlayerAlreadyHasCardException(String playerId, String roundId) {
        super("PLAYER_ALREADY_HAS_CARD", "Player " + playerId + " already has a card in round " + roundId);
    }
}