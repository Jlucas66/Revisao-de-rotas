package br.com.together.service;

import br.com.together.dto.ConfiguracaoNotificacaoDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.ConfiguracaoNotificacao;
import br.com.together.model.TipoAlertaEnum;
import br.com.together.model.TipoRelatoEnum;
import br.com.together.model.Usuaria;
import br.com.together.repository.ConfiguracaoNotificacaoRepository;
import br.com.together.repository.UsuariaRepository;
import br.com.together.request.AtualizarConfiguracaoNotificacaoRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ConfiguracaoNotificacaoService {

    @Autowired
    private ConfiguracaoNotificacaoRepository configuracaoRepository;

    @Autowired
    private UsuariaRepository usuariaRepository;

    /**
     * Busca as configurações de notificação da usuária autenticada.
     * Se não existir, cria uma configuração padrão automaticamente.
     *
     * @param usuariaId ID da usuária autenticada
     * @return Configuração de notificação em DTO
     * @throws RegraNegocioException se usuária não for encontrada
     */
    @Transactional(readOnly = true)
    public ConfiguracaoNotificacaoDTO obterConfiguracaoNotificacao(String usuariaId) {
        log.info("Buscando configuração de notificação para usuária: {}", usuariaId);

        Usuaria usuaria = usuariaRepository.findById(usuariaId)
                .orElseThrow(() -> {
                    log.error("Usuária não encontrada: {}", usuariaId);
                    return new RegraNegocioException("Usuária não encontrada.");
                });

        ConfiguracaoNotificacao configuracao = configuracaoRepository.findByUsuaria(usuaria)
                .orElseGet(() -> criarConfiguracaoPadrao(usuaria));

        log.info("Configuração de notificação obtida com sucesso para usuária: {}", usuariaId);
        return new ConfiguracaoNotificacaoDTO(configuracao);
    }

    /**
     * Atualiza as configurações de notificação da usuária autenticada.
     * Valida os dados recebidos antes de atualizar.
     *
     * @param usuariaId ID da usuária autenticada
     * @param request Dados da atualização
     * @return Configuração de notificação atualizada em DTO
     * @throws RegraNegocioException se houver falha na validação ou atualização
     */
    @Transactional
    public ConfiguracaoNotificacaoDTO atualizarConfiguracaoNotificacao(
            String usuariaId,
            AtualizarConfiguracaoNotificacaoRequest request) {

        log.info("Iniciando atualização de configuração de notificação para usuária: {}", usuariaId);

        try {
            // Validações
            validarConfiguracaoNotificacao(request);

            Usuaria usuaria = usuariaRepository.findById(usuariaId)
                    .orElseThrow(() -> {
                        log.error("Usuária não encontrada: {}", usuariaId);
                        return new RegraNegocioException("Usuária não encontrada.");
                    });

            ConfiguracaoNotificacao configuracao = configuracaoRepository.findByUsuaria(usuaria)
                    .orElseGet(() -> criarConfiguracaoPadrao(usuaria));

            // Atualiza os campos
            configuracao.setTipoAlerta(request.tipoAlerta());
            configuracao.setTiposPersonalizados(request.tiposPersonalizados());
            configuracao.setRaioAlcanceMetros(request.raioAlcanceMetros());
            configuracao.setSilenciarGrupos(request.silenciarGrupos());
            configuracao.setSilenciarContatos(request.silenciarContatos());
            configuracao.setDataUltimaAtualizacao(LocalDateTime.now());

            ConfiguracaoNotificacao configuracaoAtualizada = configuracaoRepository.save(configuracao);

            log.info("Configuração de notificação atualizada com sucesso para usuária: {}", usuariaId);
            return new ConfiguracaoNotificacaoDTO(configuracaoAtualizada);

        } catch (RegraNegocioException e) {
            log.error("Erro na validação da configuração de notificação: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erro ao salvar configuração de notificação: {}", e.getMessage(), e);
            throw new RegraNegocioException("Não foi possível salvar as configurações de notificações.");
        }
    }

    /**
     * Cria uma configuração de notificação padrão para uma usuária.
     *
     * @param usuaria Usuária para qual será criada a configuração
     * @return Configuração criada e persistida
     */
    @Transactional
    private ConfiguracaoNotificacao criarConfiguracaoPadrao(Usuaria usuaria) {
        log.info("Criando configuração padrão de notificação para usuária: {}", usuaria.getId());

        ConfiguracaoNotificacao configuracao = new ConfiguracaoNotificacao(usuaria);
        ConfiguracaoNotificacao configuracaoCriada = configuracaoRepository.save(configuracao);

        log.info("Configuração padrão criada com sucesso para usuária: {}", usuaria.getId());
        return configuracaoCriada;
    }

    /**
     * Valida a configuração de notificação recebida.
     * - Se tipoAlerta for PERSONALIZADO, verifica se tiposPersonalizados foi preenchido
     * - Valida raio de alcance (validações já feitas via @Min/@Max)
     *
     * @param request Dados a validar
     * @throws RegraNegocioException se alguma validação falhar
     */
    private void validarConfiguracaoNotificacao(AtualizarConfiguracaoNotificacaoRequest request) {
        if (request.tipoAlerta() == null) {
            log.warn("Tipo de alerta é nulo");
            throw new RegraNegocioException("Tipo de alerta é obrigatório.");
        }

        // Validar tipos personalizados quando tipo for PERSONALIZADO
        if (request.tipoAlerta() == TipoAlertaEnum.PERSONALIZADO) {
            if (request.tiposPersonalizados() == null || request.tiposPersonalizados().isEmpty()) {
                log.warn("Tipos personalizados vazios quando tipo é PERSONALIZADO");
                throw new RegraNegocioException("Selecione pelo menos um tipo de alerta personalizado.");
            }

            // Validar se todos os tipos são válidos
            for (TipoRelatoEnum tipo : request.tiposPersonalizados()) {
                try {
                    TipoRelatoEnum.valueOf(tipo.name());
                } catch (IllegalArgumentException e) {
                    log.warn("Tipo de alerta inválido: {}", tipo);
                    throw new RegraNegocioException("Tipo de alerta inválido: " + tipo);
                }
            }
        }

        // Validar raio de alcance
        if (request.raioAlcanceMetros() == null ||
            request.raioAlcanceMetros() < 100 ||
            request.raioAlcanceMetros() > 50000) {
            log.warn("Raio de alcance inválido: {}", request.raioAlcanceMetros());
            throw new RegraNegocioException("Selecione um raio de alcance válido.");
        }

        log.info("Configuração de notificação validada com sucesso");
    }
}
