package com.dio.bingo.exception;

public class MaxCardOverlapException extends BusinessException {
    public MaxCardOverlapException() {
        super("MAX_CARD_OVERLAP", "Generated card would have more than 25% overlap with existing card. Try again.");
    }
}