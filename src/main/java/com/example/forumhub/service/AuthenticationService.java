package com.example.forumhub.service;

import com.example.forumhub.dto.CadastroRequest;
import com.example.forumhub.exception.RegraDeNegocioException;
import com.example.forumhub.model.Perfil;
import com.example.forumhub.model.Usuario;
import com.example.forumhub.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService implements UserDetailsService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Usuario loadUserByUsername(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    @Transactional
    public Usuario cadastrar(CadastroRequest dto) {
        if (repository.findByUsername(dto.username()).isPresent()) {
            throw usuarioRepetido(dto);
        }
        Usuario usuario = Usuario.builder()
                .username(dto.username())
                .senha(passwordEncoder.encode(dto.senha()))
                .perfil(Perfil.USUARIO)
                .build();
        try {
            return repository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) { // outra pessoa escolheu o mesmo nome neste instante
            throw usuarioRepetido(dto);
        }
    }

    private RegraDeNegocioException usuarioRepetido(CadastroRequest dto) {
        return new RegraDeNegocioException("O usuário '" + dto.username() + "' já existe. Escolha outro.");
    }
}
