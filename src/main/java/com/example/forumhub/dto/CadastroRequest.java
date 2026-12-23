package com.example.forumhub.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
        @NotNull(message = "Informe o usuário")
        @Pattern(regexp = "[a-z0-9_]{3,30}",
                message = "O usuário precisa ter de 3 a 30 letras minúsculas, números ou _")
        String username,

        // 72 é o máximo que o BCrypt considera
        @NotNull(message = "Informe a senha")
        @Size(min = 8, max = 72, message = "A senha precisa ter de 8 a 72 caracteres")
        String senha
) {
}
