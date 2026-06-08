package br.com.together.repository;

import br.com.together.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RotaRepository extends JpaRepository<Rota, String> {

    List<Rota> findByUsuaria(Usuaria usuaria);

    List<Rota> findByUsuariaAndStatusIn(Usuaria usuaria, List<StatusRota> status);

    List<Rota> findByUsuariaAndStatusNotIn(Usuaria usuaria, List<StatusRota> status);

    List<Rota> findByStatusNotIn(List<StatusRota> statusExcluidos);

    List<Rota> findByVisibilidade(VisibilidadeRota visibilidade);

    @Query(value = """
    SELECT DISTINCT r.*
    FROM rota r
    LEFT JOIN ponto_encontro pe
        ON pe.id = r.ponto_encontro_id
    LEFT JOIN endereco e
        ON e.id = pe.endereco_id
    WHERE r.status IN (:statuses)
    AND (
        6371000 * 2 * ASIN(SQRT(
            POWER(SIN((RADIANS(:lat) - RADIANS(CAST(r.origem_latitude AS double precision))) / 2), 2)
            + COS(RADIANS(:lat))
            * COS(RADIANS(CAST(r.origem_latitude AS double precision)))
            * POWER(SIN((RADIANS(:lon) - RADIANS(CAST(r.origem_longitude AS double precision))) / 2), 2)
        ))
    ) <= :raioMetros
            AND (
        :busca IS NULL OR :busca = '' OR
        lower(translate(r.nome,
            'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
            'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN'))
            LIKE '%' || lower(translate(:busca,
                'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
                'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN')) || '%' OR
        lower(translate(r.nome_origem,
            'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
            'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN'))
            LIKE '%' || lower(translate(:busca,
                'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
                'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN')) || '%' OR
        lower(translate(r.nome_destino,
            'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
            'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN'))
            LIKE '%' || lower(translate(:busca,
                'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
                'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN')) || '%' OR
        lower(translate(pe.nome_local,
            'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
            'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN'))
            LIKE '%' || lower(translate(:busca,
                'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
                'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN')) || '%' OR
        lower(translate(e.logradouro,
            'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
            'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN'))
            LIKE '%' || lower(translate(:busca,
                'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
                'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN')) || '%' OR
        lower(translate(e.bairro,
            'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
            'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN'))
            LIKE '%' || lower(translate(:busca,
                'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
                'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN')) || '%' OR
        lower(translate(e.cidade,
            'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
            'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN'))
            LIKE '%' || lower(translate(:busca,
                'àáâãäåèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝçÇñÑ',
                'aaaaaaeeeeiiiioooooouuuuyAAAAAEEEEIIIIOOOOOUUUUYcCnN')) || '%'
            )
    """, nativeQuery = true)
    List<Rota> buscarRotasProximasComBuscaInteligente(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("raioMetros") double raioMetros,
            @Param("busca") String busca,
            @Param("statuses") List<String> statuses
    );

    // Adicionar no RotaRepository
    Optional<Rota> findTopByUsuariaAndStatusInOrderByCriadoEmDesc(
            Usuaria usuaria, List<StatusRota> status);
}