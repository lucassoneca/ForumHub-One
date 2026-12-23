package com.example.forumhub.service;

import com.example.forumhub.dto.RespostaRequest;
import com.example.forumhub.dto.TopicoResponse;
import com.example.forumhub.exception.RecursoNaoEncontradoException;
import com.example.forumhub.model.Estado;
import com.example.forumhub.model.Resposta;
import com.example.forumhub.model.Topico;
import com.example.forumhub.model.Usuario;
import com.example.forumhub.repository.RespostaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Toda operação devolve o tópico atualizado, que é o que a tela mostra. */
@Service
public class RespostaService {

    private final RespostaRepository repository;
    private final TopicoService topicoService;

    public RespostaService(RespostaRepository repository, TopicoService topicoService) {
        this.repository = repository;
        this.topicoService = topicoService;
    }

    @Transactional
    public TopicoResponse responder(Long topicoId, RespostaRequest dto, Usuario autor) {
        Topico topico = topicoService.buscarPorId(topicoId);
        Resposta resposta = Resposta.builder().mensagem(dto.mensagem()).topico(topico).autor(autor).build();
        topico.getRespostas().add(repository.save(resposta));
        return new TopicoResponse(topico);
    }

    @Transactional
    public TopicoResponse atualizar(Long topicoId, Long id, RespostaRequest dto, Usuario usuario) {
        Resposta resposta = buscarParaAlterar(topicoId, id, usuario);
        resposta.setMensagem(dto.mensagem());
        return new TopicoResponse(resposta.getTopico());
    }

    @Transactional
    public TopicoResponse deletar(Long topicoId, Long id, Usuario usuario) {
        Resposta resposta = buscarParaAlterar(topicoId, id, usuario);
        Topico topico = resposta.getTopico();
        topico.getRespostas().remove(resposta);
        // Sem a resposta que resolvia, a dúvida volta a ficar aberta
        if (resposta.isSolucao()) topico.setEstado(Estado.ABERTO);
        return new TopicoResponse(topico);
    }

    /** Quem perguntou escolhe a resposta que resolveu. Só existe uma solução por tópico. */
    @Transactional
    public TopicoResponse marcarSolucao(Long topicoId, Long id, Usuario usuario) {
        Topico topico = topicoService.buscarParaAlterar(topicoId, usuario);
        Resposta escolhida = buscar(topicoId, id);
        topico.getRespostas().forEach(resposta -> resposta.setSolucao(resposta.equals(escolhida)));
        topico.setEstado(Estado.RESOLVIDO);
        return new TopicoResponse(topico);
    }

    private Resposta buscar(Long topicoId, Long id) {
        return repository.findByIdAndTopicoId(id, topicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Esta resposta não existe ou foi apagada."));
    }

    private Resposta buscarParaAlterar(Long topicoId, Long id, Usuario usuario) {
        Resposta resposta = buscar(topicoId, id);
        if (!usuario.podeAlterar(resposta.getAutor())) {
            throw new AccessDeniedException("Só quem escreveu a resposta pode fazer isso.");
        }
        return resposta;
    }
}
