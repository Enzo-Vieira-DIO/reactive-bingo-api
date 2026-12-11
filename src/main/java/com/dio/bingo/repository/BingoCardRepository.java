package com.dio.bingo.repository;

import com.dio.bingo.document.BingoCardDocument;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface BingoCardRepository extends ReactiveMongoRepository<BingoCardDocument, String> {

    Mono<BingoCardDocument> findByPlayerIdAndRoundId(String playerId, String roundId);

    Flux<BingoCardDocument> findByRoundId(String roundId);

    Flux<BingoCardDocument> findByPlayerId(String playerId);

    @Query("{ 'roundId': ?0, 'completed': true }")
    Flux<BingoCardDocument> findCompletedCardsByRoundId(String roundId);
}