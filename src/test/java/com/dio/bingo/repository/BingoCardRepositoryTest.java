package com.dio.bingo.repository;

import com.dio.bingo.document.BingoCardDocument;
import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.factory.CardFactory;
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
class BingoCardRepositoryTest {

    @Autowired
    private BingoCardRepository cardRepository;

    @Autowired
    private RoundRepository roundRepository;

    @Test
    void shouldSaveAndFindCard() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);

        Mono<BingoCardDocument> saved = roundRepository.save(round)
                .flatMap(savedRound -> {
                    BingoCardDocument card = CardFactory.bingoCardDocument(savedRound.getId(), "player-1", savedRound);
                    return cardRepository.save(card);
                })
                .flatMap(savedCard -> cardRepository.findById(savedCard.getId()));

        StepVerifier.create(saved)
                .assertNext(found -> {
                    assertThat(found.getPlayerId()).isEqualTo("player-1");
                    assertThat(found.getNumbers()).hasSize(25);
                    assertThat(found.getGrid()).hasSize(5);
                    assertThat(found.isCompleted()).isFalse();
                })
                .verifyComplete();
    }

    @Test
    void shouldFindByPlayerIdAndRoundId() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);

        Mono<BingoCardDocument> found = roundRepository.save(round)
                .flatMap(savedRound -> {
                    BingoCardDocument card = CardFactory.bingoCardDocument(savedRound.getId(), "player-1", savedRound);
                    return cardRepository.save(card);
                })
                .flatMap(savedCard -> cardRepository.findByPlayerIdAndRoundId("player-1", savedCard.getRoundId()));

        StepVerifier.create(found)
                .assertNext(card -> assertThat(card.getPlayerId()).isEqualTo("player-1"))
                .verifyComplete();
    }

    @Test
    void shouldFindByRoundId() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);

        Mono<Long> count = roundRepository.save(round)
                .flatMapMany(savedRound -> {
                    BingoCardDocument card1 = CardFactory.bingoCardDocument(savedRound.getId(), "player-1", savedRound);
                    BingoCardDocument card2 = CardFactory.bingoCardDocument(savedRound.getId(), "player-2", savedRound);
                    return cardRepository.save(card1).then(cardRepository.save(card2));
                })
                .thenMany(cardRepository.findByRoundId(round.getId()))
                .count();

        StepVerifier.create(count)
                .expectNext(2L)
                .verifyComplete();
    }

    @Test
    void shouldFindCompletedCardsByRoundId() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);

        Mono<Long> completedCount = roundRepository.save(round)
                .flatMapMany(savedRound -> {
                    BingoCardDocument completed = CardFactory.completedBingoCardDocument(savedRound.getId(), "player-1", savedRound);
                    BingoCardDocument notCompleted = CardFactory.bingoCardDocument(savedRound.getId(), "player-2", savedRound);
                    return cardRepository.save(completed).then(cardRepository.save(notCompleted));
                })
                .thenMany(cardRepository.findCompletedCardsByRoundId(round.getId()))
                .count();

        StepVerifier.create(completedCount)
                .expectNext(1L)
                .verifyComplete();
    }

    @Test
    void shouldFindByPlayerId() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);

        Mono<Long> count = roundRepository.save(round)
                .flatMapMany(savedRound -> {
                    BingoCardDocument card1 = CardFactory.bingoCardDocument(savedRound.getId(), "player-1", savedRound);
                    BingoCardDocument card2 = CardFactory.bingoCardDocument(savedRound.getId(), "player-1", savedRound);
                    return cardRepository.save(card1).then(cardRepository.save(card2));
                })
                .thenMany(cardRepository.findByPlayerId("player-1"))
                .count();

        StepVerifier.create(count)
                .expectNext(2L)
                .verifyComplete();
    }
}