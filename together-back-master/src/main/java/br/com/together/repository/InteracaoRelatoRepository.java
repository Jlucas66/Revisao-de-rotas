package br.com.together.repository;

import br.com.together.model.InteracaoRelato;
import br.com.together.model.TipoInteracaoEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InteracaoRelatoRepository extends JpaRepository<InteracaoRelato, String> {
    
    Optional<InteracaoRelato> findByRelatoIdAndUsuariaId(String relatoId, String usuariaId);

    long countByRelatoIdAndTipoInteracao(String relatoId, TipoInteracaoEnum tipoInteracao);

    @Query("SELECT i.relato.id, i.tipoInteracao, COUNT(i) " +
           "FROM InteracaoRelato i " +
           "WHERE i.relato.id IN :relatoIds " +
           "GROUP BY i.relato.id, i.tipoInteracao")
    List<Object[]> contarInteracoesEmLote(@Param("relatoIds") List<String> relatoIds);
}