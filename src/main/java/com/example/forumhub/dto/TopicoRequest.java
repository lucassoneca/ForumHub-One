package com.example.forumhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// O autor não vem daqui: é sempre quem está logado.
public record TopicoRequest(
        @NotBlank(message = "Escreva um título")
        @Size(max = 150, message = "O título pode ter até 150 caracteres") String titulo,

        @NotBlank(message = "Escreva a mensagem")
        @Size(max = 5000, message = "A mensagem pode ter até 5000 caracteres") String mensagem,

        @NotBlank(message = "Informe o assunto")
        @Size(max = 60, message = "O assunto pode ter até 60 caracteres") String curso
) {
}
