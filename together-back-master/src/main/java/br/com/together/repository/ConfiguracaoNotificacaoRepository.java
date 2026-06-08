package br.com.together.repository;

import br.com.together.model.ConfiguracaoNotificacao;
import br.com.together.model.Usuaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfiguracaoNotificacaoRepository extends JpaRepository<ConfiguracaoNotificacao, String> {
    Optional<ConfiguracaoNotificacao> findByUsuaria(Usuaria usuaria);
    Optional<ConfiguracaoNotificacao> findByUsuariaId(String usuariaId);
}
