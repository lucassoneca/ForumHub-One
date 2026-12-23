package com.example.forumhub.dto;

import com.example.forumhub.model.Resposta;

import java.time.LocalDateTime;

public record RespostaResponse(Long id, String mensagem, String autor, boolean solucao, LocalDateTime dataCriacao) {

    public RespostaResponse(Resposta resposta) {
        this(resposta.getId(), resposta.getMensagem(), resposta.getAutor().getUsername(),
                resposta.isSolucao(), resposta.getDataCriacao());
    }
}
