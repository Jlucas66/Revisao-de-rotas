package br.com.together.repository;

import br.com.together.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MensagemChatRepository extends JpaRepository<MensagemChat, String> {

    List<MensagemChat> findByRotaOrderByDataEnvioAsc(Rota rota);

    @Query("""
            SELECT m FROM MensagemChat m
            WHERE m.rota.id = :rotaId
            ORDER BY m.dataEnvio ASC
            """)
    Page<MensagemChat> findByRotaIdOrderByDataEnvioAsc(
            @Param("rotaId") String rotaId,
            Pageable pageable
    );
}