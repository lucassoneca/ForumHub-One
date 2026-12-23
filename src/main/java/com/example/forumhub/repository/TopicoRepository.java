package com.example.forumhub.repository;

import com.example.forumhub.dto.TopicoResumo;
import com.example.forumhub.model.Estado;
import com.example.forumhub.model.Topico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TopicoRepository extends JpaRepository<Topico, Long> {

    boolean existsByTituloAndMensagem(String titulo, String mensagem);

    /** Filtros vazios são ignorados. O texto procura no título e na mensagem. */
    @Query("""
            SELECT new com.example.forumhub.dto.TopicoResumo(
                t.id, t.titulo, t.curso, t.estado, a.username, t.dataCriacao,
                (SELECT COUNT(r) FROM Resposta r WHERE r.topico = t))
            FROM Topico t JOIN t.autor a
            WHERE (:texto = '' OR LOWER(t.titulo) LIKE CONCAT('%', :texto, '%')
                               OR LOWER(t.mensagem) LIKE CONCAT('%', :texto, '%'))
              AND (:curso = '' OR t.curso = :curso)
              AND (:estado IS NULL OR t.estado = :estado)
            ORDER BY t.dataCriacao DESC, t.id DESC
            """)
    Page<TopicoResumo> buscar(String texto, String curso, Estado estado, Pageable pagina);

    @Query("SELECT DISTINCT t.curso FROM Topico t ORDER BY t.curso")
    List<String> listarCursos();
}
