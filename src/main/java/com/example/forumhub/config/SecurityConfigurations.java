package com.example.forumhub.config;

import com.example.forumhub.repository.UsuarioRepository;
import com.example.forumhub.service.TokenService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
public class SecurityConfigurations {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http, TokenService tokenService, UsuarioRepository usuarioRepository,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver erros) throws Exception {
        return http
                // Sem cookies de sessão não há o que o CSRF proteger: o token vai no cabeçalho
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rotas -> rotas
                        .requestMatchers("/api/login", "/api/cadastro").permitAll()
                        // Ler o fórum é livre; escrever exige login
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()
                        .anyRequest().authenticated())
                // Envia os erros de acesso para o TratadorDeErros, para saírem no mesmo formato dos outros
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, erro) -> erros.resolveException(req, res, null, erro))
                        .accessDeniedHandler((req, res, erro) -> erros.resolveException(req, res, null, erro)))
                .addFilterBefore(new JwtAuthFilter(tokenService, usuarioRepository),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
