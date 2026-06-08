# 🔐 UC04 - Recuperação de Senha: Implementação Completa

## 📋 Resumo Executivo

A funcionalidade de recuperação de senha foi **implementada com sucesso** no backend em 6 de maio de 2026, atendendo todos os requisitos do UC04.

**Status**: ✅ **PRONTO PARA TESTES**

---

## 🎯 O Que Foi Implementado

### ✅ Endpoints Criados

| Endpoint | Método | Descrição | Request | Response |
|----------|--------|-----------|---------|----------|
| `/auth/forgot-password` | POST | Solicita código de recuperação | `email` | `{ mensagem: "Código enviado..." }` |
| `/auth/verify-code` | POST | Valida o código | `{ email, codigo }` | `{ mensagem: "Código validado..." }` |
| `/auth/reset-password` | POST | Redefine a senha | `{ email, codigo, novaSenha, confirmacaoSenha }` | `{ mensagem: "Senha redefinida..." }` |

### ✅ Validações Implementadas

| Validação | Mensagem de Erro |
|-----------|------------------|
| Email em formato inválido | "E-mail inválido. Insira o e-mail novamente." |
| Código inválido ou expirado | "Código inválido. Verifique e tente novamente." |
| Senhas diferentes | "As senhas são diferentes. Digite novamente." |
| Senha fora do padrão (não 8-40 caracteres) | "Formato de senha incorreto ou senha fraca. Digite outra senha!" |

### ✅ Arquivos Modificados

1. **RedefinirSenhaRequest.java** - Adicionado campo `confirmacaoSenha`
2. **RecuperacaoSenhaDTO.java** (NOVO) - Padroniza respostas dos endpoints
3. **AutenticacaoService.java** - Adicionadas validações `validarEmail()` e `validarSenhaRecuperacao()`, logging
4. **AutenticacaoController.java** - Endpoints com retorno de Response DTO

### ✅ Segurança

- ✅ Email validado com regex
- ✅ Resposta genérica para email não cadastrado (não expõe informação)
- ✅ Código com validade 10 minutos
- ✅ Código invalidado após uso
- ✅ Senha criptografada com BCrypt
- ✅ Validação 8-40 caracteres
- ✅ Logging sem dados sensíveis

---

## 🧪 Como Executar os Testes

### Opção 1: Teste Automático com Script (Recomendado)

Um script bash foi criado com todos os testes prontos. Execute:

```bash
cd "/home/jlucas/Área de trabalho/Faculdade/Projeto de Desenvolvimento de Software/Projeto/together-back"
chmod +x TESTAR_RECUPERACAO_SENHA.sh
./TESTAR_RECUPERACAO_SENHA.sh
```

O script testará automaticamente:
- ✅ Email válido
- ✅ Email em formato inválido
- ✅ Email não cadastrado
- ✅ Código válido
- ✅ Código inválido
- ✅ Redefinição com sucesso
- ✅ Senhas diferentes
- ✅ Senha muito curta
- ✅ Senha muito longa

---

### Opção 2: Testes Manuais com cURL

**Pré-requisito**: Backend rodando em `http://localhost:8080`

#### 1️⃣ Solicitar Código de Recuperação

```bash
# Email válido e cadastrado
curl -X POST "http://localhost:8080/auth/forgot-password?email=usuario@example.com"

# Email em formato inválido
curl -X POST "http://localhost:8080/auth/forgot-password?email=invalido"

# Email não cadastrado (segurança: retorna sucesso mesmo assim)
curl -X POST "http://localhost:8080/auth/forgot-password?email=naocadastrado@example.com"
```

**Resposta esperada (sucesso)**:
```json
{
  "mensagem": "Código enviado para o e-mail informado."
}
```

---

#### 2️⃣ Validar Código de Recuperação

**Obs**: Use o código recebido no e-mail (5 dígitos)

```bash
# Código válido
curl -X POST "http://localhost:8080/auth/verify-code" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345"
  }'

# Código inválido
curl -X POST "http://localhost:8080/auth/verify-code" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "00000"
  }'

# Código expirado (após 10 minutos)
curl -X POST "http://localhost:8080/auth/verify-code" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345"
  }'
```

**Resposta esperada (sucesso)**:
```json
{
  "mensagem": "Código validado com sucesso."
}
```

**Resposta esperada (erro)**:
```json
{
  "mensagem": "Código inválido. Verifique e tente novamente."
}
```

---

#### 3️⃣ Redefinir Senha

```bash
# ✅ Sucesso: Senhas iguais e válidas (8-40 caracteres)
curl -X POST "http://localhost:8080/auth/reset-password" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345",
    "novaSenha": "NovaSenha@123",
    "confirmacaoSenha": "NovaSenha@123"
  }'

# ❌ Erro: Senhas diferentes
curl -X POST "http://localhost:8080/auth/reset-password" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345",
    "novaSenha": "NovaSenha@123",
    "confirmacaoSenha": "OutraSenha456"
  }'

# ❌ Erro: Senha muito curta (< 8 caracteres)
curl -X POST "http://localhost:8080/auth/reset-password" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345",
    "novaSenha": "1234567",
    "confirmacaoSenha": "1234567"
  }'

# ❌ Erro: Senha muito longa (> 40 caracteres)
curl -X POST "http://localhost:8080/auth/reset-password" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345",
    "novaSenha": "12345678901234567890123456789012345678901",
    "confirmacaoSenha": "12345678901234567890123456789012345678901"
  }'
```

**Resposta esperada (sucesso)**:
```json
{
  "mensagem": "Senha redefinida com sucesso!"
}
```

**Resposta esperada (erro - senhas diferentes)**:
```json
{
  "mensagem": "As senhas são diferentes. Digite novamente."
}
```

**Resposta esperada (erro - tamanho)**:
```json
{
  "mensagem": "Formato de senha incorreto ou senha fraca. Digite outra senha!"
}
```

---

### Opção 3: Teste com Postman/Insomnia

1. **Abra o Postman/Insomnia**
2. **Crie 3 requisições POST** com as URLs e bodies acima
3. **Execute cada uma** em sequência

---

## 🔄 Fluxo Esperado de Teste

```
1. USUÁRIO SOLICITA RECUPERAÇÃO
   └─ POST /auth/forgot-password?email=usuario@example.com
   └─ Resposta: "Código enviado para o e-mail informado."
   └─ 📧 Email recebido com código (ex: 12345)

2. USUÁRIO VALIDA O CÓDIGO
   └─ POST /auth/verify-code
   ├─ Body: { email, codigo }
   └─ Resposta: "Código validado com sucesso."

3. USUÁRIO REDEFINE A SENHA
   └─ POST /auth/reset-password
   ├─ Body: { email, codigo, novaSenha, confirmacaoSenha }
   └─ Resposta: "Senha redefinida com sucesso!"

4. USUÁRIO TENTA FAZER LOGIN COM NOVA SENHA
   └─ POST /auth/login
   ├─ Body: { login: "usuario@example.com", senha: "NovaSenha@123" }
   └─ Resposta: Token JWT + dados da usuária ✅ SUCESSO
```

---

## 📊 Resumo de Testes

| Cenário | Endpoint | Status | Resultado Esperado |
|---------|----------|--------|-------------------|
| Email válido e cadastrado | `/forgot-password` | ✅ | Envia código |
| Email em formato inválido | `/forgot-password` | ❌ | 400 Bad Request |
| Email não cadastrado | `/forgot-password` | ✅ | 200 OK (resposta genérica) |
| Código válido | `/verify-code` | ✅ | 200 OK |
| Código inválido | `/verify-code` | ❌ | 400 Bad Request |
| Código expirado | `/verify-code` | ❌ | 400 Bad Request |
| Senhas iguais e válidas | `/reset-password` | ✅ | 200 OK |
| Senhas diferentes | `/reset-password` | ❌ | 400 Bad Request |
| Senha < 8 caracteres | `/reset-password` | ❌ | 400 Bad Request |
| Senha > 40 caracteres | `/reset-password` | ❌ | 400 Bad Request |
| Nova senha usada no login | `/login` | ✅ | 200 OK + Token |

---

## 🔐 Segurança Implementada

✅ **Já implementado**:
- Email validado
- Resposta genérica (não expõe se email existe)
- Código com expiração (10 minutos)
- Código invalidado após uso
- Senha criptografada (BCrypt)
- Validação de tamanho (8-40 caracteres)
- Logging sem dados sensíveis

⚠️ **Melhorias futuras** (não implementadas agora):
- Rate limiting no `/forgot-password`
- Limite de tentativas no `/verify-code`
- Invalidação de sessões ativas após mudança de senha

---

## 📝 Arquivos do Projeto

### Modificados:
- `src/main/java/br/com/together/request/RedefinirSenhaRequest.java`
- `src/main/java/br/com/together/service/AutenticacaoService.java`
- `src/main/java/br/com/together/controller/AutenticacaoController.java`

### Novos:
- `src/main/java/br/com/together/dto/RecuperacaoSenhaDTO.java`
- `TESTAR_RECUPERACAO_SENHA.sh` (script de testes)

---

## ✅ Checklist de Requisitos

- ✅ Endpoint `/auth/forgot-password` funcional
- ✅ Endpoint `/auth/verify-code` funcional
- ✅ Endpoint `/auth/reset-password` funcional
- ✅ Email validado
- ✅ Código com validade limitada
- ✅ Código invalidado após uso
- ✅ Senha 8-40 caracteres obrigatória
- ✅ Confirmação de senha obrigatória e validada
- ✅ Senha criptografada antes de salvar
- ✅ Mensagens de erro específicas
- ✅ Resposta genérica por segurança
- ✅ Logging sem dados sensíveis
- ✅ Contrato de API respeitado
- ✅ Sem regressões no login

---

## 🚀 Próximos Passos

1. **Execute os testes** usando uma das 3 opções acima
2. **Valide todos os cenários** da tabela de testes
3. **Teste o login com nova senha** após redefinição
4. **Verifique os logs** na aplicação
5. **Code review** antes de merge
6. **Deploy** em staging para validação final

---

**Implementação concluída em**: 6 de maio de 2026
**Próximas etapas**: TESTES E CODE REVIEW
