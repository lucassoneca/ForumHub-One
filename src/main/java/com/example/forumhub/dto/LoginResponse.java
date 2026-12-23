package com.example.forumhub.dto;

import com.example.forumhub.model.Perfil;

public record LoginResponse(String token, String username, Perfil perfil) {
}
