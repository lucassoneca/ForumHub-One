package com.example.forumhub.repository;

import com.example.forumhub.model.Resposta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RespostaRepository extends JpaRepository<Resposta, Long> {

    Optional<Resposta> findByIdAndTopicoId(Long id, Long topicoId);
}
