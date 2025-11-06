# Sistema de Gerenciamento de Benefícios

Solução do desafio fullstack BIP - implementação de API REST para gerenciamento de benefícios com correção de bug crítico no serviço EJB.
- [Guia Completo](#visão-geral)
## 🚀 Quick Start

### Pré-requisitos
- Java 17+
- Maven 3.8+
- Node.js 18+

### Backend
```bash
cd backend-module
mvn clean install
mvn spring-boot:run
```
**URL:** http://localhost:8080

### Frontend
```bash
cd frontend
npm install
npm start
```
**URL:** http://localhost:4200

### H2 Console
**URL:** http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: _(vazio)_

## � API Endpoints

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/beneficios` | Lista todos os benefícios |
| GET | `/api/v1/beneficios/{id}` | Busca benefício por ID |
| POST | `/api/v1/beneficios` | Cria novo benefício |
| PUT | `/api/v1/beneficios/{id}` | Atualiza benefício |
| DELETE | `/api/v1/beneficios/{id}` | Remove benefício (soft delete) |
| POST | `/api/v1/beneficios/transferir` | Transfere valor entre benefícios |

### Exemplos de Requisição

**Criar Benefício:**
```bash
curl -X POST http://localhost:8080/api/v1/beneficios \
  -H "Content-Type: application/json" \
  -d '{"nome":"Benefício Teste","descricao":"Teste","valor":1500.00}'
```

**Transferir:**
```bash
curl -X POST http://localhost:8080/api/v1/beneficios/transferir \
  -H "Content-Type: application/json" \
  -d '{"origemId":1,"destinoId":2,"valor":100.00}'
```

## 🐞 Correção do Bug no EJB

**Problema Identificado:**
- Transferência não validava saldo suficiente
- Sem controle de concorrência (race condition)
- Possibilidade de saldo negativo

**Solução Implementada:**
- Validação de saldo antes da transferência
- Pessimistic Lock (`LockModeType.PESSIMISTIC_WRITE`)
- Optimistic Lock com `@Version`
- Validações de parâmetros e estado

## 🏗️ Arquitetura

```
Frontend (Angular) → Backend (Spring Boot) → Database (H2)
                     ├─ Controller (REST API)
                     ├─ Service (Lógica de negócio)
                     ├─ Repository (Acesso a dados)
                     └─ Model (Entidades JPA)
```

## 🧪 Testes

```bash
cd backend-module
mvn test
```

**9 testes implementados:**
- CRUD de benefícios
- Transferências válidas
- Validações de erro (saldo insuficiente, valores negativos, etc.)

## 📂 Estrutura do Projeto

```
├── backend-module/          # API REST Spring Boot
├── ejb-module/              # Serviço EJB corrigido
├── frontend/                # Interface Angular
└── db/                      # Scripts SQL
```

## � Tecnologias

**Backend:**
- Spring Boot 3.2.5
- Spring Data JPA
- H2 Database
- Maven

**Frontend:**
- Angular 17
- TypeScript
- RxJS

---

Desenvolvido para o desafio BIP | 2025

