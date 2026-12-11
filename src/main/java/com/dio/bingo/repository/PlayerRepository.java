package com.dio.bingo.repository;

import com.dio.bingo.document.PlayerDocument;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface PlayerRepository extends ReactiveMongoRepository<PlayerDocument, String> {

    Mono<PlayerDocument> findByEmail(String email);

    @Query("{ 'name': { $regex: ?0, $options: 'i' } }")
    Flux<PlayerDocument> findByNameContainingIgnoreCase(String name);

    @Query("{ 'name': { $regex: ?0, $options: 'i' } }")
    Flux<PlayerDocument> findByNameContainingIgnoreCaseWithPagination(String name, int page, int size);
}