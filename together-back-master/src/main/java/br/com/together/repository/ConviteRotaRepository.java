package br.com.together.repository;

import br.com.together.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConviteRotaRepository extends JpaRepository<ConviteRota, String> {

    Optional<ConviteRota> findByRotaAndConvidadaAndStatus(
            Rota rota, Usuaria convidada, StatusConvite status
    );

    Optional<ConviteRota> findByIdAndConvidada(String id, Usuaria convidada);

    List<ConviteRota> findByStatusAndExpiraEmBefore(StatusConvite status, OffsetDateTime data);
}