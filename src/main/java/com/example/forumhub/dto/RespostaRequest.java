package com.example.forumhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RespostaRequest(
        @NotBlank(message = "Escreva a resposta")
        @Size(max = 5000, message = "A resposta pode ter até 5000 caracteres") String mensagem
) {
}
