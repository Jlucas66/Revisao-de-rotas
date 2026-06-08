package br.com.together.repository;

import br.com.together.model.ConfiguracaoVisibilidade;
import br.com.together.model.Usuaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * REPOSITORY: ConfiguracaoVisibilidade
 * 
 * Interface para acesso aos dados de configurações de visibilidade.
 * Estende JpaRepository fornecendo operações CRUD automáticas.
 * 
 * Métodos customizados:
 * - findByUsuaria: Busca a configuração por entidade Usuaria
 * - findByUsuariaId: Busca a configuração por ID da usuária
 */
@Repository
public interface ConfiguracaoVisibilidadeRepository extends JpaRepository<ConfiguracaoVisibilidade, String> {
    
    /**
     * Busca a configuração de visibilidade de uma usuária.
     * 
     * @param usuaria Entidade Usuaria
     * @return Optional com a configuração ou vazio se não existir
     */
    Optional<ConfiguracaoVisibilidade> findByUsuaria(Usuaria usuaria);
    
    /**
     * Busca a configuração de visibilidade pelo ID da usuária.
     * Mais eficiente para buscas por ID.
     * 
     * @param usuariaId ID da usuária
     * @return Optional com a configuração ou vazio se não existir
     */
    Optional<ConfiguracaoVisibilidade> findByUsuariaId(String usuariaId);
}
