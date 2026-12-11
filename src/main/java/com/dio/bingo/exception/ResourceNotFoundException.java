package com.dio.bingo.exception;

public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String resource, String id) {
        super("NOT_FOUND", resource + " not found with id: " + id);
    }
}