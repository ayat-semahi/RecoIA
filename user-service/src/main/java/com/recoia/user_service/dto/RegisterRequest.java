package com.recoia.user_service.dto;

import java.util.Set;

public record RegisterRequest(String nom, String email, String password, Set<String> interets) {}