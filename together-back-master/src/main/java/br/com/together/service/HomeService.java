package br.com.together.service;

import br.com.together.dto.*;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.*;
import br.com.together.repository.RelatoRepository;
import br.com.together.repository.RotaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HomeService {

    private static final Logger log = LoggerFactory.getLogger(HomeService.class);

    @Autowired
    private EnderecoRecenteService enderecoRecenteService;

    @Autowired
    private RotaRepository rotaRepository;

    @Autowired
    private RelatoRepository relatoRepository;

    public HomeDTO carregarHome() {
        Usuaria usuaria = obterUsuariaLogada();

        log.info("Carregando Home para usuária id={}", usuaria.getId());

        UsuariaResumoDTO usuariaResumo = new UsuariaResumoDTO(
                usuaria.getId(),
                usuaria.getNome(),
                usuaria.getFotoPerfil()
        );

        List<EnderecoRecenteDTO> enderecosRecentes =
                enderecoRecenteService.buscarEnderecosRecentes(usuaria);

        List<AtalhoDTO> atalhos = montarAtalhos(usuaria);
        List<SecaoInformativaDTO> secoesInformativas = montarSecoesInformativas(usuaria);

        log.info("Home carregada com sucesso | usuariaId={} | endereçosRecentes={} | atalhos={} | seções={}",
                usuaria.getId(), enderecosRecentes.size(), atalhos.size(), secoesInformativas.size());

        return new HomeDTO(usuariaResumo, enderecosRecentes, atalhos, secoesInformativas);
    }

    private List<AtalhoDTO> montarAtalhos(Usuaria usuaria) {
        List<AtalhoDTO> atalhos = new ArrayList<>();

        Optional<Rota> rotaRecente = rotaRepository
                .findTopByUsuariaAndStatusInOrderByCriadoEmDesc(
                        usuaria,
                        List.of(StatusRota.EM_ANDAMENTO, StatusRota.CRIADA)
                );

        rotaRecente.ifPresentOrElse(
                rota -> atalhos.add(new AtalhoDTO(
                        "rota-ativa",
                        rota.getStatus() == StatusRota.EM_ANDAMENTO ? "Rota em andamento" : "Rota criada",
                        rota.getNome(),
                        "RouteDetail",
                        rota.getId()
                )),
                () -> atalhos.add(new AtalhoDTO(
                        "criar-rota",
                        "Criar rota",
                        "Comece uma nova rota",
                        "CreateRoute",
                        null
                ))
        );

        Optional<Relato> ultimoRelato = relatoRepository
                .findTopByUsuariaOrderByHorarioEnvioDesc(usuaria);

        ultimoRelato.ifPresentOrElse(
                relato -> atalhos.add(new AtalhoDTO(
                        "ultimo-relato",
                        "Último relato",
                        relato.getTipo().name(),
                        "ReportDetail",
                        relato.getId()
                )),
                () -> atalhos.add(new AtalhoDTO(
                        "criar-relato",
                        "Fazer relato",
                        "Relate algo na sua região",
                        "CreateReport",
                        null
                ))
        );

        atalhos.add(new AtalhoDTO(
                "mapa",
                "Mapa",
                "Ver mapa interativo",
                "Map",
                null
        ));

        return atalhos;
    }

    private List<SecaoInformativaDTO> montarSecoesInformativas(Usuaria usuaria) {
        List<SecaoInformativaDTO> secoes = new ArrayList<>();

        List<Rota> rotasAtivas = rotaRepository.findByUsuariaAndStatusIn(
                usuaria, List.of(StatusRota.EM_ANDAMENTO)
        );

        if (!rotasAtivas.isEmpty()) {
            secoes.add(new SecaoInformativaDTO(
                    "rotas-ativas",
                    "Você tem " + rotasAtivas.size() + " rota(s) em andamento",
                    "Acompanhe o progresso das suas rotas ativas."
            ));
        }

        List<Rota> rotasCriadas = rotaRepository.findByUsuariaAndStatusIn(
                usuaria, List.of(StatusRota.CRIADA)
        );

        if (!rotasCriadas.isEmpty()) {
            secoes.add(new SecaoInformativaDTO(
                    "rotas-aguardando",
                    rotasCriadas.size() == 1
                            ? "Você tem 1 rota aguardando início"
                            : "Você tem " + rotasCriadas.size() + " rotas aguardando início",
                    "Inicie quando estiver pronta para partir."
            ));
        }

        relatoRepository.findTopByUsuariaOrderByHorarioEnvioDesc(usuaria)
                .ifPresent(relato -> secoes.add(new SecaoInformativaDTO(
                        "ultimo-relato",
                        "Seu último relato foi: " + relato.getTipo().name(),
                        "Obrigada por contribuir com a segurança da comunidade."
                )));

        if (secoes.isEmpty()) {
            secoes.add(new SecaoInformativaDTO(
                    "bem-vinda",
                    "Bem-vinda, " + usuaria.getNome() + "!",
                    "Explore o mapa, crie rotas e contribua com relatos para tornar sua cidade mais segura."
            ));
        }

        return secoes;
    }

    public List<SecaoInformativaDTO> buscarSecoesInformativas() {
        Usuaria usuaria = obterUsuariaLogada();
        return montarSecoesInformativas(usuaria);
    }

    public Usuaria obterUsuariaLogada() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Usuaria)) {
            log.warn("Tentativa de acesso à Home sem autenticação válida");
            throw new RegraNegocioException("Apenas usuárias autenticadas podem realizar esta ação");
        }
        return (Usuaria) authentication.getPrincipal();
    }
}