<div align="center">

# 💰 Sistema de Gestão de Benefícios - Solução

<p>
  <img src="https://img.shields.io/github/actions/workflow/status/guilhermevcoskype/desafio-bip/ci.yml?label=CI%20Full%20Stack&style=flat-square&logo=github" alt="CI Status">
  <img src="https://img.shields.io/badge/Java-17-%23ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/Spring-3.2-%236DB33F?style=flat-square&logo=spring&logoColor=white" alt="Spring">
  <img src="https://img.shields.io/badge/Angular-17-%23DD0031?style=flat-square&logo=angular&logoColor=white" alt="Angular">
  <img src="https://img.shields.io/badge/TypeScript-5-%23007ACC?style=flat-square&logo=typescript&logoColor=white" alt="TS">
</p>

**Implementação completa do desafio técnico de gestão de benefícios**  
Aplicação resiliente, segura e com alta rastreabilidade de dados

</div>

---

## 🛠️ Tecnologias e Diferenciais

### Backend
- **Spring Boot 3 + Java 17**
- **EJB (Jakarta EE)**: Utilizado para desacoplar a lógica de negócio e garantir transacionalidade
- **Locking Otimista (@Version)**: Proteção nativa contra escrita simultânea (Lost Update)
- **Soft Delete**: Implementado para manter integridade histórica dos dados
- **Swagger/OpenAPI**: Documentação interativa para testes da API
- **H2 Database**: Banco em memória para desenvolvimento e testes

### Frontend
- **Angular 20**: Uso de componentes Standalone e Sinais (Signals) para melhor performance
- **Bootstrap 5**: Interface limpa, responsiva e focada na experiência do usuário (UX)

### 🔄 Integração Contínua (CI)
Este projeto utiliza **GitHub Actions** para garantir a integridade do código. A cada push:
1. O ambiente é preparado com JDK 17 e Node.js 20
2. O Backend é compilado e todos os **Testes de Integração** (incluindo fluxos de banco de dados H2) são executados
3. O Frontend Angular passa pelo processo de Lint e Build de produção

---

## 🚀 Como Executar

### Pré-requisitos
- **JDK 17** ou superior
- **Maven 3.8+**
- **Node.js 20+** e npm

### Instalação e Execução

#### 1️⃣ Clone o repositório
```bash
git clone https://github.com/guilhermevcoskype/desafio-bip.git
cd desafio-bip
```

#### 2️⃣ Execute o Backend
```bash
cd backend-module
mvn spring-boot:run
```
✅ Aguarde a mensagem: `Started Application in X seconds`

#### 3️⃣ Execute o Frontend (em outro terminal)
```bash
cd frontend
npm install
npm start
```

### 🌐 Acessando a Aplicação

Após executar os passos acima:

- 🎨 **Frontend**: http://localhost:4200
- 🔧 **Backend API**: http://localhost:8080
- 📚 **Swagger UI**: http://localhost:8080/swagger-ui.html
- 🗄️ **H2 Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: (deixar em branco)

---

## 📡 Principais Endpoints da API

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/beneficios` | Lista todos os benefícios ativos |
| GET | `/api/beneficios/{id}` | Busca benefício por ID |
| POST | `/api/beneficios` | Cria novo benefício |
| PUT | `/api/beneficios/{id}` | Atualiza benefício existente |
| DELETE | `/api/beneficios/{id}` | Remove benefício (soft delete) |
| POST | `/api/beneficios/transferir` | Transfere valor entre benefícios |

### 📝 Exemplo de Uso

**Criar Benefício:**
```bash
curl -X POST http://localhost:8080/api/beneficios \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Vale Alimentação",
    "descricao": "Benefício mensal",
    "valor": 500.00
  }'
```

**Transferir Valor:**
```bash
curl -X POST http://localhost:8080/api/beneficios/transferir \
  -H "Content-Type: application/json" \
  -d '{
    "origemId": 1,
    "destinoId": 2,
    "valor": 100.00
  }'
```

📖 **Documentação completa**: Acesse o Swagger em http://localhost:8080/swagger-ui.html

---

## 🧪 Executando os Testes

### Backend
```bash
cd backend
mvn test
```

### Frontend
```bash
cd frontend
npm test
```

### Cobertura de Testes
```bash
# Backend
mvn clean verify

# Frontend
npm run test:coverage
```

---

## 🏗️ Decisões de Arquitetura

### 1. Transacionalidade nas Transferências
O método de transferência no EJB e Spring garantem atomicidade: se um débito falhar ou o crédito no destino falhar, a operação é **revertida integralmente**.

### 2. Segurança de Concorrência
Através do campo `@Version`, implementei **Optimistic Locking**. Se dois usuários tentarem editar o mesmo benefício simultaneamente, o sistema dispara um erro `409 Conflict`, evitando **Lost Updates**.

### 3. Soft Delete
Benefícios não são deletados fisicamente do banco. O campo `ativo` permite manter o histórico completo e rastreabilidade de todas as operações.

### 4. CI/CD com GitHub Actions
Pipeline automatizado que executa:
- Build do backend e frontend
- Testes de integração com H2
- Validação de código (lint)
- Garantia de que a branch principal está sempre estável

---

## 🔧 Troubleshooting

### Porta 8080 já está em uso
```bash
# Linux/Mac
lsof -ti:8080 | xargs kill -9

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Erro ao instalar dependências do frontend
```bash
rm -rf node_modules package-lock.json
npm cache clean --force
npm install
```

### Testes falhando
- Certifique-se de que nenhuma instância do backend está rodando
- Execute `mvn clean` antes de `mvn test`

---

## 📖 Documentação Original do Desafio

<details>
<summary><b>🏗️ Desafio Fullstack Integrado (clique para expandir)</b></summary>

### 🚨 Instrução Importante (LEIA ANTES DE COMEÇAR)
❌ NÃO faça fork deste repositório.

Este repositório é fornecido como modelo/base. Para realizar o desafio, você deve:

✅ **Opção correta (obrigatória)**
- Clique em "Use this template" (se este repositório estiver marcado como Template)

OU
- Clone este repositório e crie um NOVO repositório público em sua conta GitHub

📌 O resultado deve ser um repositório próprio, independente deste.

### 🎯 Objetivo
Criar solução completa em camadas (DB, EJB, Backend, Frontend), corrigindo bug em EJB e entregando aplicação funcional.

### 📦 Estrutura
- `db/`: scripts schema e seed
- `ejb-module/`: serviço EJB com bug a ser corrigido
- `backend-module/`: backend Spring Boot
- `frontend/`: app Angular
- `docs/`: instruções e critérios
- `.github/workflows/`: CI

### ✅ Tarefas do candidato
1. Executar db/schema.sql e db/seed.sql
2. Corrigir bug no BeneficioEjbService
3. Implementar backend CRUD + integração com EJB
4. Desenvolver frontend Angular consumindo backend
5. Implementar testes
6. Documentar (Swagger, README)
7. Submeter via fork + PR

### 🐞 Bug no EJB
- Transferência não verifica saldo, não usa locking, pode gerar inconsistência
- Espera-se correção com validações, rollback, locking/optimistic locking

### 📊 Critérios de avaliação
- Arquitetura em camadas (20%)
- Correção EJB (20%)
- CRUD + Transferência (15%)
- Qualidade de código (10%)
- Testes (15%)
- Documentação (10%)
- Frontend (10%)

</details>