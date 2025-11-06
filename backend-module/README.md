# 🚀 Backend Module - Sistema de Benefícios

Backend Spring Boot com API REST completa para gerenciamento de benefícios.

## 📦 Tecnologias

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Data JPA**
- **H2 Database** (em memória)
- **Maven**

## 🏗️ Estrutura

```
src/main/java/com/example/backend/
├── model/              # Entidades JPA
├── repository/         # Repositórios JPA
├── service/            # Lógica de negócio
├── dto/                # Data Transfer Objects
└── controller/         # REST Controllers
```

## 🚀 Como Executar

```bash
# Compilar
mvn clean install

# Executar
mvn spring-boot:run

# Ou executar o JAR
java -jar target/backend-module-0.0.1-SNAPSHOT.jar
```

A API estará disponível em: **http://localhost:8080**

## 🗄️ Banco de Dados

Console H2: **http://localhost:8080/h2-console**

Credenciais:
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: _(vazio)_

## 📡 Endpoints

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/beneficios` | Lista todos os benefícios |
| GET | `/api/v1/beneficios/{id}` | Busca benefício por ID |
| POST | `/api/v1/beneficios` | Cria novo benefício |
| PUT | `/api/v1/beneficios/{id}` | Atualiza benefício |
| DELETE | `/api/v1/beneficios/{id}` | Deleta benefício (soft) |
| POST | `/api/v1/beneficios/transferir` | Transfere valores |

## 🧪 Testes

```bash
# Executar todos os testes
mvn test

# Ver relatório de cobertura
mvn test jacoco:report
```

## 📝 Exemplos de Uso

### Criar Benefício
```bash
curl -X POST http://localhost:8080/api/v1/beneficios \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Benefício Novo",
    "descricao": "Descrição do benefício",
    "valor": 1500.00
  }'
```

### Listar Todos
```bash
curl http://localhost:8080/api/v1/beneficios
```

### Transferir
```bash
curl -X POST http://localhost:8080/api/v1/beneficios/transferir \
  -H "Content-Type: application/json" \
  -d '{
    "origemId": 1,
    "destinoId": 2,
    "valor": 200.00
  }'
```

## 🔒 Segurança Implementada

- ✅ Pessimistic Locking para transferências
- ✅ Optimistic Locking com @Version
- ✅ Validações em todas as operações
- ✅ Transações ACID

## 📚 Mais Informações

Veja a documentação completa no arquivo [`SOLUCAO.md`](#visão-geral) na raiz do projeto.
