#!/bin/bash
# Exemplos de Teste - API de Recuperação de Senha
# Execute os comandos abaixo para testar toda a fluxo

BASE_URL="http://localhost:8080"

echo "====================================="
echo "1. SOLICITAR RECUPERAÇÃO DE SENHA"
echo "====================================="
echo "Enviando solicitação com email válido..."
curl -X POST "$BASE_URL/auth/forgot-password?email=usuario@example.com" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n\n"

echo "Enviando solicitação com email em formato inválido..."
curl -X POST "$BASE_URL/auth/forgot-password?email=email-invalido" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n\n"

echo "Enviando solicitação com email não cadastrado (resposta genérica)..."
curl -X POST "$BASE_URL/auth/forgot-password?email=naocadastrado@example.com" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n\n"

echo "====================================="
echo "2. VALIDAR CÓDIGO DE RECUPERAÇÃO"
echo "====================================="
echo "Validando código correto..."
curl -X POST "$BASE_URL/auth/verify-code" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345"
  }' \
  -w "\nStatus: %{http_code}\n\n"

echo "Validando código inválido..."
curl -X POST "$BASE_URL/auth/verify-code" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "00000"
  }' \
  -w "\nStatus: %{http_code}\n\n"

echo "====================================="
echo "3. REDEFINIR SENHA"
echo "====================================="
echo "Redefinindo senha com sucesso..."
curl -X POST "$BASE_URL/auth/reset-password" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345",
    "novaSenha": "NovaSenh@123",
    "confirmacaoSenha": "NovaSenh@123"
  }' \
  -w "\nStatus: %{http_code}\n\n"

echo "Tentando redefinir com senhas diferentes..."
curl -X POST "$BASE_URL/auth/reset-password" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345",
    "novaSenha": "NovaSenh@123",
    "confirmacaoSenha": "OutraSenha456"
  }' \
  -w "\nStatus: %{http_code}\n\n"

echo "Tentando redefinir com senha muito curta..."
curl -X POST "$BASE_URL/auth/reset-password" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345",
    "novaSenha": "1234567",
    "confirmacaoSenha": "1234567"
  }' \
  -w "\nStatus: %{http_code}\n\n"

echo "Tentando redefinir com senha muito longa (>40 caracteres)..."
curl -X POST "$BASE_URL/auth/reset-password" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "codigo": "12345",
    "novaSenha": "12345678901234567890123456789012345678901",
    "confirmacaoSenha": "12345678901234567890123456789012345678901"
  }' \
  -w "\nStatus: %{http_code}\n\n"

echo "====================================="
echo "TESTES COMPLETOS!"
echo "====================================="
echo ""
echo "Respostas esperadas:"
echo "✅ Email válido: 200 OK com mensagem 'Código enviado para o e-mail informado.'"
echo "❌ Email inválido: 400 Bad Request"
echo "❌ Email não cadastrado: 200 OK (resposta genérica por segurança)"
echo "✅ Código válido: 200 OK com mensagem 'Código validado com sucesso.'"
echo "❌ Código inválido: 400 Bad Request"
echo "✅ Redefinição com sucesso: 200 OK com mensagem 'Senha redefinida com sucesso!'"
echo "❌ Senhas diferentes: 400 'As senhas são diferentes. Digite novamente.'"
echo "❌ Senha curta/longa: 400 'Formato de senha incorreto ou senha fraca. Digite outra senha!'"
