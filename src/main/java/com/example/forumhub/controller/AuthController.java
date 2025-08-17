package com.example.forumhub.controller;

import com.example.forumhub.dto.LoginRequest;
import com.example.forumhub.model.Usuario;
import com.example.forumhub.service.AuthenticationService;
import com.example.forumhub.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class AuthController {

    private final AuthenticationManager manager;
    private final TokenService tokenService;
    private final AuthenticationService authService;

    public AuthController(AuthenticationManager manager, TokenService tokenService, AuthenticationService authService) {
        this.manager = manager;
        this.tokenService = tokenService;
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> autenticar(@RequestBody @Valid LoginRequest dto) {
        Authentication authentication = manager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.username(), dto.senha())
        );
        Usuario usuario = (Usuario) authentication.getPrincipal();
        String token = tokenService.gerarToken(usuario);
        return ResponseEntity.ok(token);
    }
}
