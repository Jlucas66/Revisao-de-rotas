package br.com.together.repository;

import br.com.together.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipacaoRotaRepository extends JpaRepository<ParticipacaoRota, String> {

    boolean existsByRotaAndUsuaria(Rota rota, Usuaria usuaria);

    Optional<ParticipacaoRota> findByRotaAndUsuaria(Rota rota, Usuaria usuaria);

    int countByRotaAndStatus(Rota rota, StatusParticipacao status);

    List<ParticipacaoRota> findByUsuariaAndStatus(Usuaria usuaria, StatusParticipacao status);

    List<ParticipacaoRota> findByUsuariaAndStatusAndRota_Status(
            Usuaria usuaria,
            StatusParticipacao statusParticipacao,
            StatusRota statusRota
    );

    List<ParticipacaoRota> findByRotaAndStatus(Rota rota, StatusParticipacao status);

    @Query("SELECT p.rota.id, COUNT(p) FROM ParticipacaoRota p " +
           "WHERE p.rota.id IN :rotaIds AND p.status = 'NO_ROTA' " +
           "GROUP BY p.rota.id")
    List<Object[]> contarParticipantesEmLote(@Param("rotaIds") List<String> rotaIds);

    @Query("SELECT p.rota.id FROM ParticipacaoRota p " +
           "WHERE p.usuaria.id = :usuariaId AND p.rota.id IN :rotaIds " +
           "AND p.status = 'NO_ROTA'")
    List<String> findRotasParticipandoEmLote(@Param("usuariaId") String usuariaId, @Param("rotaIds") List<String> rotaIds);

    boolean existsByRotaIdAndUsuariaId(String id, String id1);

    boolean existsByRotaIdAndUsuariaIdAndStatus(String id, String id1, StatusParticipacao statusParticipacao);

    List<ParticipacaoRota> findByRotaIdAndStatusAndNotificacoesAtivasTrue(String id, StatusParticipacao statusParticipacao);
}