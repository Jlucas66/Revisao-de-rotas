package br.com.together.repository;

import br.com.together.model.EnderecoRecente;
import br.com.together.model.Usuaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnderecoRecenteRepository extends JpaRepository<EnderecoRecente, String> {

    List<EnderecoRecente> findTop5ByUsuariaOrderByUltimoUsoEmDesc(Usuaria usuaria);

    Optional<EnderecoRecente> findByUsuariaAndNomeAndLatitudeAndLongitude(
            Usuaria usuaria,
            String nome,
            java.math.BigDecimal latitude,
            java.math.BigDecimal longitude
    );
}