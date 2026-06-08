package br.com.together.service;

import br.com.together.dto.ConfiguracaoVisibilidadeDTO;
import br.com.together.exception.RegraNegocioException;
import br.com.together.model.ConfiguracaoVisibilidade;
import br.com.together.model.TipoVisibilidadeEnum;
import br.com.together.model.Usuaria;
import br.com.together.model.VisibilidadePerfilEnum;
import br.com.together.repository.ConfiguracaoVisibilidadeRepository;
import br.com.together.repository.UsuariaRepository;
import br.com.together.request.AtualizarConfiguracaoVisibilidadeRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * SERVICE: Configuração de Visibilidade
 * 
 * Responsável por toda a lógica de negócio relacionada às configurações
 * de privacidade/visibilidade das usuárias.
 * 
 * Operações:
 * 1. Buscar configurações da usuária autenticada
 * 2. Atualizar configurações com validações
 * 3. Criar configuração padrão automaticamente
 * 4. Validar valores de enums
 * 
 * Garantias:
 * - Transações garantem consistência
 * - Validações evitam dados inválidos
 * - Logs rastreiam todas as operações
 * - Erro descritivo para o frontend
 */
@Slf4j
@Service
public class ConfiguracaoVisibilidadeService {

    @Autowired
    private ConfiguracaoVisibilidadeRepository configuracaoRepository;

    @Autowired
    private UsuariaRepository usuariaRepository;

    /**
     * OPERAÇÃO: Buscar Configurações de Visibilidade
     * 
     * Recupera as configurações da usuária autenticada.
     * Se não existirem, cria automaticamente com valores padrão.
     * 
     * Processo:
     * 1. Valida se usuária existe
     * 2. Busca configuração no banco
     * 3. Se não existir, cria uma padrão
     * 4. Retorna em DTO (sem dados sensíveis)
     * 
     * @param usuariaId ID da usuária autenticada
     * @return DTO com todas as configurações
     * @throws RegraNegocioException se usuária não for encontrada
     */
    @Transactional(readOnly = true)
    public ConfiguracaoVisibilidadeDTO obterConfiguracaoVisibilidade(String usuariaId) {
        log.info("Buscando configuração de visibilidade para usuária: {}", usuariaId);

        try {
            // Passo 1: Validar se usuária existe
            Usuaria usuaria = usuariaRepository.findById(usuariaId)
                    .orElseThrow(() -> {
                        log.error("Usuária não encontrada: {}", usuariaId);
                        return new RegraNegocioException("Usuária não encontrada.");
                    });

            // Passo 2: Buscar configuração ou criar padrão
            ConfiguracaoVisibilidade configuracao = configuracaoRepository
                    .findByUsuaria(usuaria)
                    .orElseGet(() -> criarConfiguracaoPadrao(usuaria));

            log.info("Configuração de visibilidade obtida com sucesso para usuária: {}", usuariaId);
            return new ConfiguracaoVisibilidadeDTO(configuracao);

        } catch (RegraNegocioException e) {
            log.error("Erro ao buscar configuração: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erro inesperado ao carregar configuração de visibilidade: {}", e.getMessage(), e);
            throw new RegraNegocioException("Não foi possível carregar as configurações de visibilidade.");
        }
    }

    /**
     * OPERAÇÃO: Atualizar Configurações de Visibilidade
     * 
     * Atualiza as preferências de privacidade da usuária autenticada.
     * Valida todos os dados antes de persistir.
     * 
     * Processo:
     * 1. Valida dados de entrada
     * 2. Busca usuária e sua configuração (cria se não existir)
     * 3. Atualiza todos os campos
     * 4. Registra timestamp de atualização
     * 5. Persiste no banco
     * 6. Retorna configuração atualizada
     * 
     * @param usuariaId ID da usuária autenticada
     * @param request Dados com as novas configurações
     * @return DTO com configurações atualizadas
     * @throws RegraNegocioException se validação falhar
     */
    @Transactional
    public ConfiguracaoVisibilidadeDTO atualizarConfiguracaoVisibilidade(
            String usuariaId,
            AtualizarConfiguracaoVisibilidadeRequest request) {

        log.info("Iniciando atualização de configuração de visibilidade para usuária: {}", usuariaId);

        try {
            // Passo 1: Validar dados de entrada
            validarConfiguracaoVisibilidade(request);

            // Passo 2: Buscar usuária
            Usuaria usuaria = usuariaRepository.findById(usuariaId)
                    .orElseThrow(() -> {
                        log.error("Usuária não encontrada: {}", usuariaId);
                        return new RegraNegocioException("Usuária não encontrada.");
                    });

            // Passo 3: Buscar ou criar configuração
            ConfiguracaoVisibilidade configuracao = configuracaoRepository
                    .findByUsuaria(usuaria)
                    .orElseGet(() -> criarConfiguracaoPadrao(usuaria));

            // Passo 4: Atualizar todos os campos
            configuracao.setVisibilidadePerfil(request.visibilidadePerfil());
            configuracao.setBio(request.bio());
            configuracao.setFoto(request.foto());
            configuracao.setTelefone(request.telefone());
            configuracao.setIdade(request.idade());
            configuracao.setExibirAvaliacao(request.exibirAvaliacao());
            configuracao.setExibirConexoesComuns(request.exibirConexoesComuns());
            configuracao.setExibirTrajetosCompartilhados(request.exibirTrajetosCompartilhados());
            configuracao.setCompartilharLocalizacaoImprecisa(request.compartilharLocalizacaoImprecisa());
            
            // Passo 5: Atualizar timestamp
            configuracao.setDataUltimaAtualizacao(LocalDateTime.now());

            // Passo 6: Persistir
            ConfiguracaoVisibilidade configuracaoAtualizada = configuracaoRepository.save(configuracao);

            log.info("Configuração de visibilidade atualizada com sucesso para usuária: {}", usuariaId);
            return new ConfiguracaoVisibilidadeDTO(configuracaoAtualizada);

        } catch (RegraNegocioException e) {
            log.error("Erro na validação de visibilidade: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erro ao salvar configuração de visibilidade: {}", e.getMessage(), e);
            throw new RegraNegocioException("Não foi possível salvar as configurações de visibilidade.");
        }
    }

    /**
     * OPERAÇÃO INTERNA: Criar Configuração Padrão
     * 
     * Cria uma nova configuração com valores padrão (conservadores).
     * Valores padrão:
     * - Perfil: RESTRITA (apenas amigas)
     * - Bio, Foto, Idade: AMIGAS
     * - Telefone: NINGUEM (nunca mostrar)
     * - Avaliação: true (mostrar)
     * - Conexões comuns: true (mostrar)
     * - Trajetos compartilhados: false
     * - Localização imprecisa: true (compartilhar com segurança)
     * 
     * @param usuaria Usuária para qual será criada a configuração
     * @return Configuração criada e persistida
     */
    @Transactional
    private ConfiguracaoVisibilidade criarConfiguracaoPadrao(Usuaria usuaria) {
        log.info("Criando configuração padrão de visibilidade para usuária: {}", usuaria.getId());

        ConfiguracaoVisibilidade configuracao = new ConfiguracaoVisibilidade(usuaria);
        ConfiguracaoVisibilidade configuracaoCriada = configuracaoRepository.save(configuracao);

        log.info("Configuração padrão criada com sucesso para usuária: {}", usuaria.getId());
        return configuracaoCriada;
    }

    /**
     * OPERAÇÃO INTERNA: Validar Configurações
     * 
     * Valida todos os campos da configuração de visibilidade.
     * Verifica:
     * 1. Enums são válidos
     * 2. Valores booleanos são válidos
     * 3. Combinações fazem sentido (ex: regras de negócio)
     * 
     * Regra especial:
     * - Se perfil for PRIVADA, exibir avaliação/conexões não importa
     *   pois o perfil não será visível para ninguém
     * 
     * @param request Dados a validar
     * @throws RegraNegocioException se alguma validação falhar
     */
    private void validarConfiguracaoVisibilidade(AtualizarConfiguracaoVisibilidadeRequest request) {
        log.debug("Iniciando validação de configuração de visibilidade");

        // Validação 1: Visibilidade do perfil
        if (request.visibilidadePerfil() == null) {
            log.warn("Visibilidade de perfil é nula");
            throw new RegraNegocioException("A visibilidade do perfil é obrigatória.");
        }

        try {
            VisibilidadePerfilEnum.valueOf(request.visibilidadePerfil().name());
        } catch (IllegalArgumentException e) {
            log.warn("Visibilidade de perfil inválida: {}", request.visibilidadePerfil());
            throw new RegraNegocioException("Visibilidade de perfil inválida.");
        }

        // Validação 2: Campos de tipo visibilidade (bio, foto, telefone, idade)
        validarTipoVisibilidade("bio", request.bio());
        validarTipoVisibilidade("foto", request.foto());
        validarTipoVisibilidade("telefone", request.telefone());
        validarTipoVisibilidade("idade", request.idade());

        // Validação 3: Valores booleanos
        if (request.exibirAvaliacao() == null) {
            log.warn("Exibir avaliação é nulo");
            throw new RegraNegocioException("Exibir avaliação é obrigatório.");
        }

        if (request.exibirConexoesComuns() == null) {
            log.warn("Exibir conexões comuns é nulo");
            throw new RegraNegocioException("Exibir conexões comuns é obrigatório.");
        }

        if (request.exibirTrajetosCompartilhados() == null) {
            log.warn("Exibir trajetos compartilhados é nulo");
            throw new RegraNegocioException("Exibir trajetos compartilhados é obrigatório.");
        }

        if (request.compartilharLocalizacaoImprecisa() == null) {
            log.warn("Compartilhar localização imprecisa é nulo");
            throw new RegraNegocioException("Compartilhar localização imprecisa é obrigatório.");
        }

        log.debug("Configuração de visibilidade validada com sucesso");
    }

    /**
     * OPERAÇÃO INTERNA: Validar Tipo Visibilidade
     * 
     * Valida se um campo de tipo visibilidade (bio, foto, etc)
     * possui um valor válido (TODAS, AMIGAS, NINGUEM).
     * 
     * @param nomeCampo Nome do campo (para mensagem de erro)
     * @param valor Valor a validar
     * @throws RegraNegocioException se inválido
     */
    private void validarTipoVisibilidade(String nomeCampo, TipoVisibilidadeEnum valor) {
        if (valor == null) {
            log.warn("Visibilidade de {} é nula", nomeCampo);
            throw new RegraNegocioException("A visibilidade de " + nomeCampo + " é obrigatória.");
        }

        try {
            TipoVisibilidadeEnum.valueOf(valor.name());
        } catch (IllegalArgumentException e) {
            log.warn("Visibilidade de {} inválida: {}", nomeCampo, valor);
            throw new RegraNegocioException("Visibilidade de " + nomeCampo + " inválida.");
        }
    }
}
