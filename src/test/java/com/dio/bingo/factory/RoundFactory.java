package com.dio.bingo.factory;

import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.RoundRequest;
import com.github.javafaker.Faker;

public class RoundFactory {

    private static final Faker FAKER = new Faker();

    public static RoundRequest roundRequest() {
        return RoundRequest.builder()
                .name(FAKER.game().name())
                .description(FAKER.lorem().sentence())
                .maxPlayers(FAKER.number().numberBetween(2, 100))
                .cardSize(FAKER.number().numberBetween(3, 5))
                .numbersRange(FAKER.number().numberBetween(25, 100))
                .build();
    }

    public static RoundRequest roundRequest(String name, int maxPlayers, int cardSize, int numbersRange) {
        return RoundRequest.builder()
                .name(name)
                .description(FAKER.lorem().sentence())
                .maxPlayers(maxPlayers)
                .cardSize(cardSize)
                .numbersRange(numbersRange)
                .build();
    }

    public static RoundDocument roundDocument() {
        RoundDocument document = new RoundDocument();
        document.setName(FAKER.game().name());
        document.setDescription(FAKER.lorem().sentence());
        document.setMaxPlayers(FAKER.number().numberBetween(2, 100));
        document.setCardSize(FAKER.number().numberBetween(3, 5));
        document.setNumbersRange(FAKER.number().numberBetween(25, 100));
        document.setStatus(RoundDocument.RoundStatus.WAITING);
        return document;
    }

    public static RoundDocument roundDocument(String name, int maxPlayers, int cardSize, int numbersRange) {
        RoundDocument document = new RoundDocument();
        document.setName(name);
        document.setDescription(FAKER.lorem().sentence());
        document.setMaxPlayers(maxPlayers);
        document.setCardSize(cardSize);
        document.setNumbersRange(numbersRange);
        document.setStatus(RoundDocument.RoundStatus.WAITING);
        return document;
    }

    public static RoundDocument roundDocumentInProgress(String name, int maxPlayers, int cardSize, int numbersRange) {
        RoundDocument document = roundDocument(name, maxPlayers, cardSize, numbersRange);
        document.setStatus(RoundDocument.RoundStatus.IN_PROGRESS);
        return document;
    }
}