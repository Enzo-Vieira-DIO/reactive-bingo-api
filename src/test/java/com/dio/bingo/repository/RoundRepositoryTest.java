package com.dio.bingo.repository;

import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.factory.RoundFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@ActiveProfiles("test")
class RoundRepositoryTest {

    @Autowired
    private RoundRepository roundRepository;

    @Test
    void shouldSaveAndFindRound() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);

        Mono<RoundDocument> saved = roundRepository.save(round)
                .flatMap(savedRound -> roundRepository.findById(savedRound.getId()));

        StepVerifier.create(saved)
                .assertNext(found -> {
                    assertThat(found.getName()).isEqualTo("Test Round");
                    assertThat(found.getMaxPlayers()).isEqualTo(10);
                    assertThat(found.getCardSize()).isEqualTo(5);
                    assertThat(found.getNumbersRange()).isEqualTo(75);
                    assertThat(found.getStatus()).isEqualTo(RoundDocument.RoundStatus.WAITING);
                })
                .verifyComplete();
    }

    @Test
    void shouldFindByStatus() {
        RoundDocument waiting = RoundFactory.roundDocument("Waiting Round", 10, 5, 75);
        RoundDocument inProgress = RoundFactory.roundDocumentInProgress("In Progress Round", 10, 5, 75);

        Mono<Long> waitingCount = roundRepository.save(waiting)
                .then(roundRepository.save(inProgress))
                .thenMany(roundRepository.findByStatus(RoundDocument.RoundStatus.WAITING))
                .count();

        StepVerifier.create(waitingCount)
                .expectNext(1L)
                .verifyComplete();

        Mono<Long> inProgressCount = roundRepository.findByStatus(RoundDocument.RoundStatus.IN_PROGRESS)
                .count();

        StepVerifier.create(inProgressCount)
                .expectNext(1L)
                .verifyComplete();
    }

    @Test
    void shouldFindByStatusOrderByCreatedAtDesc() {
        RoundDocument round1 = RoundFactory.roundDocument("First Round", 10, 5, 75);
        RoundDocument round2 = RoundFactory.roundDocument("Second Round", 10, 5, 75);

        Mono<Long> count = roundRepository.save(round1)
                .then(roundRepository.save(round2))
                .thenMany(roundRepository.findByStatusOrderByCreatedAtDesc(RoundDocument.RoundStatus.WAITING))
                .count();

        StepVerifier.create(count)
                .expectNext(2L)
                .verifyComplete();
    }

    @Test
    void shouldDeleteRound() {
        RoundDocument round = RoundFactory.roundDocument("To Delete", 10, 5, 75);

        Mono<Void> deleted = roundRepository.save(round)
                .flatMap(saved -> roundRepository.deleteById(saved.getId()))
                .then(roundRepository.findById(round.getId()));

        StepVerifier.create(deleted)
                .verifyComplete();
    }
}