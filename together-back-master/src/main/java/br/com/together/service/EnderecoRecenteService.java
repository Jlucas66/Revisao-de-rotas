package br.com.together.service;

import br.com.together.dto.EnderecoRecenteDTO;
import br.com.together.model.EnderecoRecente;
import br.com.together.model.Usuaria;
import br.com.together.repository.EnderecoRecenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class EnderecoRecenteService {

    private static final Logger log = LoggerFactory.getLogger(EnderecoRecenteService.class);

    @Autowired
    private EnderecoRecenteRepository enderecoRecenteRepository;

    public void registrarEnderecoRecente(Usuaria usuaria, String nome, BigDecimal latitude, BigDecimal longitude) {
        enderecoRecenteRepository
                .findByUsuariaAndNomeAndLatitudeAndLongitude(usuaria, nome, latitude, longitude)
                .ifPresentOrElse(
                        existente -> {
                            existente.setUltimoUsoEm(OffsetDateTime.now());
                            enderecoRecenteRepository.save(existente);
                            log.info("Endereço recente atualizado para usuária id={}, local={}",
                                    usuaria.getId(), nome);
                        },
                        () -> {
                            EnderecoRecente novo = new EnderecoRecente();
                            novo.setUsuaria(usuaria);
                            novo.setNome(nome);
                            novo.setLatitude(latitude);
                            novo.setLongitude(longitude);
                            enderecoRecenteRepository.save(novo);
                            log.info("Endereço recente criado para usuária id={}, local={}",
                                    usuaria.getId(), nome);
                        }
                );
    }

    public List<EnderecoRecenteDTO> buscarEnderecosRecentes(Usuaria usuaria) {
        return enderecoRecenteRepository
                .findTop5ByUsuariaOrderByUltimoUsoEmDesc(usuaria)
                .stream()
                .map(e -> new EnderecoRecenteDTO(
                        e.getId(),
                        e.getNome(),
                        e.getLatitude(),
                        e.getLongitude()
                ))
                .toList();
    }
}