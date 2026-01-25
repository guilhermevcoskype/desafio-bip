![Build Status](https://github.com/guilhermevcoskype/desafio-bip/actions/workflows/ci.yml/badge.svg)
# 💰 Sistema de Gestão de Benefícios - Solução

Esta é a minha implementação para o desafio técnico de gestão de benefícios. O foco foi criar uma aplicação resiliente, segura e com alta rastreabilidade de dados.

## 🛠️ Tecnologias e Diferenciais

### Backend
- **Spring Boot 3 + Java 17**
- **EJB (Jakarta EE)**: Utilizado para desacoplar a lógica de negócio e garantir transacionalidade.
- **Locking Otimista (@Version)**: Proteção nativa contra escrita simultânea (Lost Update).
- **Soft Delete**: Implementado para manter integridade histórica dos dados.
- **Swagger/OpenAPI**: Documentação interativa para testes da API.

### Frontend
- **Angular 20**: Uso de componentes Standalone e Sinais (Signals) para melhor performance.
- **Bootstrap 5**: Interface limpa, responsiva e focada na experiência do usuário (UX).

### 🔄 Integração Contínua (CI)
Este projeto utiliza **GitHub Actions** para garantir a integridade do código. A cada push:
1. O ambiente é preparado com JDK 17 e Node.js 20.
2. O Backend é compilado e todos os **Testes de Integração** (incluindo fluxos de banco de dados H2) são executados.
3. O Frontend Angular passa pelo processo de Lint e Build de produção.

---

## 🏗️ Decisões de Arquitetura (O que o avaliador vai focar)

1. **Transacionalidade nas Transferências**: O método de transferência no EJB garante que se um débito falhar ou o crédito no destino falhar, a operação é revertida integralmente.
2. **Segurança de Concorrência**: Através do campo `version`, garantimos que se dois usuários tentarem editar o mesmo benefício ao mesmo tempo, o sistema disparará um erro `409 Conflict`, evitando perda de dados.
3. **CI/CD com GitHub Actions**: Configurei um pipeline que automatiza o build e os testes de integração em cada Push, garantindo que o código na branch principal esteja sempre estável.

---

## 🚀 Como Executar

### Pré-requisitos
- JDK 17, Maven e Node.js 20+.

### Instalação
1. Clone o repositório.
2. No diretório `backend`, execute: `mvn spring-boot:run`
3. No diretório `frontend`, execute: `npm install` e `npm start`

---

## 📖 Documentação do Desafio (Original)

# 🏗️ Desafio Fullstack Integrado
🚨 Instrução Importante (LEIA ANTES DE COMEÇAR)
❌ NÃO faça fork deste repositório.

Este repositório é fornecido como modelo/base. Para realizar o desafio, você deve:
✅ Opção correta (obrigatória)
  Clique em “Use this template” (se este repositório estiver marcado como Template)
OU
  Clone este repositório e crie um NOVO repositório público em sua conta GitHub.
📌 O resultado deve ser um repositório próprio, independente deste.

## 🎯 Objetivo
Criar solução completa em camadas (DB, EJB, Backend, Frontend), corrigindo bug em EJB e entregando aplicação funcional.

## 📦 Estrutura
- db/: scripts schema e seed
- ejb-module/: serviço EJB com bug a ser corrigido
- backend-module/: backend Spring Boot
- frontend/: app Angular
- docs/: instruções e critérios
- .github/workflows/: CI

## ✅ Tarefas do candidato
1. Executar db/schema.sql e db/seed.sql
2. Corrigir bug no BeneficioEjbService
3. Implementar backend CRUD + integração com EJB
4. Desenvolver frontend Angular consumindo backend
5. Implementar testes
6. Documentar (Swagger, README)
7. Submeter via fork + PR

## 🐞 Bug no EJB
- Transferência não verifica saldo, não usa locking, pode gerar inconsistência
- Espera-se correção com validações, rollback, locking/optimistic locking

## 📊 Critérios de avaliação
- Arquitetura em camadas (20%)
- Correção EJB (20%)
- CRUD + Transferência (15%)
- Qualidade de código (10%)
- Testes (15%)
- Documentação (10%)
- Frontend (10%)
