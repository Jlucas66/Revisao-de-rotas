package br.com.together.repository;

import br.com.together.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DenunciaRepository extends JpaRepository<Denuncia, String> {

    boolean existsByAlvoIdAndDenuncianteAndTipoAlvo(
            String alvoId, Usuaria denunciante, TipoAlvoDenuncia tipoAlvo
    );
}