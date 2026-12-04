package com.logisticasolidaria.Repository;

import com.logisticasolidaria.Model.Doacao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoacaoRepository extends JpaRepository<Doacao, Long> {

    @EntityGraph(attributePaths = "doador")
    List<Doacao> findAllByOrderByIdDesc();

    long countByDoadorId(Long usuarioId);
}
