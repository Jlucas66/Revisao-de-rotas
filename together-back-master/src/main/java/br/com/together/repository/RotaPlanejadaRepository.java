package br.com.together.repository;

import br.com.together.model.RotaPlanejada;
import br.com.together.model.StatusRotaPlanejada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RotaPlanejadaRepository extends JpaRepository<RotaPlanejada, String> {

    @Modifying
    @Query("DELETE FROM RotaPlanejada r WHERE r.expiraEm < :agora AND r.status = 'PENDENTE'")
    int deletarExpiradas(OffsetDateTime agora);

    List<RotaPlanejada> findByUsuariaIdAndStatusOrderByCriadaEmDesc(String usuariaId, StatusRotaPlanejada status);

    Optional<RotaPlanejada> findByIdAndUsuariaIdAndStatus(String id, String usuariaId, StatusRotaPlanejada status);
}