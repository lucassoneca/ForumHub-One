package com.example.forumhub.dto;

import com.example.forumhub.model.Estado;
import com.example.forumhub.model.Topico;

import java.time.LocalDateTime;
import java.util.List;

public record TopicoResponse(Long id, String titulo, String mensagem, String curso, Estado estado, String autor,
                             LocalDateTime dataCriacao, List<RespostaResponse> respostas) {

    public TopicoResponse(Topico topico) {
        this(topico.getId(), topico.getTitulo(), topico.getMensagem(), topico.getCurso(), topico.getEstado(),
                topico.getAutor().getUsername(), topico.getDataCriacao(),
                topico.getRespostas().stream().map(RespostaResponse::new).toList());
    }
}
