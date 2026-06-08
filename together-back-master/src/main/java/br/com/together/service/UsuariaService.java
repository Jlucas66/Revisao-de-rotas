package br.com.together.service;

import br.com.together.dto.*;
import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class UsuariaService {

    private static final Logger logger = LoggerFactory.getLogger(UsuariaService.class);
    private static final ZoneId FUSO_BRASILIA = ZoneId.of("America/Sao_Paulo");

    @Autowired
    private UsuariaRepository usuariaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RelatoRepository relatoRepository;

    @Autowired
    private LogoutService logoutService;

    @Autowired
    private TokenConfirmacaoRepository tokenConfirmacaoRepository;

    @Autowired
    private ImgBBService imgBBService;

    public ResponseEntity<UsuariaDTO> retornarMulher(String id) {
        return usuariaRepository.findById(id)
                .filter(mulher -> mulher.getStatusConta() != StatusConta.EXCLUIDA)
                .map(mulher -> ResponseEntity.ok(new UsuariaDTO(mulher)))
                .orElse(ResponseEntity.notFound().build());
    }

    public PaginacaoDTO<UsuariaDTO> listarMulheres(
            String nomeFiltro,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Usuaria> paginaEntidades;

        if (nomeFiltro != null && !nomeFiltro.isBlank()) {
            paginaEntidades = usuariaRepository
                    .findByNomeContainingIgnoreCaseAndStatusContaNot(nomeFiltro, StatusConta.EXCLUIDA, pageable);
        } else {
            paginaEntidades = usuariaRepository.findByStatusContaNot(StatusConta.EXCLUIDA, pageable);
        }

        Page<UsuariaDTO> paginaDTO = paginaEntidades.map(UsuariaDTO::new);

        return new PaginacaoDTO<>(
                paginaDTO.getContent(),
                paginaDTO.getNumber(),
                paginaDTO.getTotalPages(),
                paginaDTO.getTotalElements(),
                paginaDTO.getSize(),
                paginaDTO.isLast()
        );
    }

    @Transactional
    public MensagemRespostaDTO atualizarFotoPerfil(String usuariaId, MultipartFile foto) {
        Usuaria usuaria = usuariaRepository.findById(usuariaId)
                .orElseThrow(() -> new RegraNegocioException("Usuária não encontrada."));

        if (foto == null || foto.isEmpty()) {
            throw new RegraNegocioException("Nenhuma foto enviada.");
        }

        String urlAntiga = usuaria.getFotoPerfil();
        if (urlAntiga != null && !urlAntiga.isBlank()) {
            try {
                imgBBService.deletarImagemPorUrl(urlAntiga);
            } catch (Exception e) {
                logger.warn("Não foi possível deletar a foto antiga do ImgBB | url={}", urlAntiga);
            }
        }

        try {
            String novaUrl = imgBBService.uploadImagem(foto);
            usuaria.setFotoPerfil(novaUrl);
            usuariaRepository.save(usuaria);
            logger.info("Foto de perfil atualizada | usuariaId={}", usuariaId);
            return new MensagemRespostaDTO("Foto de perfil atualizada com sucesso.");
        } catch (Exception e) {
            throw new RegraNegocioException("Erro ao fazer upload da imagem.");
        }
    }

    @Transactional
    public void excluirConta(ExcluirContaRequest request, String token) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Usuaria)) {
            throw new RegraNegocioException("Autenticação inválida");
        }

        Usuaria usuariaAutenticada = (Usuaria) authentication.getPrincipal();

        if (!passwordEncoder.matches(request.getSenha(), usuariaAutenticada.getPassword())) {
            log.warn("Tentativa de exclusão com senha incorreta | usuariaId={}", usuariaAutenticada.getId());
            throw new RegraNegocioException("Senha incorreta. Tente novamente");
        }

        try {
            log.info("Iniciando exclusão de conta | usuariaId={}", usuariaAutenticada.getId());

            tokenConfirmacaoRepository.deleteByUsuaria(usuariaAutenticada);
            log.info("Tokens de confirmação deletados | usuariaId={}", usuariaAutenticada.getId());

            int relatosAnonimizados = anonimizarRelatosUsuaria(usuariaAutenticada);
            if (relatosAnonimizados > 0) {
                log.info("Relatos anonimizados: {} | usuariaId={}", relatosAnonimizados, usuariaAutenticada.getId());
            }

            String emailAnonimizado = gerarEmailAnonimizado();
            String senhaAnonimizada = passwordEncoder.encode(UUID.randomUUID().toString());

            usuariaRepository.anonimizarDadosUsuaria(
                    usuariaAutenticada.getId(),
                    emailAnonimizado,
                    senhaAnonimizada,
                    StatusConta.EXCLUIDA,
                    LocalDate.of(2001, 1, 1)
            );
            log.info("Dados pessoais anonimizados | usuariaId={}", usuariaAutenticada.getId());

            if (request.getMotivo() != null && !request.getMotivo().isBlank()) {
                log.info("Motivo de exclusão registrado | usuariaId={}", usuariaAutenticada.getId());
            }

            logoutService.realizarLogout(token);

            log.info("Exclusão de conta concluída com sucesso | usuariaId={}", usuariaAutenticada.getId());

        } catch (RegraNegocioException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro interno ao excluir conta | usuariaId={}", usuariaAutenticada.getId(), e);
            throw new RegraNegocioException("Não foi possível excluir a conta. Tente novamente");
        }
    }

    private int anonimizarRelatosUsuaria(Usuaria usuaria) {
        return relatoRepository.anonimizarDescricoesPorUsuaria(usuaria);
    }

    private String gerarEmailAnonimizado() {
        return UUID.randomUUID().toString() + "-excluida@together.com.br";
    }

    public ResponseEntity<String> visualizarUsuaria(String id) {
        return usuariaRepository.findById(id)
                .filter(u -> u.getStatusConta() != StatusConta.EXCLUIDA)
                .map(u -> {
                    String html = """
                    <!DOCTYPE html>
                    <html lang="pt-br">
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>Perfil de %s</title>
                        <style>
                            @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600&display=swap');

                            * {
                                box-sizing: border-box;
                                margin: 0;
                                padding: 0;
                            }

                            body {
                                font-family: 'Poppins', sans-serif;
                                background-color: #f4f3f8;
                                display: flex;
                                justify-content: center;
                                align-items: center;
                                min-height: 100vh;
                                padding: 20px;
                            }

                            .profile-card {
                                background: #ffffff;
                                width: 100%%;
                                max-width: 400px;
                                border-radius: 24px;
                                overflow: hidden;
                                box-shadow: 0 15px 35px rgba(69, 4, 127, 0.1);
                                text-align: center;
                                position: relative;
                            }

                            .cover-photo {
                                height: 130px;
                                background: linear-gradient(135deg, #45047f, #ff0d84);
                            }

                            .profile-image {
                                width: 110px;
                                height: 110px;
                                border-radius: 50%%;
                                border: 4px solid #ffffff;
                                object-fit: cover;
                                background-color: #fff;
                                position: absolute;
                                top: 75px;
                                left: 50%%;
                                transform: translateX(-50%%);
                                box-shadow: 0 5px 15px rgba(0,0,0,0.15);
                            }

                            .profile-info {
                                margin-top: 65px;
                                padding: 0 25px 25px;
                            }

                            .profile-info h2 {
                                color: #2d3748;
                                font-size: 22px;
                                font-weight: 600;
                                margin-bottom: 2px;
                            }

                            .profile-info p.email {
                                color: #718096;
                                font-size: 14px;
                                margin-bottom: 12px;
                            }

                            .badge {
                                display: inline-block;
                                background: #e9d8fd;
                                color: #45047f;
                                padding: 5px 15px;
                                border-radius: 20px;
                                font-size: 12px;
                                font-weight: 600;
                                margin-bottom: 20px;
                            }

                            .bio-section {
                                background: #f8f9fa;
                                padding: 15px;
                                border-radius: 12px;
                                font-size: 14px;
                                color: #4a5568;
                                line-height: 1.5;
                                margin-bottom: 20px;
                                text-align: left;
                                border-left: 4px solid #ff0d84;
                            }

                            .contact-info {
                                color: #4a5568;
                                font-size: 14px;
                                margin-bottom: 25px;
                                background: #f8f9fa;
                                padding: 12px;
                                border-radius: 12px;
                                font-weight: 600;
                            }

                            .stats-container {
                                display: grid;
                                grid-template-columns: repeat(3, 1fr);
                                gap: 10px;
                                border-top: 1px solid #edf2f7;
                                padding-top: 20px;
                            }

                            .stat-box {
                                text-align: center;
                            }

                            .stat-box h3 {
                                color: #2d3748;
                                font-size: 20px;
                                font-weight: 600;
                                margin-bottom: 2px;
                            }

                            .stat-box p {
                                color: #a0aec0;
                                font-size: 11px;
                                text-transform: uppercase;
                                letter-spacing: 0.5px;
                                font-weight: 600;
                            }
                            
                            .star-color {
                                color: #ecc94b;
                            }
                        </style>
                    </head>
                    <body>
                        <div class="profile-card">
                            <div class="cover-photo"></div>
                            <img src="%s" alt="Foto de Perfil" class="profile-image">
                            
                            <div class="profile-info">
                                <h2>%s</h2>
                                <p class="email">%s</p>
                                <span class="badge">Status: %s</span>
                                
                                <div class="bio-section">
                                    <strong>Sobre mim:</strong><br>
                                    %s
                                </div>

                                <div class="contact-info">
                                    📱 %s
                                </div>

                                <div class="stats-container">
                                    <div class="stat-box">
                                        <h3>%.1f <span class="star-color">★</span></h3>
                                        <p>Avaliação</p>
                                    </div>
                                    <div class="stat-box">
                                        <h3>%d</h3>
                                        <p>Viagens</p>
                                    </div>
                                    <div class="stat-box">
                                        <h3>%d</h3>
                                        <p>Avaliações</p>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </body>
                    </html>
                    """.formatted(
                            u.getNome(),
                            u.getFotoPerfil() != null ? u.getFotoPerfil() : "https://via.placeholder.com/150",
                            u.getNome(),
                            u.getEmail(),
                            u.getStatusConta() != null ? u.getStatusConta().name() : "DESCONHECIDO",
                            u.getBio() != null && !u.getBio().isBlank() ? u.getBio() : "Sem biografia cadastrada.",
                            u.getTelefone(),
                            u.getEstrelas() == null ? 0.0 : u.getEstrelas(),
                            u.getQuantidadeViagens() == null ? 0 : u.getQuantidadeViagens(),
                            u.getQuantidadeAvaliacoes() == null ? 0 : u.getQuantidadeAvaliacoes()
                    );

                    return ResponseEntity.ok(html);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * VALIDAÇÃO - Atualizar Perfil
     *
     * Valida os dados antes da atualização:
     * - Verifica se pelo menos um campo foi informado
     * - Valida comprimento e formato dos campos
     *
     * @param request Os dados a atualizar
     * @throws RegraNegocioException se dados inválidos
     */
    private void validarDadosAtualizarPerfil(AtualizarPerfilRequest request) {
        // Verifica se todos os campos estão vazios
        boolean todosVazios = (request.getNome() == null || request.getNome().isBlank()) &&
                (request.getBio() == null || request.getBio().isBlank()) &&
                (request.getTelefone() == null || request.getTelefone().isBlank()) &&
                (request.getFotoUrl() == null || request.getFotoUrl().isBlank());

        if (todosVazios) {
            throw new RegraNegocioException("Dados inválidos. Verifique os campos informados.");
        }

        // Valida nome se foi informado
        if (request.getNome() != null && !request.getNome().isBlank()) {
            if (request.getNome().length() < 3) {
                throw new RegraNegocioException("Dados inválidos. O nome deve ter pelo menos 3 caracteres.");
            }
            if (request.getNome().length() > 100) {
                throw new RegraNegocioException("Dados inválidos. O nome não pode exceder 100 caracteres.");
            }
        }

        // Valida telefone se foi informado
        if (request.getTelefone() != null && !request.getTelefone().isBlank()) {
            if (request.getTelefone().length() > 20) {
                throw new RegraNegocioException("Dados inválidos. O telefone não pode exceder 20 caracteres.");
            }
        }

        // Valida bio se foi informado
        if (request.getBio() != null && !request.getBio().isBlank()) {
            if (request.getBio().length() > 500) {
                throw new RegraNegocioException("Dados inválidos. A bio não pode exceder 500 caracteres.");
            }
        }
    }

    /**
     * MÉTODO PRINCIPAL - Atualizar Perfil
     *
     * Busca a usuária pelo ID, valida os dados e atualiza apenas os campos informados.
     * A atualização é transacional - ou tudo é salvo ou nada é salvo.
     *
     * Fluxo:
     * 1. Busca usuária no banco
     * 2. Valida dados de entrada
     * 3. Atualiza campos não vazios
     * 4. Salva no banco (automático ao fim da transação)
     * 5. Registra em log
     *
     * @param usuariaId ID da usuária autenticada
     * @param request Dados a atualizar
     * @return Mensagem de sucesso
     * @throws RegraNegocioException se usuária não existe ou dados inválidos
     */
    @Transactional
    public MensagemRespostaDTO atualizarPerfil(String usuariaId, AtualizarPerfilRequest request) {
        // 1. Busca a usuária no banco por ID
        Usuaria usuaria = usuariaRepository.findById(usuariaId)
                .orElseThrow(() -> {
                    logger.warn("Tentativa de atualizar perfil de usuária inexistente: {}", usuariaId);
                    return new RegraNegocioException("Usuária não encontrada.");
                });

        // 2. Valida os dados de entrada
        validarDadosAtualizarPerfil(request);

        // 3. Atualiza apenas os campos que foram informados (não vazios)
        if (request.getNome() != null && !request.getNome().isBlank()) {
            usuaria.setNome(request.getNome());
            logger.debug("Nome atualizado para: {}", request.getNome());
        }

        if (request.getBio() != null && !request.getBio().isBlank()) {
            usuaria.setBio(request.getBio());
            logger.debug("Bio atualizada");
        }

        if (request.getTelefone() != null && !request.getTelefone().isBlank()) {
            if (usuariaRepository.existsUsuariaByTelefone(request.getTelefone())) {
                logger.warn("Cadastro bloqueado: telefone já cadastrado | telefone={}", request.getTelefone());
                throw new RegraNegocioException("Já existe uma mulher cadastrada com esse telefone.");
            }
            usuaria.setTelefone(request.getTelefone());
            logger.debug("Telefone atualizado para: {}", request.getTelefone());
        }

        if (request.getFotoUrl() != null && !request.getFotoUrl().isBlank()) {
            usuaria.setFotoPerfil(request.getFotoUrl());
            logger.debug("Foto de perfil atualizada");
        }

        // 4. Salva no banco (automático ao fim da transação @Transactional)
        usuariaRepository.save(usuaria);

        // 5. Log de sucesso
        logger.info("Perfil da usuária {} atualizado com sucesso", usuariaId);

        return new MensagemRespostaDTO("Perfil atualizado com sucesso");
    }

    /**
     * VALIDAÇÃO - Alterar Senha
     *
     * Valida os dados antes da alteração:
     * - Nova senha tem no mínimo 8 caracteres
     * - Confirmação de senha é idêntica à nova senha
     *
     * @param request Os dados da nova senha
     * @throws RegraNegocioException se dados inválidos
     */
    private void validarDadosAlterarSenha(AlterarSenhaRequest request) {
        // Verifica se campos obrigatórios foram informados
        if (request.getSenhaAtual() == null || request.getSenhaAtual().isBlank() ||
                request.getNovaSenha() == null || request.getNovaSenha().isBlank() ||
                request.getConfirmacaoSenha() == null || request.getConfirmacaoSenha().isBlank()) {
            throw new RegraNegocioException("Dados inválidos. Verifique os campos informados.");
        }

        // Verifica se nova senha tem no mínimo 8 caracteres
        if (request.getNovaSenha().length() < 8) {
            throw new RegraNegocioException("A nova senha deve ter pelo menos 8 caracteres.");
        }

        // Verifica se nova senha e confirmação são idênticas
        if (!request.getNovaSenha().equals(request.getConfirmacaoSenha())) {
            throw new RegraNegocioException("Novas senhas diferentes entre si. Informe novamente as senhas.");
        }
    }

    /**
     * MÉTODO PRINCIPAL - Alterar Senha
     *
     * Busca a usuária, valida a senha atual e altera para a nova (criptografada).
     * A alteração é transacional e segura.
     *
     * Fluxo:
     * 1. Busca usuária no banco
     * 2. Valida dados de entrada
     * 3. Verifica se senha atual está correta (usando BCrypt)
     * 4. Criptografa a nova senha com BCrypt
     * 5. Atualiza no banco
     * 6. Registra em log
     *
     * @param usuariaId ID da usuária autenticada
     * @param request Dados com senhas
     * @return Mensagem de sucesso
     * @throws RegraNegocioException se usuária não existe, dados inválidos ou senha atual incorreta
     */
    @Transactional
    public MensagemRespostaDTO alterarSenha(String usuariaId, AlterarSenhaRequest request) {
        // 1. Busca a usuária no banco
        Usuaria usuaria = usuariaRepository.findById(usuariaId)
                .orElseThrow(() -> {
                    logger.warn("Tentativa de alterar senha de usuária inexistente: {}", usuariaId);
                    return new RegraNegocioException("Usuária não encontrada.");
                });

        // 2. Valida os dados de entrada
        validarDadosAlterarSenha(request);

        // 3. Verifica se a senha atual está correta
        // passwordEncoder.matches() compara a senha em texto plano com o hash armazenado
        if (!passwordEncoder.matches(request.getSenhaAtual(), usuaria.getSenhaHash())) {
            logger.warn("Tentativa de alterar senha com senha atual incorreta da usuária: {}", usuariaId);
            throw new RegraNegocioException("Senha atual incorreta.");
        }

        // 4. Criptografa a nova senha usando BCrypt
        String novaSenhaHash = passwordEncoder.encode(request.getNovaSenha());
        usuaria.setSenhaHash(novaSenhaHash);

        // 5. Salva no banco (automático ao fim da transação)
        usuariaRepository.save(usuaria);

        // 6. Log de sucesso (sem expor dados sensíveis)
        logger.info("Senha da usuária {} alterada com sucesso", usuariaId);

        return new MensagemRespostaDTO("Senha alterada com sucesso");
    }
}
