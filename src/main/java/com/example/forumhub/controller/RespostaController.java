package com.example.forumhub.controller;

import com.example.forumhub.dto.RespostaRequest;
import com.example.forumhub.dto.TopicoResponse;
import com.example.forumhub.model.Usuario;
import com.example.forumhub.service.RespostaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Respostas")
@RestController
@RequestMapping("/api/topicos/{topicoId}/respostas")
public class RespostaController {

    private final RespostaService service;

    public RespostaController(RespostaService service) {
        this.service = service;
    }

    @Operation(summary = "Responder um tópico")
    @PostMapping
    public ResponseEntity<TopicoResponse> responder(@PathVariable Long topicoId,
                                                    @RequestBody @Valid RespostaRequest dto,
                                                    @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.responder(topicoId, dto, usuario));
    }

    @Operation(summary = "Editar uma resposta sua")
    @PutMapping("/{id}")
    public ResponseEntity<TopicoResponse> atualizar(@PathVariable Long topicoId, @PathVariable Long id,
                                                    @RequestBody @Valid RespostaRequest dto,
                                                    @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(service.atualizar(topicoId, id, dto, usuario));
    }

    @Operation(summary = "Apagar uma resposta sua")
    @DeleteMapping("/{id}")
    public ResponseEntity<TopicoResponse> deletar(@PathVariable Long topicoId, @PathVariable Long id,
                                                  @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(service.deletar(topicoId, id, usuario));
    }

    @Operation(summary = "Marcar a resposta que resolveu a dúvida")
    @PutMapping("/{id}/solucao")
    public ResponseEntity<TopicoResponse> marcarSolucao(@PathVariable Long topicoId, @PathVariable Long id,
                                                        @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(service.marcarSolucao(topicoId, id, usuario));
    }
}
