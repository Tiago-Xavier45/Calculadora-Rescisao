# Calculadora de Rescisão Trabalhista

Projeto completo com **Spring Boot (Maven)** no backend e **React + Vite** no frontend.

---

## Estrutura

```
rescisao-project/
├── backend/          ← Spring Boot + Maven
└── frontend/         ← React + Vite
```

---

## Backend — Spring Boot

### Pré-requisitos
- Java 17+
- Maven 3.8+

### Rodar

```bash
cd backend
./mvnw spring-boot:run
# ou: mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

### Endpoint principal

```
POST /api/rescisao/calcular
Content-Type: application/json
```

#### Exemplo de body

```json
{
  "tipoRescisao": "SEM_JUSTA_CAUSA",
  "tipoAviso": "INDENIZADO",
  "dataAdmissao": "2021-03-01",
  "dataDemissao": "2024-04-28",
  "salarioBruto": 5000.00,
  "feriasvencidas": 0,
  "bancoHoras": 0,
  "horasExtras": 0
}
```

#### Valores de `tipoRescisao`
| Valor             | Descrição              |
|-------------------|------------------------|
| SEM_JUSTA_CAUSA   | Demissão sem justa causa |
| POR_JUSTA_CAUSA   | Demissão por justa causa |
| ACORDO_MUTUO      | Rescisão por acordo mútuo (art. 484-A CLT) |
| PEDIDO_DEMISSAO   | Pedido de demissão pelo empregado |

#### Valores de `tipoAviso`
| Valor       | Descrição                    |
|-------------|------------------------------|
| TRABALHADO  | Aviso prévio cumprido        |
| INDENIZADO  | Aviso pago em dinheiro       |
| SEM_AVISO   | Sem aviso prévio             |

---

## Frontend — React + Vite

### Pré-requisitos
- Node.js 18+

### Rodar

```bash
cd frontend
npm install
npm run dev
```

Acesse `http://localhost:5173`. O proxy do Vite encaminha `/api/*` para o backend automaticamente.

---

## Regras de negócio implementadas (CLT)

- **Saldo de salário** — dias trabalhados no mês da demissão
- **Aviso prévio indenizado** — apenas em SEM_JUSTA_CAUSA/ACORDO_MUTUO com INDENIZADO
- **Férias proporcionais + 1/3** — proporcional ao tempo de serviço
- **Férias vencidas + 1/3** — mantidas em todas as modalidades
- **13º proporcional** — perdido na justa causa
- **Multa FGTS** — 40% sem justa causa / 20% acordo mútuo
- **Horas extras** — calculadas a 150% do valor da hora
- **Banco de horas** — valor simples da hora
- **INSS** — tabela progressiva 2024
- **IRRF** — tabela progressiva 2024
- **Flags** — saque FGTS e seguro-desemprego

---

## Tecnologias

| Camada   | Tecnologia |
|----------|------------|
| Backend  | Java 17, Spring Boot 3.2, Lombok, Bean Validation |
| Build    | Maven 3.8 |
| Frontend | React 18, Vite 5, CSS Modules |
