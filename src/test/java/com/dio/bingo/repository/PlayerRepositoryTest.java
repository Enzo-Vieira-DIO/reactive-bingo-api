package com.dio.bingo.repository;

import com.dio.bingo.document.PlayerDocument;
import com.dio.bingo.factory.PlayerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@ActiveProfiles("test")
class PlayerRepositoryTest {

    @Autowired
    private PlayerRepository playerRepository;

    @Test
    void shouldSaveAndFindPlayer() {
        PlayerDocument player = PlayerFactory.playerDocument("John Doe", "john@example.com");

        Mono<PlayerDocument> saved = playerRepository.save(player)
                .flatMap(savedPlayer -> playerRepository.findById(savedPlayer.getId()));

        StepVerifier.create(saved)
                .assertNext(found -> {
                    assertThat(found.getName()).isEqualTo("John Doe");
                    assertThat(found.getEmail()).isEqualTo("john@example.com");
                })
                .verifyComplete();
    }

    @Test
    void shouldFindByEmail() {
        PlayerDocument player = PlayerFactory.playerDocument("Jane Smith", "jane@example.com");

        Mono<PlayerDocument> found = playerRepository.save(player)
                .flatMap(saved -> playerRepository.findByEmail("jane@example.com"));

        StepVerifier.create(found)
                .assertNext(p -> assertThat(p.getEmail()).isEqualTo("jane@example.com"))
                .verifyComplete();
    }

    @Test
    void shouldFindByNameContainingIgnoreCase() {
        PlayerDocument player1 = PlayerFactory.playerDocument("Alice Johnson", "alice@example.com");
        PlayerDocument player2 = PlayerFactory.playerDocument("Bob Johnson", "bob@example.com");
        PlayerDocument player3 = PlayerFactory.playerDocument("Charlie Brown", "charlie@example.com");

        Mono<Long> foundCount = playerRepository.save(player1)
                .then(playerRepository.save(player2))
                .then(playerRepository.save(player3))
                .thenMany(playerRepository.findByNameContainingIgnoreCase("johnson"))
                .count();

        StepVerifier.create(foundCount)
                .expectNext(2L)
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyWhenEmailNotFound() {
        Mono<PlayerDocument> found = playerRepository.findByEmail("nonexistent@example.com");

        StepVerifier.create(found)
                .verifyComplete();
    }

    @Test
    void shouldDeletePlayer() {
        PlayerDocument player = PlayerFactory.playerDocument("To Delete", "delete@example.com");

        Mono<Void> deleted = playerRepository.save(player)
                .flatMap(saved -> playerRepository.deleteById(saved.getId()))
                .then(playerRepository.findById(player.getId()));

        StepVerifier.create(deleted)
                .verifyComplete();
    }
}