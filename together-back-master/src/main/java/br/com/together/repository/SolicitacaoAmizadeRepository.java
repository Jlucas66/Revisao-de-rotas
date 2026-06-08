package br.com.together.repository;

import br.com.together.model.SolicitacaoAmizade;
import br.com.together.model.StatusSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SolicitacaoAmizadeRepository extends JpaRepository<SolicitacaoAmizade, String> {

    List<SolicitacaoAmizade> findByDestinatariaIdAndStatus(
            String destinatariaId,
            StatusSolicitacao status);

    @Query("""
        SELECT COUNT(s) > 0 FROM SolicitacaoAmizade s
        WHERE s.solicitante.id = :solicitanteId
        AND s.destinataria.id = :destinatariaId
        AND s.status = 'PENDENTE'
    """)
    boolean existsSolicitacaoPendente(
            @Param("solicitanteId") String solicitanteId,
            @Param("destinatariaId") String destinatariaId);
}