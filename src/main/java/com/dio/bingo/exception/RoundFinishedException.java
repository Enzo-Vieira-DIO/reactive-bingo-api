package com.dio.bingo.exception;

public class RoundFinishedException extends BusinessException {
    public RoundFinishedException(String roundId) {
        super("ROUND_FINISHED", "Round " + roundId + " is already finished. Cannot draw more numbers.");
    }
}