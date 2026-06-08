#!/bin/bash

# ============================================================================
# Script de Testes CURL - Atualizar Perfil e Alterar Senha
# ============================================================================
# Este script contém exemplos de requisições CURL para testar os endpoints
# de atualização de perfil e alteração de senha.
#
# Uso: Copie e cole os comandos no seu terminal
# 
# Requisitos:
# - curl instalado
# - JWT_TOKEN preenchido com um token válido
# - API rodando em localhost:8080 (ajuste BASE_URL conforme necessário)
# ============================================================================

# Configuração
BASE_URL="http://localhost:8080"
JWT_TOKEN="seu_token_jwt_aqui"  # ⚠️ ALTERAR COM SEU TOKEN!

echo "🚀 Testes de Atualizar Perfil e Alterar Senha"
echo "Base URL: $BASE_URL"
echo "================================================\n"

# ============================================================================
# TESTE 1: Atualizar Perfil - Todos os campos
# ============================================================================
echo "📝 TESTE 1: Atualizar Perfil (todos os campos)"
curl -X PUT "$BASE_URL/usuaria/profile" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "nome": "Ana Silva Santos",
    "bio": "Apaixonada por aventuras e novas experiências",
    "telefone": "(11) 98765-4321",
    "fotoUrl": "https://example.com/fotos/ana-silva.jpg"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 2: Atualizar apenas Nome
# ============================================================================
echo "📝 TESTE 2: Atualizar apenas Nome"
curl -X PUT "$BASE_URL/usuaria/profile" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "nome": "Maria da Silva Santos"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 3: Atualizar apenas Bio
# ============================================================================
echo "📝 TESTE 3: Atualizar apenas Bio"
curl -X PUT "$BASE_URL/usuaria/profile" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "bio": "Sou uma mulher independente que adora viajar"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 4: Atualizar apenas Telefone
# ============================================================================
echo "📝 TESTE 4: Atualizar apenas Telefone"
curl -X PUT "$BASE_URL/usuaria/profile" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "telefone": "(21) 99876-5432"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 5: Atualizar apenas Foto
# ============================================================================
echo "📝 TESTE 5: Atualizar apenas Foto"
curl -X PUT "$BASE_URL/usuaria/profile" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "fotoUrl": "https://example.com/nova-foto.jpg"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 6: Atualizar Perfil - Campos Vazios (ERRO)
# ============================================================================
echo "❌ TESTE 6: Campos Vazios (deve dar erro)"
curl -X PUT "$BASE_URL/usuaria/profile" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "nome": "",
    "bio": "",
    "telefone": "",
    "fotoUrl": ""
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 7: Atualizar Perfil - Nome Muito Curto (ERRO)
# ============================================================================
echo "❌ TESTE 7: Nome Muito Curto (deve dar erro)"
curl -X PUT "$BASE_URL/usuaria/profile" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "nome": "AB"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 8: Atualizar Perfil - Sem JWT (ERRO)
# ============================================================================
echo "❌ TESTE 8: Sem JWT (deve dar erro 401)"
curl -X PUT "$BASE_URL/usuaria/profile" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria Silva"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 9: Alterar Senha - Sucesso
# ============================================================================
echo "🔐 TESTE 9: Alterar Senha (Sucesso)"
echo "⚠️  CUIDADO: Isto realmente altera sua senha!"
echo "Senha atual será: senha123456"
echo "Nova senha será: NovaPassword2025!"
curl -X PUT "$BASE_URL/usuaria/change-password" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "senhaAtual": "senha123456",
    "novaSenha": "NovaPassword2025!",
    "confirmacaoSenha": "NovaPassword2025!"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 10: Alterar Senha - Senhas Diferentes (ERRO)
# ============================================================================
echo "❌ TESTE 10: Senhas Diferentes (deve dar erro)"
curl -X PUT "$BASE_URL/usuaria/change-password" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "senhaAtual": "senha123456",
    "novaSenha": "NovaPassword2025!",
    "confirmacaoSenha": "DiferentePassword2025!"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 11: Alterar Senha - Nova Senha Muito Curta (ERRO)
# ============================================================================
echo "❌ TESTE 11: Nova Senha Muito Curta (deve dar erro)"
curl -X PUT "$BASE_URL/usuaria/change-password" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "senhaAtual": "senha123456",
    "novaSenha": "Curta1!",
    "confirmacaoSenha": "Curta1!"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 12: Alterar Senha - Senha Atual Incorreta (ERRO)
# ============================================================================
echo "❌ TESTE 12: Senha Atual Incorreta (deve dar erro)"
curl -X PUT "$BASE_URL/usuaria/change-password" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "senhaAtual": "SenhaErradaQualquer123",
    "novaSenha": "NovaPassword2025!",
    "confirmacaoSenha": "NovaPassword2025!"
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 13: Alterar Senha - Campos Vazios (ERRO)
# ============================================================================
echo "❌ TESTE 13: Campos Vazios (deve dar erro)"
curl -X PUT "$BASE_URL/usuaria/change-password" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "senhaAtual": "",
    "novaSenha": "",
    "confirmacaoSenha": ""
  }' | jq '.'
echo "\n"

# ============================================================================
# TESTE 14: Alterar Senha - Sem JWT (ERRO)
# ============================================================================
echo "❌ TESTE 14: Sem JWT (deve dar erro 401)"
curl -X PUT "$BASE_URL/usuaria/change-password" \
  -H "Content-Type: application/json" \
  -d '{
    "senhaAtual": "senha123456",
    "novaSenha": "NovaPassword2025!",
    "confirmacaoSenha": "NovaPassword2025!"
  }' | jq '.'
echo "\n"

echo "================================================"
echo "✅ Testes finalizados!"
echo "================================================"
