package com.example.forumhub.controller;

import com.example.forumhub.dto.CadastroRequest;
import com.example.forumhub.dto.LoginRequest;
import com.example.forumhub.dto.LoginResponse;
import com.example.forumhub.model.Usuario;
import com.example.forumhub.service.AuthenticationService;
import com.example.forumhub.service.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Acesso")
@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthenticationManager manager;
    private final TokenService tokenService;
    private final AuthenticationService authService;

    public AuthController(AuthenticationManager manager, TokenService tokenService, AuthenticationService authService) {
        this.manager = manager;
        this.tokenService = tokenService;
        this.authService = authService;
    }

    @Operation(summary = "Entrar e receber o token")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> autenticar(@RequestBody @Valid LoginRequest dto) {
        Authentication authentication = manager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.username(), dto.senha())
        );
        return ResponseEntity.ok(responderCom((Usuario) authentication.getPrincipal()));
    }

    @Operation(summary = "Criar uma conta e já entrar")
    @PostMapping("/cadastro")
    public ResponseEntity<LoginResponse> cadastrar(@RequestBody @Valid CadastroRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(responderCom(authService.cadastrar(dto)));
    }

    private LoginResponse responderCom(Usuario usuario) {
        return new LoginResponse(tokenService.gerarToken(usuario), usuario.getUsername(), usuario.getPerfil());
    }
}
