# 🚀 Guia de Execução - UC26 - Gerenciar Participantes da Rota

## Pré-requisitos

- Java 17 ou superior
- Maven 3.8+
- Docker (opcional, para PostgreSQL)
- Postman ou cURL (para testes)

---

## 1️⃣ Preparar o Ambiente

### Opção A: PostgreSQL Local

```bash
# Instalar PostgreSQL (se não tiver)
# macOS
brew install postgresql

# Linux
sudo apt-get install postgresql postgresql-contrib

# Windows
# Baixe do https://www.postgresql.org/download/windows/
```

### Opção B: PostgreSQL com Docker

```bash
# Criar e iniciar container
docker run --name together-db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=together \
  -p 5432:5432 \
  -d postgres:15
```

---

## 2️⃣ Configurar Banco de Dados

### Criar banco de dados

```sql
CREATE DATABASE together;
CREATE USER together WITH PASSWORD 'together_pwd';
ALTER ROLE together SUPERUSER;
```

Ou via `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/together
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=update
```

---

## 3️⃣ Compilar a Aplicação

### Limpar e compilar

```bash
cd "/home/jlucas/Área de trabalho/Faculdade/Projeto de Desenvolvimento de Software/Projeto/together-back"

# Limpar builds anteriores
./mvnw clean

# Compilar
./mvnw compile

# Ou em um comando
./mvnw clean compile
```

### Resolver dependências

```bash
# Download de todas as dependências
./mvnw dependency:resolve
```

### Verificar implementação

```bash
# Compilar e verificar erros
./mvnw clean package -DskipTests

# Resultado: target/together-*.jar
```

---

## 4️⃣ Executar a Aplicação

### Via Maven Spring Boot

```bash
./mvnw spring-boot:run
```

A aplicação inicia em `http://localhost:8080`

### Via JAR

```bash
# Build
./mvnw package -DskipTests

# Executar
java -jar target/together-0.0.1-SNAPSHOT.jar
```

### Verificar se está rodando

```bash
# Em outro terminal
curl http://localhost:8080/routes
# Deve retornar erro de autenticação (esperado)
```

---

## 5️⃣ Gerar JWT Token para Testes

### Endpoint de Autenticação

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "senha": "senha123"
  }'
```

### Resposta esperada

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "usuariaId": "user-id-123",
  "nome": "Usuario Teste"
}
```

### Copiar token para Postman

1. Copie o valor de `token` da resposta
2. Abra Postman
3. Vá para a aba "Variables"
4. Cole em `token`

---

## 6️⃣ Importar e Configurar Collection Postman

### Importar

```
1. Postman → Import
2. Selecione: arquivos/UC26_Gerenciar_Participantes_Postman.json
3. Clique Import
```

### Configurar Variáveis

```
1. Collection → UC26... → Variables
2. Preencha:
   - base_url: http://localhost:8080
   - token: [valor copiado acima]
   - routeId: [ID de uma rota existente]
   - participantId: [ID de um participante]
   - requestId: [ID de uma solicitação]
```

---

## 7️⃣ Executar Testes

### Via Postman

```
1. Collection → Pasta UC26...
2. Para cada requisição:
   - Clique na requisição
   - Clique "Send"
   - Valide o resultado
3. Deve retornar 200 OK
```

### Via cURL

```bash
# Tornar script executável
chmod +x arquivos/UC26_curl_exemplos.sh

# Executar
bash arquivos/UC26_curl_exemplos.sh
```

### Exemplos rápidos

```bash
# Listar Participantes
curl -X GET http://localhost:8080/routes/{routeId}/participants \
  -H "Authorization: Bearer {token}"

# Editar Rota
curl -X PATCH http://localhost:8080/routes/{routeId} \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "origemLatitude": -23.550520,
    "origemLongitude": -46.633309,
    "destinoLatitude": -23.561414,
    "destinoLongitude": -46.656139,
    "visibilidade": "ABERTA"
  }'
```

---

## 🔍 Verificar Status da Aplicação

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

### Listar Endpoints

```bash
curl http://localhost:8080/actuator
```

### Verificar Logs

```bash
# Terminal onde aplicação está rodando deve exibir os logs
# Ou consulte:
tail -f target/*.log
```

---

## 🐛 Troubleshooting

### Erro: Port 8080 já está em uso

```bash
# Encontrar processo
lsof -i :8080

# Matar processo (macOS/Linux)
kill -9 <PID>

# Ou usar porta diferente
java -Dserver.port=8081 -jar target/together-*.jar
```

### Erro: Conexão com Banco de Dados

```bash
# Verificar se PostgreSQL está rodando
psql -U postgres -d together -c "SELECT 1;"

# Se Docker:
docker ps | grep together-db
```

### Erro: JWT Token inválido

```bash
1. Regenere o token
2. Copie-o inteiro (sem espaços)
3. Configure em Postman: Bearer {token}
```

### Erro: Sem permissão (admin)

```bash
1. Verifique se é administrador(a) da rota
2. Use token de outro usuário que seja admin
3. Ou crie nova rota como admin
```

---

## 📋 Checklist de Setup

- [ ] Java 17+ instalado
- [ ] Maven instalado
- [ ] PostgreSQL rodando
- [ ] Banco de dados `together` criado
- [ ] `application.properties` configurado
- [ ] Aplicação compilou sem erros
- [ ] Aplicação iniciou em port 8080
- [ ] JWT token gerado e copiado
- [ ] Collection Postman importada
- [ ] Variáveis Postman configuradas
- [ ] Primeiro teste (GET /participants) passou

---

## 🧪 Executar Testes Unitários

### Todos os testes

```bash
./mvnw test
```

### Testes específicos de UC26

```bash
./mvnw test -Dtest=*GerenciarParticipantes*
```

### Gerar relatório de cobertura

```bash
./mvnw jacoco:report
```

---

## 📦 Build para Produção

### Build final

```bash
./mvnw clean package -P production
```

### Resultado

```
target/together-0.0.1-SNAPSHOT.jar
```

### Deploy

```bash
# Copiar para servidor
scp target/together-*.jar user@server:/app/

# E executar
ssh user@server "java -jar /app/together-*.jar"
```

---

## 🔧 Configurações Úteis

### application.properties

```properties
# Servidor
server.port=8080
server.servlet.context-path=/api

# Banco de Dados
spring.datasource.url=jdbc:postgresql://localhost:5432/together
spring.datasource.username=postgres
spring.datasource.password=postgres

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Logging
logging.level.br.com.together=DEBUG
logging.file.name=logs/together.log

# JWT
app.jwt.secret=your-secret-key-change-in-production
app.jwt.expiration=86400000
```

---

## 🎯 Fluxo Completo

```bash
# 1. Preparar banco
docker run -d -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres

# 2. Compilar
./mvnw clean compile

# 3. Executar
./mvnw spring-boot:run

# 4. Em outro terminal, gerar token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","senha":"pass"}'

# 5. Copiar token para Postman

# 6. Importar collection e testar

# 7. ✅ PRONTO!
```

---

## 📞 Suporte

Se tiver problemas:

1. Consulte `UC26_GUIA_RAPIDO.md`
2. Revise este arquivo (Troubleshooting)
3. Execute `UC26_curl_exemplos.sh` com -v para debug
4. Consulte os logs da aplicação

---

**Status**: ✅ Pronto para execução
**Last Updated**: Maio/2026
