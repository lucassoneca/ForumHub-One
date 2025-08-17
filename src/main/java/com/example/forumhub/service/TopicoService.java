package com.example.forumhub.service;

import com.example.forumhub.model.Topico;
import com.example.forumhub.repository.TopicoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TopicoService {

    private final TopicoRepository repository;

    public TopicoService(TopicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Topico criar(Topico topico) {
        if (repository.findByTituloAndMensagem(topico.getTitulo(), topico.getMensagem()).isPresent()) {
            throw new IllegalArgumentException("Tópico duplicado!");
        }
        return repository.save(topico);
    }

    public List<Topico> listar() {
        return repository.findAll();
    }

    public Topico detalhar(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Tópico não encontrado"));
    }

    @Transactional
    public Topico atualizar(Long id, Topico novo) {
        Topico topico = detalhar(id);
        topico.setTitulo(novo.getTitulo());
        topico.setMensagem(novo.getMensagem());
        topico.setAutor(novo.getAutor());
        topico.setCurso(novo.getCurso());
        topico.setEstado(novo.getEstado());
        return repository.save(topico);
    }

    @Transactional
    public void deletar(Long id) {
        detalhar(id);
        repository.deleteById(id);
    }
}
