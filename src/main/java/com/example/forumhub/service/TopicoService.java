package com.example.forumhub.service;

import com.example.forumhub.dto.PaginaResponse;
import com.example.forumhub.dto.TopicoRequest;
import com.example.forumhub.dto.TopicoResponse;
import com.example.forumhub.dto.TopicoResumo;
import com.example.forumhub.exception.RecursoNaoEncontradoException;
import com.example.forumhub.exception.RegraDeNegocioException;
import com.example.forumhub.model.Estado;
import com.example.forumhub.model.Topico;
import com.example.forumhub.model.Usuario;
import com.example.forumhub.repository.TopicoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TopicoService {

    private static final int TOPICOS_POR_PAGINA = 10;

    private final TopicoRepository repository;

    public TopicoService(TopicoRepository repository) {
        this.repository = repository;
    }

    public PaginaResponse<TopicoResumo> listar(String texto, String curso, Estado estado, int pagina) {
        return new PaginaResponse<>(repository.buscar(texto.trim().toLowerCase(), curso, estado,
                PageRequest.of(Math.max(pagina, 0), TOPICOS_POR_PAGINA)));
    }

    public List<String> listarCursos() {
        return repository.listarCursos();
    }

    @Transactional(readOnly = true)
    public TopicoResponse detalhar(Long id) {
        return new TopicoResponse(buscarPorId(id));
    }

    @Transactional
    public TopicoResponse criar(TopicoRequest dto, Usuario autor) {
        if (repository.existsByTituloAndMensagem(dto.titulo(), dto.mensagem())) {
            throw new RegraDeNegocioException("Já existe um tópico igual a este.");
        }
        Topico topico = Topico.builder()
                .titulo(dto.titulo())
                .mensagem(dto.mensagem())
                .curso(dto.curso())
                .autor(autor)
                .build();
        return new TopicoResponse(repository.save(topico));
    }

    @Transactional
    public TopicoResponse atualizar(Long id, TopicoRequest dto, Usuario usuario) {
        Topico topico = buscarParaAlterar(id, usuario);
        topico.setTitulo(dto.titulo());
        topico.setMensagem(dto.mensagem());
        topico.setCurso(dto.curso());
        return new TopicoResponse(topico);
    }

    @Transactional
    public void deletar(Long id, Usuario usuario) {
        repository.delete(buscarParaAlterar(id, usuario));
    }

    // Usados também pelo RespostaService

    Topico buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Este tópico não existe ou foi apagado."));
    }

    Topico buscarParaAlterar(Long id, Usuario usuario) {
        Topico topico = buscarPorId(id);
        if (!usuario.podeAlterar(topico.getAutor())) {
            throw new AccessDeniedException("Só quem criou o tópico pode fazer isso.");
        }
        return topico;
    }
}
