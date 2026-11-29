package com.recoia.reco_service.dto;

public record BookDto(Long id, String titre, String auteur, String genre,
                      String description, String imageUrl) {}