package com.example.forumhub.dto;

import com.example.forumhub.model.Estado;

import java.time.LocalDateTime;

/** Linha da listagem: sem a mensagem, só com o total de respostas. */
public record TopicoResumo(Long id, String titulo, String curso, Estado estado, String autor,
                           LocalDateTime dataCriacao, long totalRespostas) {
}
