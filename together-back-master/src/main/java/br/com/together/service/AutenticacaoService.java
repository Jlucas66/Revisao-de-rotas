package br.com.together.service;

import br.com.together.dto.*;
import br.com.together.exception.*;
import br.com.together.model.*;
import br.com.together.repository.*;
import br.com.together.request.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.*;
import java.util.*;

@Service
public class AutenticacaoService {

    private static final ZoneId FUSO_BRASILIA = ZoneId.of("America/Sao_Paulo");

    private static final Logger logger = LoggerFactory.getLogger(AutenticacaoService.class);

    @Autowired
    private UsuariaRepository usuariaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenLoginService tokenLoginService;

    @Autowired
    private TokenConfirmacaoService tokenConfirmacaoService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ImgBBService imgBBService;

    @Autowired
    private CadastroPendenteRepository cadastroPendenteRepository;

    private void validarCadastro(UsuariaCadastroRequest request) {
        if (usuariaRepository.existsUsuariaByCpf(request.getCpf())) {
            logger.warn("Cadastro bloqueado: CPF já cadastrado | email={}", request.getEmail());
            throw new RegraNegocioException("Já existe uma mulher cadastrada com esse CPF.");
        }
        if (usuariaRepository.existsUsuariaByEmail(request.getEmail())) {
            logger.warn("Cadastro bloqueado: email já cadastrado | email={}", request.getEmail());
            throw new RegraNegocioException("Já existe uma mulher cadastrada com esse email.");
        }
        if (usuariaRepository.existsUsuariaByTelefone(request.getTelefone())) {
            logger.warn("Cadastro bloqueado: telefone já cadastrado | telefone={}", request.getTelefone());
            throw new RegraNegocioException("Já existe uma mulher cadastrada com esse telefone.");
        }
        if (Boolean.FALSE.equals(request.getIsMulher())) {
            logger.warn("Cadastro bloqueado: isMulher=false | email={}", request.getEmail());
            throw new RegraNegocioException("O cadastro só é permitido para mulheres.");
        }
        if (request.getSenha().length() < 8) {
            logger.warn("Cadastro bloqueado: senha muito curta | email={}", request.getEmail());
            throw new RegraNegocioException("A senha deve ter pelo menos 8 caracteres.");
        }
    }

    private String processarFoto(MultipartFile foto) {
        if (foto == null || foto.isEmpty()) {
            return null;
        }

        try {
            return imgBBService.uploadImagem(foto);
        } catch (Exception e) {
            throw new RegraNegocioException("Erro ao fazer upload da imagem");
        }
    }

    private Usuaria criarUsuaria(UsuariaCadastroRequest request, String urlFoto) {
        return new Usuaria(
                request.getNome(),
                request.getCpf(),
                request.getEmail(),
                passwordEncoder.encode(request.getSenha()),
                request.getTelefone(),
                request.getBio(),
                urlFoto,
                request.getIsMulher(),
                request.getDataNascimento()
        );
    }

    @Transactional
    public void cadastrarMulherSemConfEmail(UsuariaCadastroRequest cadastroRequest) {
        logger.info("Tentativa de cadastro direto (sem confirmação / validação de email.");
        validarCadastro(cadastroRequest);
        String urlFoto = processarFoto(cadastroRequest.getFotoPerfil());
        Usuaria usuaria = criarUsuaria(cadastroRequest, urlFoto);

        usuaria.setStatusConta(StatusConta.ATIVA);
        usuariaRepository.save(usuaria);
    }

    @Transactional
    public void cadastrarMulher(UsuariaCadastroRequest request) {
        logger.info("Tentativa de cadastro iniciada | email={}", request.getEmail());

        validarCadastro(request);

        cadastroPendenteRepository.deleteByEmail(request.getEmail());
        cadastroPendenteRepository.deleteByCpf(request.getCpf());

        String urlFoto = processarFoto(request.getFotoPerfil());

        LocalDateTime agora = LocalDateTime.now(FUSO_BRASILIA);
        String codigo = String.format("%05d", new Random().nextInt(100000));

        CadastroPendente pendente = new CadastroPendente();
        pendente.setNome(request.getNome());
        pendente.setCpf(request.getCpf());
        pendente.setEmail(request.getEmail());
        pendente.setSenhaHash(passwordEncoder.encode(request.getSenha()));
        pendente.setTelefone(request.getTelefone());
        pendente.setBio(request.getBio());
        pendente.setFotoPerfil(urlFoto);
        pendente.setIsMulher(request.getIsMulher());
        pendente.setDataNascimento(request.getDataNascimento());
        pendente.setCodigoVerificacao(codigo);
        pendente.setCriadoEm(agora);
        pendente.setExpiracao(agora.plusMinutes(10));

        cadastroPendenteRepository.save(pendente);
        emailService.enviarEmailConfirmacao(request.getNome(), request.getEmail(), codigo);

        logger.info("Cadastro pendente criado e código enviado | email={}", request.getEmail());
    }

    @Transactional
    public void confirmarCadastro(String email, String codigo) {
        logger.info("Tentativa de verificação de código | email={}", email);

        CadastroPendente pendente = cadastroPendenteRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warn("Verificação falhou: nenhum cadastro pendente | email={}", email);
                    return new RegraNegocioException("Nenhum cadastro pendente encontrado para esse email.");
                });

        if (LocalDateTime.now(FUSO_BRASILIA).isAfter(pendente.getExpiracao())) {
            String novoCodigo = String.format("%05d", new Random().nextInt(100000));
            LocalDateTime agora = LocalDateTime.now(FUSO_BRASILIA);

            pendente.setCodigoVerificacao(novoCodigo);
            pendente.setCriadoEm(agora);
            pendente.setExpiracao(agora.plusMinutes(10));

            cadastroPendenteRepository.save(pendente);
            emailService.enviarEmailConfirmacao(pendente.getNome(), pendente.getEmail(), novoCodigo);

            logger.warn("Código expirado, novo código gerado e enviado | email={}", email);
            throw new RegraNegocioException("Código expirado. Um novo código foi enviado para o seu email.");
        }

        if (!pendente.getCodigoVerificacao().equals(codigo)) {
            logger.warn("Código inválido informado | email={}", email);
            throw new RegraNegocioException("Código inválido.");
        }

        Usuaria usuaria = new Usuaria(
                pendente.getNome(),
                pendente.getCpf(),
                pendente.getEmail(),
                pendente.getSenhaHash(),
                pendente.getTelefone(),
                pendente.getBio(),
                pendente.getFotoPerfil(),
                pendente.getIsMulher(),
                pendente.getDataNascimento()
        );
        usuaria.setStatusConta(StatusConta.ATIVA);

        usuariaRepository.save(usuaria);
        cadastroPendenteRepository.delete(pendente);

        logger.info("Cadastro confirmado com sucesso | email={}", email);
    }

    @Transactional
    public void reenviarCodigo(String email) {
        logger.info("Solicitação de reenvio de código | email={}", email);

        CadastroPendente pendente = cadastroPendenteRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warn("Reenvio falhou: nenhum cadastro pendente | email={}", email);
                    return new RegraNegocioException("Nenhum cadastro pendente para esse email.");
                });

        LocalDateTime agora = LocalDateTime.now(FUSO_BRASILIA);

        if (pendente.getCriadoEm().plusMinutes(2).isAfter(agora)) {
            long segundosRestantes = java.time.Duration.between(agora, pendente.getCriadoEm().plusMinutes(2)).getSeconds();
            logger.warn("Reenvio bloqueado por cooldown | email={} | segundosRestantes={}", email, segundosRestantes);
            throw new RegraNegocioException(
                    "Aguarde " + segundosRestantes + " segundo(s) antes de solicitar um novo código."
            );
        }

        String novoCodigo = String.format("%05d", new Random().nextInt(100000));
        pendente.setCodigoVerificacao(novoCodigo);
        pendente.setCriadoEm(agora);
        pendente.setExpiracao(agora.plusMinutes(10));

        cadastroPendenteRepository.save(pendente);
        emailService.enviarEmailConfirmacao(pendente.getNome(), pendente.getEmail(), novoCodigo);

        logger.info("Código reenviado com sucesso | email={}", email);
    }

    @Transactional
    public LoginRespostaDTO logarMulher(UsuariaLoginRequest loginRequest) {
        if (loginRequest.getLogin() == null || loginRequest.getSenha() == null) {
            logger.warn("Tentativa de login com campos nulos");
            throw new RegraNegocioException("Login e senha são obrigatórios.");
        }

        String identificador = loginRequest.getLogin().trim();
        logger.info("Tentativa de login iniciada");

        Optional<Usuaria> mulherOptional = usuariaRepository.findByEmail(identificador);

        if (mulherOptional.isEmpty()) {
            mulherOptional = usuariaRepository.findByCpf(identificador);
        }

        if (mulherOptional.isEmpty()) {
            mulherOptional = usuariaRepository.findByTelefone(identificador);
        }

        Usuaria usuaria = mulherOptional.orElseThrow(() -> {
            logger.warn("Login falhou: usuária não encontrada.");
            return new RegraNegocioException("Login ou senha inválidos.");
        });

        if (!usuaria.isEnabled()) {
            logger.warn("Login falhou: conta não ativa | usuariaId={}", usuaria.getId());
            throw new RegraNegocioException("Conta não ativada. Confirme ou solicite o reenvio do email de confirmação.");
        }

        if (!passwordEncoder.matches(loginRequest.getSenha(), usuaria.getSenhaHash())) {
            logger.warn("Login falhou: senha incorreta | usuariaId={}", usuaria.getId());
            throw new RegraNegocioException("Senha incorreta.");
        }

        String token = tokenLoginService.gerarToken(usuaria);
        logger.info("Login realizado com sucesso | usuariaId={}", usuaria.getId());
        return new LoginRespostaDTO(token, new UsuariaDTO(usuaria));
    }

    @Transactional
    public void solicitarRecuperacaoSenha(String email) {
        try {
            Usuaria usuaria = usuariaRepository.findByEmail(email)
                    .orElseThrow(() -> new RegraNegocioException("Email não encontrado"));

            String codigo = tokenConfirmacaoService.gerarCodigoRecuperacao(usuaria);
            emailService.enviarEmailRecuperacaoSenha(usuaria.getNome(), usuaria.getEmail(), codigo);
            logger.info("Solicitação de recuperação de senha realizada para o usuário ID: {}", usuaria.getId());
        } catch (RegraNegocioException e) {
            if (e.getMessage().equals("Email não encontrado")) {
                logger.warn("Tentativa de recuperação de senha com email não cadastrado");
                return;
            }
            logger.error("Erro ao solicitar recuperação de senha: {}", e.getMessage());
            throw e;
        }
    }

    public void validarCodigoRecuperacao(ValidarCodigoRequest validarCodigoRequest) {
        try {
            tokenConfirmacaoService.buscarEValidarToken(
                    validarCodigoRequest.getCodigo(),
                    validarCodigoRequest.getEmail(),
                    TipoToken.RECUPERACAO_SENHA);
            logger.info("Código de recuperação validado com sucesso");
        } catch (RegraNegocioException e) {
            if (e.getMessage().contains("não pertence") || e.getMessage().contains("não encontrado")) {
                logger.warn("Tentativa de validação com código inválido");
                throw new RegraNegocioException("Código inválido. Verifique e tente novamente.");
            }
            if (e.getMessage().contains("expirou")) {
                logger.warn("Tentativa de validação com código expirado");
                throw new RegraNegocioException("Código inválido. Verifique e tente novamente.");
            }
            throw e;
        }
    }

    @Transactional
    public void redefinirSenha(RedefinirSenhaRequest redefinirSenhaRequest) {
        try {
            TokenConfirmacao t = tokenConfirmacaoService.buscarEValidarToken(
                    redefinirSenhaRequest.getCodigo(),
                    redefinirSenhaRequest.getEmail(),
                    TipoToken.RECUPERACAO_SENHA);

            Usuaria usuaria = t.getUsuaria();
            usuaria.setSenhaHash(passwordEncoder.encode(redefinirSenhaRequest.getNovaSenha()));
            // usuaria.setModificacaoConta(LocalDateTime.now()); não estamos usando pois já usa automaticamente na própria classe e para evitar conflitos de horários.

            usuariaRepository.save(usuaria);
            tokenConfirmacaoService.deletar(t);
            logger.info("Senha redefinida com sucesso para o usuário ID: {}", usuaria.getId());
        } catch (RegraNegocioException e) {
            if (e.getMessage().contains("não pertence") || e.getMessage().contains("não encontrado")) {
                logger.warn("Tentativa de redefinir senha com código inválido");
                throw new RegraNegocioException("Código inválido. Verifique e tente novamente.");
            }
            if (e.getMessage().contains("expirou")) {
                logger.warn("Tentativa de redefinir senha com código expirado");
                throw new RegraNegocioException("Código inválido. Verifique e tente novamente.");
            }
            logger.error("Erro ao redefinir senha: {}", e.getMessage());
            throw e;
        }
    }

    public boolean cpfJaCadastrado(String cpf) {
        return usuariaRepository.existsUsuariaByCpf(cpf);
    }

    public boolean emailJaCadastrado(String email) {
        return usuariaRepository.existsUsuariaByEmail(email);
    }
}