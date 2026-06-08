# ⚡ Quick Start - Testes do Perfil

## 📥 Importar no Postman

```
File → Import → Postman_Atualizar_Perfil.json
```

---

## 🔑 Configurar Token

1. Faça login em `/auth/login`
2. Copie o `token` da resposta
3. Vá para **Environments** → `jwt_token`
4. Cole o token

---

## 🚀 Testes Rápidos

### Atualizar Perfil Completo
```bash
curl -X PUT http://localhost:8080/usuaria/profile \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {SEU_TOKEN}" \
  -d '{
    "nome": "Ana Silva",
    "bio": "Viajante",
    "telefone": "(11) 98765-4321",
    "fotoUrl": "https://example.com/foto.jpg"
  }'
```

### Alterar Senha
```bash
curl -X PUT http://localhost:8080/usuaria/change-password \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {SEU_TOKEN}" \
  -d '{
    "senhaAtual": "senha123456",
    "novaSenha": "NovaPassword2025!",
    "confirmacaoSenha": "NovaPassword2025!"
  }'
```

---

## ✅ Respostas Esperadas

**Sucesso (200)**:
```json
{"mensagem": "Perfil atualizado com sucesso"}
```

**Erro (400)**:
```json
{"mensagem": "Dados inválidos. Verifique os campos informados."}
```

**Sem Token (401)**:
```json
{"status": 401, "error": "Unauthorized", "message": "Autenticação necessária"}
```

---

## 📋 Validações

| Campo | Min | Max | Obrigatório |
|-------|-----|-----|-------------|
| nome | 3 | 100 | ❌ |
| bio | - | 500 | ❌ |
| telefone | - | 20 | ❌ |
| fotoUrl | - | - | ❌ |
| senhaAtual | - | - | ✅ |
| novaSenha | 8 | - | ✅ |
| confirmacaoSenha | - | - | ✅ (= novaSenha) |

---

## 📁 Arquivos Disponíveis

- `Postman_Atualizar_Perfil.json` - Collection completa do Postman
- `GUIA_TESTES_PERFIL.md` - Guia detalhado com explicações
- `TESTAR_PERFIL.sh` - Script CURL com todos os testes
- `Exemplos_Payloads_Perfil.json` - Exemplos de payloads
- `QUICK_START.md` - Este arquivo

---

## 🐛 Troubleshooting

| Erro | Solução |
|------|---------|
| 401 Unauthorized | Configure `{{jwt_token}}` no Environment |
| Dados inválidos | Verifique campos (nome 3+, nova senha 8+) |
| Senha atual incorreta | Confirme sua senha atual |
| 500 Internal Server Error | Verifique se API está rodando |

---

## 💡 Dica da Senha

Teste em ordem:
1. Copie a senha atual de seu usuário
2. Execute teste **9. Alterar Senha - Sucesso** com dados corretos
3. Sua nova senha será `NovaPassword2025!`
4. Use essa nova senha para próximos logins
