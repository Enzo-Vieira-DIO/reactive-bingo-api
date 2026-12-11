package com.dio.bingo.factory;

import com.dio.bingo.document.PlayerDocument;
import com.dio.bingo.dto.request.PlayerRequest;
import com.github.javafaker.Faker;

public class PlayerFactory {

    private static final Faker FAKER = new Faker();

    public static PlayerRequest playerRequest() {
        return PlayerRequest.builder()
                .name(FAKER.name().fullName())
                .email(FAKER.internet().emailAddress())
                .build();
    }

    public static PlayerRequest playerRequest(String name, String email) {
        return PlayerRequest.builder()
                .name(name)
                .email(email)
                .build();
    }

    public static PlayerDocument playerDocument() {
        PlayerDocument document = new PlayerDocument();
        document.setName(FAKER.name().fullName());
        document.setEmail(FAKER.internet().emailAddress());
        return document;
    }

    public static PlayerDocument playerDocument(String name, String email) {
        PlayerDocument document = new PlayerDocument();
        document.setName(name);
        document.setEmail(email);
        return document;
    }
}