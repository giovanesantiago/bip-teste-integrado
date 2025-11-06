<a id="guia-completo"></a>
# 📘 Guia Completo da Solução - Desafio BIP

## 📋 Índice
1. [Visão Geral](#visão-geral)
2. [Arquitetura](#arquitetura)
3. [Correção do Bug no EJB](#correção-do-bug-no-ejb)
4. [Backend Spring Boot](#backend-spring-boot)
5. [Frontend Angular](#frontend-angular)
6. [Como Executar](#como-executar)
7. [Testes](#testes)
8. [API Documentation](#api-documentation)

---
<a id="visão-geral"></a>

## 🎯 Visão Geral

Esta solução implementa um sistema completo de gerenciamento de benefícios com 4 camadas:
- **Banco de Dados**: H2 (em memória)
- **EJB**: Serviço de transferência com validações
- **Backend**: API REST com Spring Boot
- **Frontend**: Interface Angular

---
<a id="arquitetura"></a>

## 🏗️ Arquitetura

```
┌─────────────────┐
│   Frontend      │ ← Angular (porta 4200)
│   (Angular)     │
└────────┬────────┘
         │ HTTP
         ▼
┌─────────────────┐
│   Backend       │ ← Spring Boot (porta 8080)
│  (Spring Boot)  │
└────────┬────────┘
         │ JPA
         ▼
┌─────────────────┐
│   Banco Dados   │ ← H2 Database
│      (H2)       │
└─────────────────┘
```

### Camadas da Aplicação

1. **Model (Entidade)**: `Beneficio.java`
2. **Repository (DAO)**: `BeneficioRepository.java`
3. **Service (Lógica)**: `BeneficioService.java`
4. **Controller (API)**: `BeneficioController.java`

---
<a id="correção-do-bug-no-ejb"></a>

## 🐞 Correção do Bug no EJB

### Problema Original

```java
// ❌ CÓDIGO COM BUG
public void transfer(Long fromId, Long toId, BigDecimal amount) {
    Beneficio from = em.find(Beneficio.class, fromId);
    Beneficio to = em.find(Beneficio.class, toId);
    
    // Sem validações!
    from.setValor(from.getValor().subtract(amount));
    to.setValor(to.getValor().add(amount));
    
    em.merge(from);
    em.merge(to);
}
```

### Problemas Identificados:
1. ❌ Não valida se o saldo é suficiente
2. ❌ Não usa locking (risco de condição de corrida)
3. ❌ Não valida parâmetros nulos
4. ❌ Não valida se benefícios existem
5. ❌ Permite valores negativos

### Solução Implementada

```java
// ✅ CÓDIGO CORRIGIDO (BeneficioService.java)
@Transactional
public void transferir(TransferenciaDTO dto) {
    // 1. Validações básicas
    if (dto.origemId() == null || dto.destinoId() == null || dto.valor() == null) {
        throw new TransferenciaException("IDs e valor não podem ser nulos");
    }

    // 2. Validar valor positivo
    if (dto.valor().compareTo(BigDecimal.ZERO) <= 0) {
        throw new TransferenciaException("Valor deve ser positivo");
    }

    // 3. Validar IDs diferentes
    if (dto.origemId().equals(dto.destinoId())) {
        throw new TransferenciaException("Não é possível transferir para o mesmo benefício");
    }

    // 4. PESSIMISTIC LOCK para evitar condições de corrida
    Beneficio origem = entityManager.find(Beneficio.class, dto.origemId(), 
                                         LockModeType.PESSIMISTIC_WRITE);
    Beneficio destino = entityManager.find(Beneficio.class, dto.destinoId(), 
                                          LockModeType.PESSIMISTIC_WRITE);

    // 5. Validar existência
    if (origem == null) {
        throw new BeneficioNotFountException("Benefício origem não encontrado: " + dto.origemId());
    }
    if (destino == null) {
        throw new BeneficioNotFountException("Benefício destino não encontrado: " + dto.destinoId());
    }

    // 6. Validar se estão ativos
    if (!origem.getAtivo()) {
        throw new TransferenciaException("Benefício origem está inativo");
    }
    if (!destino.getAtivo()) {
        throw new TransferenciaException("Benefício destino está inativo");
    }

    // 7. Validar saldo suficiente
    if (origem.getValor().compareTo(dto.valor()) < 0) {
        throw new TransferenciaException(
            String.format("Saldo insuficiente. Saldo atual: %s, Valor solicitado: %s",
                origem.getValor(), dto.valor())
        );
    }

    // 8. Realizar a transferência
    origem.setValor(origem.getValor().subtract(dto.valor()));
    destino.setValor(destino.getValor().add(dto.valor()));

    // Salvar alterações
    entityManager.merge(origem);
    entityManager.merge(destino);
}
```

### Proteções Adicionadas:

#### 🔒 Optimistic Locking
```java
@Version
private Long version;
```
- Detecta modificações concorrentes
- Lança exceção se houver conflito

#### 🔐 Pessimistic Locking
```java
LockModeType.PESSIMISTIC_WRITE
```
- Bloqueia registro durante a transação
- Impede leituras/escritas concorrentes

---
<a id="backend-spring-boot"></a>

## 🚀 Backend Spring Boot

### Estrutura de Pastas
```
backend-module/
├── src/main/java/com/example/backend/
│   ├── model/
│   │   └── Beneficio.java           # Entidade JPA
│   ├── repository/
│   │   └── BeneficioRepository.java # Interface JPA
│   ├── service/
│   │   └── BeneficioService.java    # Lógica de negócio
│   ├── dto/
│   │   └── TransferenciaDTO.java    # DTO para transferência
│   ├── BeneficioController.java     # API REST
│   └── BackendApplication.java      # Main
└── src/main/resources/
    ├── application.properties        # Configurações
    └── data.sql                      # Dados iniciais
```

### Endpoints da API

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/beneficios` | Lista todos |
| GET | `/api/v1/beneficios/{id}` | Busca por ID |
| POST | `/api/v1/beneficios` | Cria novo |
| PUT | `/api/v1/beneficios/{id}` | Atualiza |
| DELETE | `/api/v1/beneficios/{id}` | Deleta (soft) |
| POST | `/api/v1/beneficios/transferir` | Transfere valores |

### Exemplo de Requisição - Criar Benefício

```bash
curl -X POST http://localhost:8080/api/v1/beneficios \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Novo Benefício",
    "descricao": "Descrição",
    "valor": 1500.00
  }'
```

### Exemplo de Requisição - Transferir

```bash
curl -X POST http://localhost:8080/api/v1/beneficios/transferir \
  -H "Content-Type: application/json" \
  -d '{
    "origemId": 1,
    "destinoId": 2,
    "valor": 200.00
  }'
```

---
<a id="frontend-angular"></a>

## 🎨 Frontend Angular

### Estrutura de Pastas
```
frontend/
├── src/
│   ├── app/
│   │   ├── models/
│   │   │   └── beneficio.model.ts    # Interfaces
│   │   ├── services/
│   │   │   └── beneficio.service.ts  # HTTP Service
│   │   ├── app.component.ts          # Componente principal
│   │   ├── app.component.html        # Template
│   │   └── app.component.css         # Estilos
│   ├── index.html
│   ├── main.ts                       # Bootstrap
│   └── styles.css
├── package.json
├── angular.json
└── tsconfig.json
```

### Funcionalidades

1. ✅ **Listar Benefícios**: Tabela com todos os benefícios
2. ✅ **Criar Benefício**: Formulário de criação
3. ✅ **Editar Benefício**: Seleção e edição inline
4. ✅ **Excluir Benefício**: Confirmação antes de excluir
5. ✅ **Transferir Valores**: Formulário de transferência com validações

---
<a id="como-executar"></a>

## 🔧 Como Executar

### 1️⃣ Pré-requisitos

- Java 17+
- Maven 3.8+
- Node.js 18+
- npm 9+

### 2️⃣ Executar o Backend

```bash
cd backend-module

# Compilar
mvn clean install

# Executar
mvn spring-boot:run

# Backend estará em: http://localhost:8080
# Console H2 em: http://localhost:8080/h2-console
```

**Credenciais H2:**
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (vazio)

### 3️⃣ Executar o Frontend

```bash
cd frontend

# Instalar dependências
npm install

# Executar
npm start

# Frontend estará em: http://localhost:4200
```

### 4️⃣ Testar a Aplicação

1. Abra `http://localhost:4200`
2. Você verá 3 benefícios pré-cadastrados
3. Teste criar, editar, excluir e transferir

---
<a id="testes"></a>

## 🧪 Testes

### Testes do Backend

```bash
cd backend-module
mvn test
```

### Testes Implementados:

1. ✅ `testCriarBeneficio()` - Criação com sucesso
2. ✅ `testCriarBeneficioComValorNegativo()` - Rejeita valor negativo
3. ✅ `testBuscarPorId()` - Busca por ID
4. ✅ `testAtualizar()` - Atualização
5. ✅ `testDeletar()` - Soft delete
6. ✅ `testTransferenciaComSucesso()` - Transferência OK
7. ✅ `testTransferenciaSaldoInsuficiente()` - Rejeita saldo insuficiente
8. ✅ `testTransferenciaValorNegativo()` - Rejeita valor negativo
9. ✅ `testTransferenciaMesmoBeneficio()` - Rejeita mesma origem/destino

---
<a id="api-documentation"></a>

## 📚 API Documentation

### GET /api/v1/beneficios
Lista todos os benefícios

**Response 200:**
```json
[
  {
    "id": 1,
    "nome": "Beneficio A",
    "descricao": "Descrição A",
    "valor": 1000.00,
    "ativo": true,
    "version": 0
  }
]
```

### POST /api/v1/beneficios
Cria novo benefício

**Request Body:**
```json
{
  "nome": "Novo Benefício",
  "descricao": "Descrição",
  "valor": 500.00
}
```

**Response 201:**
```json
{
  "id": 4,
  "nome": "Novo Benefício",
  "descricao": "Descrição",
  "valor": 500.00,
  "ativo": true,
  "version": 0
}
```

### POST /api/v1/beneficios/transferir
Transfere valor entre benefícios

**Request Body:**
```json
{
  "origemId": 1,
  "destinoId": 2,
  "valor": 100.00
}
```

**Response 200:**
```
Transferência realizada com sucesso
```

**Response 400 (saldo insuficiente):**
```
Saldo insuficiente. Saldo atual: 50.00, Valor solicitado: 100.00
```

---

## ✨ Diferenciais da Solução

### 1. Segurança
- ✅ Validações em todas as camadas
- ✅ Pessimistic + Optimistic Locking
- ✅ Tratamento de erros consistente

### 2. Código Limpo
- ✅ Comentários explicativos
- ✅ Nomes descritivos
- ✅ Separação de responsabilidades

### 3. Testes
- ✅ Cobertura de casos de sucesso
- ✅ Cobertura de casos de erro
- ✅ Testes de integração

### 4. Documentação
- ✅ README detalhado
- ✅ Comentários no código
- ✅ Exemplos de uso

---

## 🎓 Como Explicar a Solução

### Para o Bug do EJB:
"O bug principal era que o código não validava se havia saldo suficiente antes de fazer a transferência. Além disso, não usava nenhum mecanismo de locking, o que poderia causar condições de corrida. Corrigi adicionando validações completas e usando Pessimistic Locking para garantir que apenas uma transação modifique os registros por vez."

### Para a Arquitetura:
"Usei uma arquitetura em camadas: Model para entidades, Repository para acesso a dados, Service para lógica de negócio e Controller para expor a API REST. Isso mantém o código organizado e fácil de manter."

### Para o Frontend:
"Criei um componente Angular simples que consome a API REST. Usei HttpClient para as requisições, RxJS Observables para programação reativa, e formulários com two-way binding para facilitar a manipulação dos dados."

---

## 📞 Suporte

Para dúvidas sobre a implementação, consulte os comentários no código ou este README.

**Boa sorte! 🚀**
