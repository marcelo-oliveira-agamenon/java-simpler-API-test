# Digital Bank API

API REST para banco digital com transferências entre contas e consulta de movimentações financeiras, construída com Spring Boot e Java 21.

---

## Como Rodar o Projeto

### Pré-requisitos

- **Java 21+** — [Download](https://adoptium.net/)
- **Maven 3.9+** — [Download](https://maven.apache.org/download.cgi)

> **Extensões VS Code necessárias:**
>
> - Extension Pack for Java (Microsoft)
> - Spring Boot Extension Pack (VMware)

---

### 1. Clonar e entrar na pasta

```bash
git clone
cd digital-bank
```

### 2. Rodar a aplicação

```bash
./mvnw spring-boot:run
```

Ou no Windows:

```cmd
mvnw.cmd spring-boot:run
```

A aplicação sobe em: **http://localhost:8080**

### 3. Rodar os testes

```bash
./mvnw test
```

---

## Acessando as interfaces

| Recurso      | URL                                   |
| ------------ | ------------------------------------- |
| Swagger UI   | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/api-docs        |
| H2 Console   | http://localhost:8080/h2-console      |

**H2 Console** (banco em memória):

- JDBC URL: `jdbc:h2:mem:digitalbankdb`
- User: `sa`
- Password: _(vazio)_

---

## Contas Pré-Carregadas

| ID  | Nome         | Saldo       |
| --- | ------------ | ----------- |
| 1   | Alice Silva  | R$ 5.000,00 |
| 2   | Bruno Costa  | R$ 3.000,00 |
| 3   | Carla Mendes | R$ 1.500,00 |
| 4   | Diego Santos | R$ 8.000,00 |
| 5   | Eva Oliveira | R$ 2.500,00 |

---

## Endpoints da API

### Contas

| Método | Endpoint             | Descrição              |
| ------ | -------------------- | ---------------------- |
| `POST` | `/api/accounts`      | Criar nova conta       |
| `GET`  | `/api/accounts`      | Listar todas as contas |
| `GET`  | `/api/accounts/{id}` | Buscar conta por ID    |

### Transferências

| Método | Endpoint                                | Descrição                            |
| ------ | --------------------------------------- | ------------------------------------ |
| `POST` | `/api/transactions/transfer`            | Realizar transferência               |
| `GET`  | `/api/transactions`                     | Listar todas as transferências       |
| `GET`  | `/api/transactions/account/{accountId}` | Histórico de movimentações por conta |

### Exemplos de Requisição

**Criar conta:**

```json
POST /api/accounts
{
  "name": "João da Silva",
  "initialBalance": 1000.00
}
```

**Realizar transferência:**

```json
POST /api/transactions/transfer
{
  "senderId": 1,
  "receiverId": 2,
  "amount": 150.00
}
```

---

## Decisões de Design e Arquitetura

### Arquitetura em Camadas

O projeto segue a arquitetura em camadas clássica do Spring:

```
Controller → Service → Repository → Database
```

- **Controller:** recebe e valida a requisição HTTP, delega ao Service
- **Service:** contém toda a regra de negócio
- **Repository:** abstração de acesso a dados via Spring Data JPA
- **Model:** entidades JPA mapeadas para o banco
- **DTO:** objetos de entrada/saída da API (sem expor entidades diretamente)
- **Exception:** exceções de domínio com handler global (`@RestControllerAdvice`)

### Controle de Concorrência

Para suportar alta concorrência nas transferências:

- **Pessimistic Write Lock** na consulta das contas (`SELECT ... FOR UPDATE`), impedindo que duas transações simultâneas leiam o mesmo saldo e o modifiquem de forma inconsistente.
- **Ordenação de lock por ID:** os locks são adquiridos sempre na mesma ordem (menor ID primeiro), evitando _deadlock_ quando dois requests simultâneos tentam transferir entre as mesmas contas em sentidos opostos.
- **@Transactional** garante atomicidade: ou toda a operação é concluída, ou nada é persistido.

### Banco de Dados

**H2 em memória** foi escolhido por simplicidade e portabilidade — zero configuração externa para rodar o projeto. Em produção, bastaria trocar para PostgreSQL ou MySQL nas propriedades.

### Notificações

Implementadas via `NotificationService` com logs estruturados (simulando envio real). Em produção, seria substituído por integração com serviço de e-mail/SMS/push (ex: AWS SES, Twilio), idealmente de forma assíncrona com `@Async` ou fila de mensagens.

### Validação e Erros

- Bean Validation (`@Valid`) nos DTOs de entrada
- Handler global com respostas padronizadas em JSON
- Exceções de domínio tipadas (`AccountNotFoundException`, `InsufficientBalanceException`, `SameAccountTransferException`)

### Testes

Testes unitários com **JUnit 5 + Mockito**, cobrindo:

- Fluxo feliz de transferência
- Transferência para mesma conta
- Saldo insuficiente
- Conta não encontrada
- Criação e busca de contas
- Operações de débito/crédito no modelo

---

## Stack

| Tecnologia        | Versão                         |
| ----------------- | ------------------------------ |
| Java              | 21                             |
| Spring Boot       | 3.2.5                          |
| Spring Data JPA   | 3.2.5                          |
| H2 Database       | Runtime                        |
| SpringDoc OpenAPI | 2.5.0                          |
| Lombok            | Latest                         |
| JUnit 5 + Mockito | (via spring-boot-starter-test) |
| Maven             | 3.9+                           |
