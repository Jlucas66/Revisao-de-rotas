package br.com.together.repository;

import br.com.together.model.CadastroPendente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface CadastroPendenteRepository extends JpaRepository<CadastroPendente, String> {
    void deleteByEmail(@Email(message = "Email inválido") @NotBlank(message = "O email é obrigatório") String email);
    void deleteByCpf(@NotBlank(message = "O CPF é obrigatório") @CPF(message = "CPF inválido") String cpf);

    Optional<CadastroPendente> findByEmail(String email);

    @Modifying
    @Query("DELETE FROM CadastroPendente c WHERE c.expiracao < :agora")
    void deletarExpirados(@Param("agora") LocalDateTime agora);
}
