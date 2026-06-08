# UC26 - Guia Rápido de Teste

## Início Rápido - 5 Minutos

### 1️⃣ Importe a Collection no Postman

1. Copie o caminho do arquivo: `arquivos/UC26_Gerenciar_Participantes_Postman.json`
2. Abra Postman → Import → Cole o caminho
3. Pronto! Collection está carregada

### 2️⃣ Configure as Variáveis

No Postman, clique na collection "UC26..." → Variables:

| Variável | Valor |
|----------|-------|
| base_url | http://localhost:8080 |
| token | [Seu JWT token] |
| routeId | [ID da sua rota] |
| requestId | [Auto-preenchido] |
| participantId | [ID de um participante] |
| adminParticipantId | [Seu ID de participação] |

### 3️⃣ Execute os Testes

Ordem recomendada:

```
1. GET → Listar Participantes
2. GET → Listar Solicitações Pendentes
3. PATCH → Aprovar Solicitação
4. PATCH → Recusar Solicitação
5. DELETE → Remover Participante
6. PATCH → Editar Rota
7. DELETE → Tentar Remover a Si Mesma (deve falhar)
8. GET → Acesso Negado (com token de não-admin)
```

---

## Endpoints Implementados

### 📋 Listar Participantes
```
GET /routes/{routeId}/participants
```
**Resposta:**
```json
[
  {
    "participacaoId": "p1",
    "usuariaId": "u1",
    "nome": "Maria",
    "fotoPerfil": "url",
    "ehAdmin": false,
    "status": "NO_ROTA"
  }
]
```

### 📋 Listar Solicitações Pendentes
```
GET /routes/{routeId}/requests
```
**Resposta:**
```json
[
  {
    "participacaoId": "p2",
    "usuariaId": "u2",
    "nome": "João",
    "fotoPerfil": "url",
    "ehAdmin": false,
    "status": "PENDENTE"
  }
]
```

### ✅ Aprovar Solicitação
```
PATCH /routes/{routeId}/requests/{requestId}/approve
```
**Resposta:**
```json
{
  "mensagem": "Solicitação aprovada com sucesso"
}
```

### ❌ Recusar Solicitação
```
PATCH /routes/{routeId}/requests/{requestId}/reject
```
**Resposta:**
```json
{
  "mensagem": "Solicitação recusada com sucesso"
}
```

### 🗑️ Remover Participante
```
DELETE /routes/{routeId}/participants/{participantId}
```
**Resposta:**
```json
{
  "mensagem": "Participante removida com sucesso"
}
```

### ✏️ Editar Rota
```
PATCH /routes/{routeId}
```
**Payload:**
```json
{
  "origemLatitude": -23.550520,
  "origemLongitude": -46.633309,
  "destinoLatitude": -23.561414,
  "destinoLongitude": -46.656139,
  "visibilidade": "RESTRITA"
}
```
**Resposta:**
```json
{
  "mensagem": "Rota atualizada com sucesso"
}
```

---

## Testes de Erro

### ❌ Tentar Remover a Si Mesma
```
DELETE /routes/{routeId}/participants/{adminParticipantId}
```
**Resposta (400):**
```json
{
  "mensagem": "Você não pode remover a si mesma da rota"
}
```

### ❌ Acesso Negado (Não-Admin)
```
GET /routes/{routeId}/participants
```
**Resposta (400):**
```json
{
  "mensagem": "Apenas a administradora da rota pode realizar esta ação"
}
```

---

## Troubleshooting

| Erro | Causa | Solução |
|------|-------|---------|
| 401 Unauthorized | JWT token inválido/expirado | Gere novo token |
| 400 Bad Request | Não é admin da rota | Use admin token |
| 404 Not Found | Rota/participação não existe | Verifique IDs |
| 400 Coordenadas inválidas | Lat/Lon fora do range | Use valores válidos |

---

## Uso via cURL

```bash
# Listar participantes
curl -X GET "http://localhost:8080/routes/route-id/participants" \
  -H "Authorization: Bearer seu-token"

# Remover participante
curl -X DELETE "http://localhost:8080/routes/route-id/participants/participant-id" \
  -H "Authorization: Bearer seu-token"

# Editar rota
curl -X PATCH "http://localhost:8080/routes/route-id" \
  -H "Authorization: Bearer seu-token" \
  -H "Content-Type: application/json" \
  -d '{
    "origemLatitude": -23.550520,
    "origemLongitude": -46.633309,
    "destinoLatitude": -23.561414,
    "destinoLongitude": -46.656139,
    "visibilidade": "ABERTA"
  }'
```

Ver `UC26_curl_exemplos.sh` para mais exemplos.

---

## Validações de Entrada

### Coordenadas
- Latitude: -90.0 a 90.0
- Longitude: -180.0 a 180.0
- Precisão: até 7 casas decimais

### Visibilidade
- ✅ ABERTA
- ✅ RESTRITA
- ✅ PRIVADA

### Status de Participação
- PENDENTE (aguardando aprovação)
- NO_ROTA (participante ativo)
- ACEITA (alias de NO_ROTA)
- RECUSADA (solicitação rejeitada)
- REMOVIDA (removida pela admin)
- SAIU (saiu voluntariamente)
- FINALIZOU (rota finalizada)

---

## Segurança

- ⚠️ **JWT obrigatório** em todos os endpoints
- ⚠️ **Apenas admin** pode gerenciar participantes
- ⚠️ **Admin não pode remover a si mesma**
- ⚠️ Dados sensíveis não são expostos
- ⚠️ Transações atômicas garantem consistência

---

## Documentação Completa

- 📄 `UC26_IMPLEMENTACAO.md` - Detalhes técnicos completos
- ✅ `UC26_CHECKLIST.md` - Validação de critérios
- 🧪 `UC26_curl_exemplos.sh` - Exemplos de requisições

---

## Contato / Dúvidas

Se encontrar problemas:
1. Verifique se o JWT token é válido
2. Confirme se você é admin da rota
3. Valide os IDs (rota, participante, solicitação)
4. Consulte os logs da aplicação
5. Revise a documentação completa

✅ **Implementação completa e pronta para uso!**
