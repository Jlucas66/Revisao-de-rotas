package br.com.together.repository;

import br.com.together.model.Conexao;
import br.com.together.model.StatusConexao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConexaoRepository extends JpaRepository<Conexao, String> {

        @Query("""
        SELECT c FROM Conexao c
        WHERE (c.usuariaA.id = :usuariaId OR c.usuariaB.id = :usuariaId)
        AND c.status = :status
    """)
        List<Conexao> findByUsuariaIdAndStatus(
                @Param("usuariaId") String usuariaId,
                @Param("status") StatusConexao status);

    // Verifica se existe uma conexão ATIVA entre as duas usuárias (qualquer direção)
    @Query("SELECT COUNT(c) > 0 FROM Conexao c WHERE c.status = 'ATIVA' AND " +
           "((c.usuariaA.id = :id1 AND c.usuariaB.id = :id2) OR " +
           "(c.usuariaA.id = :id2 AND c.usuariaB.id = :id1))")
    boolean existeConexaoAtiva(@Param("id1") String id1, @Param("id2") String id2);

    @Query("""
    SELECT COUNT(c) > 0 FROM Conexao c
    WHERE ((c.usuariaA.id = :idA AND c.usuariaB.id = :idB)
       OR  (c.usuariaA.id = :idB AND c.usuariaB.id = :idA))
    AND c.status = 'ATIVA'
""")
    boolean existsConexaoAtiva(
            @Param("idA") String idA,
            @Param("idB") String idB
    );
}