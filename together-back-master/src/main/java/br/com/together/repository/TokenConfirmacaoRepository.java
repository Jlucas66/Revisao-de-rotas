package br.com.together.repository;

import br.com.together.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenConfirmacaoRepository extends JpaRepository<TokenConfirmacao, String> {
    Optional<TokenConfirmacao> findByToken(String token);
    void deleteByUsuaria(Usuaria usuaria);
    List<TokenConfirmacao> findByUsuaria(Usuaria usuaria);
    void deleteByUsuariaAndTipo(Usuaria usuaria, TipoToken tipoToken);
}
