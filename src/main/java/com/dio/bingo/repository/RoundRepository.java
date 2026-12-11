package com.dio.bingo.repository;

import com.dio.bingo.document.RoundDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface RoundRepository extends ReactiveMongoRepository<RoundDocument, String> {

    Flux<RoundDocument> findByStatus(RoundDocument.RoundStatus status);

    Flux<RoundDocument> findByStatusOrderByCreatedAtDesc(RoundDocument.RoundStatus status);
}