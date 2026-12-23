package com.example.forumhub.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaResponse<T>(List<T> itens, int pagina, int totalPaginas, long totalItens) {

    public PaginaResponse(Page<T> page) {
        this(page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
    }
}
