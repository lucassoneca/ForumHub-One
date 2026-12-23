package com.example.forumhub.controller;

import com.example.forumhub.dto.PaginaResponse;
import com.example.forumhub.dto.TopicoRequest;
import com.example.forumhub.dto.TopicoResponse;
import com.example.forumhub.dto.TopicoResumo;
import com.example.forumhub.model.Estado;
import com.example.forumhub.model.Usuario;
import com.example.forumhub.service.TopicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@Tag(name = "Tópicos")
@RestController
@RequestMapping("/api/topicos")
public class TopicoController {

    private final TopicoService service;

    public TopicoController(TopicoService service) {
        this.service = service;
    }

    @Operation(summary = "Listar tópicos, do mais novo para o mais antigo")
    @GetMapping
    public ResponseEntity<PaginaResponse<TopicoResumo>> listar(
            @RequestParam(defaultValue = "") String texto,
            @RequestParam(defaultValue = "") String curso,
            @RequestParam(required = false) Estado estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(service.listar(texto, curso, estado, pagina));
    }

    @Operation(summary = "Listar os assuntos que já têm tópicos")
    @GetMapping("/cursos")
    public ResponseEntity<List<String>> listarCursos() {
        return ResponseEntity.ok(service.listarCursos());
    }

    @Operation(summary = "Ver um tópico com as respostas")
    @GetMapping("/{id}")
    public ResponseEntity<TopicoResponse> detalhar(@PathVariable Long id) {
        return ResponseEntity.ok(service.detalhar(id));
    }

    @Operation(summary = "Criar um tópico")
    @PostMapping
    public ResponseEntity<TopicoResponse> criar(@RequestBody @Valid TopicoRequest dto,
                                                @AuthenticationPrincipal Usuario usuario) {
        TopicoResponse topico = service.criar(dto, usuario);
        return ResponseEntity.created(URI.create("/api/topicos/" + topico.id())).body(topico);
    }

    @Operation(summary = "Editar um tópico seu")
    @PutMapping("/{id}")
    public ResponseEntity<TopicoResponse> atualizar(@PathVariable Long id, @RequestBody @Valid TopicoRequest dto,
                                                    @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(service.atualizar(id, dto, usuario));
    }

    @Operation(summary = "Apagar um tópico seu")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        service.deletar(id, usuario);
        return ResponseEntity.noContent().build();
    }
}
