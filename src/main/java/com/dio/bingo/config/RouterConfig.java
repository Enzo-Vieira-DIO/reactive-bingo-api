package com.dio.bingo.config;

import com.dio.bingo.handler.CardHandler;
import com.dio.bingo.handler.DrawHandler;
import com.dio.bingo.handler.PlayerHandler;
import com.dio.bingo.handler.RoundHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterConfig {

    @Bean
    public RouterFunction<ServerResponse> playerRoutes(PlayerHandler playerHandler) {
        return route()
                .POST("/players", playerHandler::create)
                .GET("/players", playerHandler::findAll)
                .GET("/players/on-demand", playerHandler::findOnDemand)
                .GET("/players/{id}", playerHandler::findById)
                .PUT("/players/{id}", playerHandler::update)
                .DELETE("/players/{id}", playerHandler::delete)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> roundRoutes(RoundHandler roundHandler) {
        return route()
                .POST("/rounds", roundHandler::create)
                .GET("/rounds", roundHandler::findAll)
                .GET("/rounds/on-demand", roundHandler::findOnDemand)
                .GET("/rounds/{id}", roundHandler::findById)
                .PUT("/rounds/{id}", roundHandler::update)
                .DELETE("/rounds/{id}", roundHandler::delete)
                .POST("/rounds/{id}/start", roundHandler::startRound)
                .POST("/rounds/{id}/finish", roundHandler::finishRound)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> cardRoutes(CardHandler cardHandler) {
        return route()
                .POST("/rounds/{roundId}/cards", cardHandler::generateCard)
                .GET("/cards/{id}", cardHandler::findById)
                .GET("/rounds/{roundId}/cards", cardHandler::findByRoundId)
                .GET("/players/{playerId}/cards", cardHandler::findByPlayerId)
                .POST("/cards/{id}/mark/{number}", cardHandler::markNumber)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> drawRoutes(DrawHandler drawHandler) {
        return route()
                .POST("/rounds/{roundId}/draw", drawHandler::drawNumber)
                .GET("/rounds/{roundId}/status", drawHandler::getRoundStatus)
                .GET("/rounds/{roundId}/winners", drawHandler::getCompletedCards)
                .GET("/rounds/{roundId}/drawn-numbers", drawHandler::getDrawnNumbers)
                .build();
    }
}