# 📝 Guia de Testes - Atualizar Perfil com Postman

## 📥 Como Importar no Postman

1. Abra o Postman
2. Clique em **File** → **Import**
3. Selecione o arquivo `Postman_Atualizar_Perfil.json`
4. Clique em **Import**

---

## 🔐 Configurar Variáveis

Antes de fazer qualquer requisição, você precisa configurar **duas variáveis de ambiente**:

### 1. `base_url`
- **Padrão**: `http://localhost:8080`
- **O que é**: URL base da API do servidor
- **Como mudar**:
  - Vá para **Environments** → **Postman_Atualizar_Perfil** (ou crie um novo)
  - Clique em `base_url` e altere para sua URL (ex: `http://localhost:8080` ou `http://sua-api.com`)

### 2. `jwt_token`
- **O que é**: Token JWT da usuária autenticada
- **Como obter**:
  1. Faça login via endpoint `/auth/login`
  2. Copie o `token` da resposta
  3. Vá para **Environments** → Configure a variável `jwt_token`
  4. Cole o token (sem a palavra "Bearer")
  
**Exemplo de token:**
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U
```

---

## 📋 Testes Disponíveis

### **Grupo 1: Atualizar Perfil (Sucessos)**

| Teste | O que testa |
|-------|-----------|
| 1. Atualizar Perfil - Sucesso | Atualiza nome, bio, telefone e foto |
| 2. Apenas Nome | Atualiza só o nome, deixa outros campos intactos |
| 3. Apenas Bio | Atualiza só a bio |
| 4. Apenas Telefone | Atualiza só o telefone |
| 5. Apenas Foto | Atualiza só a URL da foto |

### **Grupo 2: Atualizar Perfil (Erros)**

| Teste | O que testa |
|-------|-----------|
| 6. Campos Vazios | Valida que não pode enviar tudo vazio |
| 7. Nome Muito Curto | Valida que nome precisa ter 3+ caracteres |
| 8. Sem Autenticação | Valida que JWT é obrigatório |

### **Grupo 3: Alterar Senha (Sucessos)**

| Teste | O que testa |
|-------|-----------|
| 9. Alterar Senha - Sucesso | Altera a senha com sucesso |

### **Grupo 4: Alterar Senha (Erros)**

| Teste | O que testa |
|-------|-----------|
| 10. Senhas Diferentes | Valida que nova senha ≠ confirmação |
| 11. Nova Senha Muito Curta | Valida que senha precisa ter 8+ caracteres |
| 12. Senha Atual Incorreta | Valida que senha atual deve estar correta |
| 13. Campos Vazios | Valida que campos vazios não são permitidos |
| 14. Sem Autenticação | Valida que JWT é obrigatório |

---

## 🚀 Passo a Passo para Testar

### **1. Primeiro, Faça Login**
1. Para obter um `jwt_token`, execute um POST em `/auth/login` (não está nesta collection)
2. Copie o token da resposta
3. Configure a variável `{{jwt_token}}` com este valor

### **2. Teste Atualizar Perfil**
1. Clique em teste **1. Atualizar Perfil - Sucesso**
2. Clique em **Send**
3. Veja a resposta: `{"mensagem": "Perfil atualizado com sucesso"}`

### **3. Teste Alterar Senha**
1. Clique em teste **9. Alterar Senha - Sucesso**
2. **CUIDADO**: Esta requisição realmente altera seu perfil!
3. Clique em **Send**
4. **Importante**: Após fazer este teste, sua senha muda para `NovaPassword2025!`

### **4. Execute Testes de Erro**
Cada teste de erro já possui validações automáticas:
- Status HTTP esperado
- Mensagem de erro correta
- JSON válido

---

## 📊 Estrutura das Requisições

### **Atualizar Perfil**
**Método**: `PUT`  
**URL**: `{{base_url}}/usuaria/profile`  
**Header**: `Authorization: Bearer {{jwt_token}}`  
**Body**:
```json
{
  "nome": "string (3-100 caracteres)",
  "bio": "string (até 500 caracteres)",
  "telefone": "string (até 20 caracteres)",
  "fotoUrl": "string (URL da foto)"
}
```

**Response (200 OK)**:
```json
{
  "mensagem": "Perfil atualizado com sucesso"
}
```

---

### **Alterar Senha**
**Método**: `PUT`  
**URL**: `{{base_url}}/usuaria/change-password`  
**Header**: `Authorization: Bearer {{jwt_token}}`  
**Body**:
```json
{
  "senhaAtual": "senha_atual_da_usuaria",
  "novaSenha": "nova_senha (8+ caracteres)",
  "confirmacaoSenha": "deve_ser_igual_a_novaSenha"
}
```

**Response (200 OK)**:
```json
{
  "mensagem": "Senha alterada com sucesso"
}
```

---

## 🔴 Códigos de Erro Esperados

| HTTP | Causa | Exemplo |
|------|-------|---------|
| 400 | Dados inválidos | Nome vazio, senha curta |
| 400 | Senha atual incorreta | Colocou senha errada |
| 401 | Sem JWT | Esqueceu o token |
| 500 | Erro do servidor | raramente deve acontecer |

---

## 💡 Dicas Úteis

### **Como Copiar o Token do Login**
No Postman, após fazer login:
1. Vá para a aba **Response** (resposta)
2. Localize a linha: `"token": "eyJ..."`
3. Copie o valor do token (sem a palavra "token" e sem as aspas)
4. Vá para **Environments** e cole em `jwt_token`

### **Como Atualizar Campos Parcialmente**
Você **não precisa enviar todos os campos**! Exemplo:
```json
{
  "nome": "Novo Nome"
}
```
Isto atualiza só o nome, deixando bio, telefone e foto intactos.

### **Validações Automáticas**
Cada teste possui validações automáticas em JavaScript. Após executar, você verá em verde ✅ se passou ou em vermelho ❌ se falhou.

---

## ⚠️ Avisos Importantes

1. **Não use senhas reais**: Os testes usam senhas de exemplo. Nunca use suas senhas reais em testes!

2. **O teste de alteração de senha é real**: O teste **9. Alterar Senha - Sucesso** realmente altera sua senha no banco de dados!

3. **Token expirado**: Se receber erro 401 "Unauthorized", seu token expirou. Faça login novamente.

4. **Base URL**: Se o servidor estiver em outra porta/host, altere `{{base_url}}` antes de fazer os testes.

---

## 🐛 Troubleshooting

### **Erro: "Autenticação necessária"**
- ❌ Você não configurou `{{jwt_token}}`
- ✅ Verifique se a variável está preenchida no Environment

### **Erro: "Dados inválidos"**
- ❌ Algum campo está fora dos limites
- ✅ Verifique comprimento: nome (3-100), bio (até 500), telefone (até 20)

### **Erro: "Senha atual incorreta"**
- ❌ Você digitou a senha atual errada
- ✅ Revise qual é sua senha atual

### **Erro: "Parser Error" no Postman**
- ❌ O arquivo JSON pode estar corrompido
- ✅ Reimporte o arquivo `Postman_Atualizar_Perfil.json`

---

## 📞 Contato / Suporte

Se encontrar erros na API ou nos testes, verifique:
1. Se a API está rodando (`java` processo ativo)
2. Se está usando a URL correta (`localhost:8080` por padrão)
3. Se está usando um JWT válido e não expirado
