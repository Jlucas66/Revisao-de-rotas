package br.com.together.repository;

import br.com.together.model.StatusConta;
import br.com.together.model.Usuaria;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuariaRepository extends JpaRepository<Usuaria, String> {
    boolean existsUsuariaByCpf(@CPF String cpf);
    boolean existsUsuariaByEmail(@NotBlank String email);
    boolean existsUsuariaByTelefone(@NotBlank String telefone);

    Optional<Usuaria> findByEmail(String identificador);
    Optional<Usuaria> findByCpf(String identificador);
    Optional<Usuaria> findByTelefone(String identificador);

    Page<Usuaria> findByNomeContainingIgnoreCase(String nomeFiltro, Pageable pageable);

    Page<Usuaria> findByNomeContainingIgnoreCaseAndStatusContaNot(String nome, StatusConta statusConta, Pageable pageable);

    Page<Usuaria> findByStatusContaNot(StatusConta statusConta, Pageable pageable);

    @Modifying
    @Query("""
    UPDATE Usuaria u SET
        u.nome            = 'Usuária Excluída',
        u.email           = :email,
        u.cpf             = null,
        u.dataNascimento  = :dataPadrao,
        u.senhaHash       = :senha,
        u.telefone        = null,
        u.bio             = null,
        u.fotoPerfil      = null,
        u.statusConta     = :status
    WHERE u.id = :id
""")
    void anonimizarDadosUsuaria(
            @Param("id")          String id,
            @Param("email")       String email,
            @Param("senha")       String senha,
            @Param("status")      StatusConta status,
            @Param("dataPadrao") LocalDate dataPadrao
    );

    @Query("""
    SELECT u FROM Usuaria u
    WHERE LOWER(u.nome) LIKE LOWER(CONCAT('%', :nome, '%'))
    AND u.id <> :usuariaId
    AND u.statusConta = 'ATIVA'
""")
    List<Usuaria> buscarPorNomeExcluindoUsuaria(
            @Param("nome") String nome,
            @Param("usuariaId") String usuariaId);
}
