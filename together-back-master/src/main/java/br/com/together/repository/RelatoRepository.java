package br.com.together.repository;

import br.com.together.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RelatoRepository extends JpaRepository<Relato, String> {
    Page<Relato> findByUsuaria(
            Usuaria usuaria,
            Pageable pageable
    );

    Page<Relato> findByLatitudeBetweenAndLongitudeBetween(
            BigDecimal latitudeMin,
            BigDecimal latitudeMax,
            BigDecimal longitudeMin,
            BigDecimal longitudeMax,
            Pageable pageable
    );

    @Query(value = """
    SELECT * FROM relato
    WHERE latitude  BETWEEN :latMin AND :latMax
    AND   longitude BETWEEN :lonMin AND :lonMax
    AND (CAST(:tipo AS text) IS NULL OR tipo = CAST(:tipo AS text))
    AND (CAST(:desde AS timestamptz) IS NULL OR horario_ocorrido >= CAST(:desde AS timestamptz))
""", nativeQuery = true)
    List<Relato> buscarPorBoundingBox(
            @Param("latMin") BigDecimal latMin,
            @Param("latMax") BigDecimal latMax,
            @Param("lonMin") BigDecimal lonMin,
            @Param("lonMax") BigDecimal lonMax,
            @Param("tipo")   String tipo,
            @Param("desde")  OffsetDateTime desde
    );

    Optional<Relato> findTopByUsuariaOrderByHorarioEnvioDesc(Usuaria usuaria);

    //rate limit: conta relatos da usuária nas últimas 2 horas
    @Query("SELECT COUNT(r) FROM Relato r WHERE r.usuaria = :usuaria AND r.horarioEnvio >= :desde")
    long contarRelatosRecentes(
            @Param("usuaria") Usuaria usuaria,
            @Param("desde")   OffsetDateTime desde
    );

    @Modifying
    @Query("UPDATE Relato r SET r.descricao = null WHERE r.usuaria = :usuaria")
    int anonimizarDescricoesPorUsuaria(@Param("usuaria") Usuaria usuaria);
}