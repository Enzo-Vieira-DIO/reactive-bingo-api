package com.dio.bingo.exception;

import com.dio.bingo.dto.response.ErrorResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class BusinessExceptionHandler extends AbstractExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public Mono<ErrorResponse> handleBusinessException(BusinessException ex, ServerWebExchange exchange) {
        HttpStatus status = resolveStatus(ex.getCode());
        return buildErrorResponse(exchange, status, ex.getCode(), ex.getMessage(), List.of());
    }

    private HttpStatus resolveStatus(String code) {
        return switch (code) {
            case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "CONFLICT", "PLAYER_ALREADY_HAS_CARD", "ROUND_ALREADY_STARTED" -> HttpStatus.CONFLICT;
            case "ROUND_FINISHED", "MAX_CARD_OVERLAP" -> HttpStatus.UNPROCESSABLE_ENTITY;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}