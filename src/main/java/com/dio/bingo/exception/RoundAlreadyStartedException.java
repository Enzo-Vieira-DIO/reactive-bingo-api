package com.dio.bingo.exception;

public class RoundAlreadyStartedException extends BusinessException {
    public RoundAlreadyStartedException(String roundId) {
        super("ROUND_ALREADY_STARTED", "Round " + roundId + " already started. Cannot generate new cards.");
    }
}