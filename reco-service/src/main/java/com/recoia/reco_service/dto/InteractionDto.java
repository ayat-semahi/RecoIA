package com.recoia.reco_service.dto;

public record InteractionDto(Long userId, Long bookId, String type, Integer rating) {}