# MoneyLab — Contrato da API REST

Este documento diz **exatamente** o que o frontend (`frontend/`) chama no backend Spring Boot.
Se o backend responder do jeito descrito aqui, o front funciona sem mudar nada.
Se você quiser mudar um caminho ou um campo, mude também em `frontend/src/api/endpoints.js`.

- Base URL padrão: `http://localhost:8080` (o front lê de `VITE_API_URL`).
- Front em desenvolvimento: `http://localhost:5173`.
- O arquivo `frontend/src/api/mock.js` é um "backend de mentira" que segue este contrato.
  Na dúvida sobre um detalhe, ele mostra o comportamento esperado.

---

## 1. Convenções gerais

| Assunto | Regra |
|---|---|
| Formato | JSON (`Content-Type: application/json`) na ida e na volta |
| Nomes de campo | `camelCase` no JSON (`metaRendaMensal`, `contaId`). No banco continua `snake_case`, via `@Column(name = "...")` |
| Dinheiro | `BigDecimal` no Java, `DECIMAL(12,2)` no banco, **número JSON com 2 casas** (`1500.00`). Use `setScale(2, RoundingMode.HALF_EVEN)` antes de devolver. O front envia números como `1500` ou `650.4` |
| Taxas | Percentual ao ano como número: `12.5` = 12,5% a.a. |
| Datas | `LocalDate` → `"2026-12-06"`. Data e hora: `LocalDateTime` → `"2026-12-06T14:30:00"` (padrão do Spring Boot) |
| Mês | Parâmetro `mes` no formato `AAAA-MM` (ex.: `2026-12`). Em Java: `YearMonth.parse(mes)` |
| Enums | Texto em maiúsculas: `CORRENTE`, `POUPANCA`, `FIXA`, `EXTRA`, `RECEITA`, `DESPESA`, `CDB`, `TESOURO`, `LCI_LCA`, `ACAO` |
| IDs | Número (`Long`) |
| Nunca devolver | `senhaHash` / `senha_hash` nem qualquer dado de outro usuário |

**Use DTOs** (records Java) para entrada e saída. Não receba nem devolva a `@Entity` direto:
é isso que hoje faz o `POST /usuario` devolver o hash da senha.

### 1.1 Formato de erro

Todo erro (4xx) devolve este corpo. O front mostra `mensagem` e, se existir, marca cada campo de `campos`:

```json
{
  "mensagem": "Dados inválidos.",
  "campos": { "email": "E-mail inválido.", "senha": "A senha precisa ter pelo menos 6 caracteres." }
}
```

`campos` é opcional. Dica: um `@RestControllerAdvice` com `@ExceptionHandler` para
`MethodArgumentNotValidException` (400), uma exceção sua de "não encontrado" (404), "conflito" (409)
e "regra de negócio" (422).

### 1.2 Códigos de status usados

| Status | Quando |
|---|---|
| `200 OK` | Leitura ou alteração com corpo de resposta |
| `201 Created` | Criação (`POST`) — devolve o objeto criado |
| `204 No Content` | Exclusão (`DELETE`) — sem corpo |
| `400 Bad Request` | Validação (`@Valid`, `@NotBlank`, `@Positive` …) |
| `401 Unauthorized` | Sem token, token inválido/expirado, ou login com senha errada |
| `404 Not Found` | Recurso não existe **ou é de outro usuário** (não revele que existe) |
| `409 Conflict` | E-mail já cadastrado; excluir conta que tem lançamentos |
| `422 Unprocessable Entity` | Regra de negócio: saldo insuficiente (poupança negativa ou passou do cheque especial) |

---

## 2. Autenticação (o front assume **JWT**)

Por que JWT: o front e o back rodam em portas diferentes; com token no cabeçalho não há cookie,
sessão nem CSRF para configurar. É o caminho mais simples para começar com Spring Security.

Fluxo:
1. `POST /auth/login` devolve um `token`.
2. O front guarda o token e manda em **toda** requisição seguinte:
   `Authorization: Bearer <token>`
3. O backend valida o token num filtro (`OncePerRequestFilter`), descobre o usuário (pelo `subject`
   = id ou e-mail) e usa esse usuário em todas as consultas. **Nunca** confie num `usuarioId` vindo do corpo.
4. Se o token faltar, for inválido ou expirar → `401`. O front então volta para a tela de login.

Sugestões:
- Dependências: `spring-boot-starter-security` + uma biblioteca JWT (a mais usada em tutoriais é a
  `io.jsonwebtoken:jjwt`; use a versão atual dela).
- Senha com `BCryptPasswordEncoder` (pede a especificação).
- Validade do token: algumas horas (ex.: 8 h). Sem refresh token no MVP.
- Rotas públicas: `POST /auth/cadastro`, `POST /auth/login` e `OPTIONS /**` (pré-voo do CORS). Todo o resto autenticado.
- Segredo do JWT em variável de ambiente (ex.: `JWT_SECRET`), nunca no código.

---

## 3. Endpoints

Legenda: 🔓 público · 🔒 exige `Authorization: Bearer <token>`

### 3.1 Autenticação e perfil

#### 🔓 `POST /auth/cadastro`
Requisição:
```json
{ "nome": "Ícaro", "email": "icaro@email.com", "senha": "segredo1" }
```
Regras: nome obrigatório; e-mail válido e único; senha com no mínimo 6 caracteres; salvar `BCrypt(senha)`.
Resposta `201` (objeto **Usuario**):
```json
{ "id": 1, "nome": "Ícaro", "email": "icaro@email.com", "metaRendaMensal": null, "criadoEm": "2026-12-06T14:30:00" }
```
Erros: `400` (validação), `409` (e-mail já cadastrado).

#### 🔓 `POST /auth/login`
Requisição:
```json
{ "email": "icaro@email.com", "senha": "segredo1" }
```
Resposta `200`:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "usuario": { "id": 1, "nome": "Ícaro", "email": "icaro@email.com", "metaRendaMensal": null, "criadoEm": "2026-12-06T14:30:00" }
}
```
Erro: `401` com `{ "mensagem": "E-mail ou senha inválidos." }` (a mesma mensagem para e-mail inexistente e senha errada).

#### 🔒 `GET /usuarios/me`
Devolve o **Usuario** dono do token (`200`). O front chama ao abrir a página para saber se o token ainda vale.

#### 🔒 `PUT /usuarios/me`
Requisição (`metaRendaMensal` pode ser `null` = sem meta):
```json
{ "nome": "Ícaro Silva", "metaRendaMensal": 7000.00 }
```
Resposta `200`: **Usuario** atualizado. Erro `400` se nome vazio ou meta negativa.

> Mapeamento com a entidade atual: `renda_mensal_base` → `metaRendaMensal`; `data_criacao` → `criadoEm`.

### 3.2 Contas

Objeto **Conta**:
```json
{ "id": 10, "nome": "Nubank", "tipo": "CORRENTE", "saldo": 1200.00, "limiteChequeEspecial": 500.00 }
```
`limiteChequeEspecial` é `null` quando `tipo` = `POUPANCA`.

| Método e caminho | Corpo | Resposta |
|---|---|---|
| 🔒 `GET /contas` | — | `200` lista de **Conta** do usuário |
| 🔒 `POST /contas` | `{ "nome": "Nubank", "tipo": "CORRENTE", "saldoInicial": 1200.00, "limiteChequeEspecial": 500.00 }` | `201` **Conta** |
| 🔒 `PUT /contas/{id}` | `{ "nome": "Nubank PF", "tipo": "CORRENTE", "limiteChequeEspecial": 800.00 }` | `200` **Conta** |
| 🔒 `DELETE /contas/{id}` | — | `204` |

Regras:
- `tipo` define a subclasse: `CORRENTE` → `ContaCorrente`, `POUPANCA` → `ContaPoupanca`.
- `saldoInicial` padrão `0`; poupança não pode começar negativa (`400`).
- O `PUT` não muda `tipo` nem `saldo` (o saldo só muda por receitas e despesas).
- `DELETE` de conta com lançamentos → `409`.

### 3.3 Categorias

Objeto **Categoria**: `{ "id": 6, "nome": "Alimentação", "tipo": "DESPESA", "padrao": true }`
(`padrao` = `true` quando `usuario_id` é nulo, ou seja, categoria do sistema).

| Método e caminho | Corpo | Resposta |
|---|---|---|
| 🔒 `GET /categorias?tipo=DESPESA` | — | `200` categorias padrão + as do usuário. `tipo` (`RECEITA`/`DESPESA`) é opcional |
| 🔒 `POST /categorias` | `{ "nome": "Pets", "tipo": "DESPESA" }` | `201` **Categoria** (o front ainda não usa, mas já está previsto) |

Carga inicial sugerida (`usuario_id` nulo), a mesma do mock:
- RECEITA: Salário, Freelance, Vendas, Bônus, Outras receitas
- DESPESA: Alimentação, Moradia, Transporte, Lazer, Saúde, Educação, Outras despesas

### 3.4 Receitas

Objeto **Receita**:
```json
{
  "id": 101, "descricao": "Salário", "valor": 5000.00, "data": "2026-12-05",
  "subtipo": "FIXA",
  "conta": { "id": 10, "nome": "Nubank" },
  "categoria": { "id": 1, "nome": "Salário" }
}
```

| Método e caminho | Corpo | Resposta |
|---|---|---|
| 🔒 `GET /receitas?mes=2026-12` | — | `200` receitas do mês, mais recentes primeiro. Sem `mes` = todas |
| 🔒 `POST /receitas` | `{ "descricao": "Salário", "valor": 5000.00, "data": "2026-12-05", "subtipo": "FIXA", "contaId": 10, "categoriaId": 1 }` | `201` **Receita** |
| 🔒 `DELETE /receitas/{id}` | — | `204` |

Regras:
- `valor > 0`; `subtipo` = `FIXA` (salário) ou `EXTRA` (freelance, vendas, bônus).
- Conta precisa ser do usuário; categoria precisa ser padrão ou do usuário **e** do tipo `RECEITA` (senão `400` com `campos.contaId`/`campos.categoriaId`).
- Ao criar: `conta.depositar(valor)` e salvar transação e conta **na mesma transação** (`@Transactional`).
- Ao excluir: desfazer o efeito (`conta.sacar(valor)`); se isso deixar a poupança negativa → `422`.

### 3.5 Despesas

Objeto **Despesa**: igual à Receita, mas com `"pago": true` no lugar de `subtipo`.

| Método e caminho | Corpo | Resposta |
|---|---|---|
| 🔒 `GET /despesas?mes=2026-12` | — | `200` despesas do mês, mais recentes primeiro |
| 🔒 `POST /despesas` | `{ "descricao": "Mercado", "valor": 650.40, "data": "2026-12-06", "pago": true, "contaId": 10, "categoriaId": 6 }` | `201` **Despesa** |
| 🔒 `PATCH /despesas/{id}` | `{ "pago": false }` | `200` **Despesa** |
| 🔒 `DELETE /despesas/{id}` | — | `204` |

Regras:
- Ao criar: `conta.sacar(valor)`. `ContaCorrente` deixa o saldo ir até `-limiteChequeEspecial`;
  `ContaPoupanca` nunca fica negativa. Se o saque falhar → `422` com uma mensagem clara, por exemplo
  `{ "mensagem": "Saldo insuficiente: a conta poupança não pode ficar negativa." }`. Nada é salvo nesse caso.
- O saque acontece ao lançar, esteja `pago` true ou false (`pago` é só uma marcação).
- Ao excluir: `conta.depositar(valor)` para devolver o dinheiro.

### 3.6 Investimentos

Objeto **Investimento**:
```json
{ "id": 200, "nomeAtivo": "CDB Banco X", "tipoAtivo": "CDB", "valorAplicado": 10000.00,
  "taxaRendimentoAnual": 12.5, "dataAplicacao": "2026-12-06" }
```
`tipoAtivo`: `CDB`, `TESOURO` (renda fixa tributada), `LCI_LCA` (renda fixa isenta), `ACAO` (tributada).

| Método e caminho | Corpo | Resposta |
|---|---|---|
| 🔒 `GET /investimentos` | — | `200` lista de **Investimento** |
| 🔒 `POST /investimentos` | `{ "nomeAtivo": "CDB Banco X", "tipoAtivo": "CDB", "valorAplicado": 10000.00, "taxaRendimentoAnual": 12.5, "dataAplicacao": "2026-12-06" }` | `201` **Investimento** |
| 🔒 `DELETE /investimentos/{id}` | — | `204` |
| 🔒 `GET /investimentos/projecao?meses=12` | — | `200` **Projecao** (abaixo) |

O investimento **não** debita de nenhuma conta no MVP (é só um cadastro para projeção).

**Projecao** — é aqui que entram as interfaces `Rentavel` e `Tributavel`. Monte uma
`List<Rentavel>` com os investimentos do usuário **e** as contas poupança com saldo > 0, e para cada item
chame `calcularRendimentoProjetado(meses)`; se o item for `instanceof Tributavel`, chame `calcularImposto()`.
```json
{
  "meses": 12,
  "itens": [
    { "origem": "INVESTIMENTO", "id": 200, "nome": "CDB Banco X", "tipo": "CDB", "valorAtual": 10000.00,
      "taxaRendimentoAnual": 12.5, "rendimentoProjetado": 1250.00, "imposto": 187.50, "valorFinal": 11062.50 },
    { "origem": "CONTA_POUPANCA", "id": 11, "nome": "Poupança Caixa", "tipo": "POUPANCA", "valorAtual": 3000.00,
      "taxaRendimentoAnual": 6.17, "rendimentoProjetado": 185.10, "imposto": null, "valorFinal": 3185.10 }
  ],
  "totalAtual": 13000.00,
  "totalRendimento": 1435.10,
  "totalImposto": 187.50,
  "totalFinal": 14247.60
}
```
- `imposto` = `null` para isentos (poupança, LCI/LCA). O front mostra "Isento".
- `valorFinal = valorAtual + rendimentoProjetado − (imposto ou 0)`.
- `meses` entre 1 e 600 (`400` fora disso). O front pede 6, 12, 24 ou 60.
- A fórmula é decisão do backend. O mock usa juros compostos
  `valor × ((1 + taxa/100)^(meses/12) − 1)`, poupança a 6,17% a.a. e 15% de imposto sobre o rendimento
  para CDB/Tesouro/Ações. Pode usar outra (ex.: tabela regressiva do IR), o front só exibe.

### 3.7 Dashboard (resumo do mês)

#### 🔒 `GET /dashboard?mes=2026-12`
Sem `mes` = mês atual. Resposta `200`:
```json
{
  "mes": "2026-12",
  "saldoConsolidado": 7339.60,
  "totalReceitas": 5800.00,
  "totalDespesas": 2660.40,
  "balanco": 3139.60,
  "metaRendaMensal": 7000.00,
  "gastosPorCategoria": [
    { "categoriaId": 7, "categoria": "Moradia", "total": 1800.00 },
    { "categoriaId": 6, "categoria": "Alimentação", "total": 650.40 }
  ]
}
```
- `saldoConsolidado`: soma do `saldo` de **todas** as contas (não depende do mês).
- `totalReceitas` / `totalDespesas`: somas do mês.
- `balanco`: percorra a `List<Transacao>` do mês somando `calcularImpactoNoSaldo()` (polimorfismo; sem `if` por tipo).
- `gastosPorCategoria`: só despesas do mês, agrupadas, **do maior para o menor**.
- `metaRendaMensal`: a meta do perfil (ou `null`).

---

## 4. O que fazer no backend para ligar o front

### 4.1 CORS
O navegador bloqueia chamadas de `localhost:5173` para `localhost:8080` se o backend não permitir.
Libere a origem do front para todos os métodos usados e o cabeçalho `Authorization`:

```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```
Com Spring Security, ative também na cadeia de filtros: `http.cors(Customizer.withDefaults())`
e desligue CSRF (`http.csrf(csrf -> csrf.disable())`), já que a API usa token e não cookie.
Deixe a sessão `STATELESS`.

Sintoma de CORS faltando: o front mostra "Não foi possível falar com o backend… O CORS está liberado?"
e o console do navegador (F12) cita *CORS policy*.

### 4.2 Apontar o front para o backend
Em `frontend/`, crie `.env.local` (copie de `.env.example`):
```
VITE_API_URL=http://localhost:8080
VITE_USE_MOCK=false
```
Reinicie o `npm run dev` depois de mudar o `.env.local`.

### 4.3 Rodar os dois
```
# terminal 1, na raiz do projeto
mvnw.cmd spring-boot:run          # backend em http://localhost:8080

# terminal 2
cd frontend
npm install                       # só na primeira vez
npm run dev                       # front em http://localhost:5173 usando o backend
npm run dev:mock                  # ou: front sem backend (dados falsos no navegador)
```
Precisa de Node.js 20 ou mais novo.

### 4.4 Testar endpoint por endpoint
Cada tela só depende dos próprios endpoints. Dá para ir ligando aos poucos:

| Tela | Endpoints que ela usa |
|---|---|
| Cadastro / Login | `POST /auth/cadastro`, `POST /auth/login`, `GET /usuarios/me` |
| Perfil | `GET` e `PUT /usuarios/me` |
| Contas | `/contas` (GET, POST, PUT, DELETE) |
| Receitas | `/receitas`, `GET /contas`, `GET /categorias?tipo=RECEITA` |
| Despesas | `/despesas`, `GET /contas`, `GET /categorias?tipo=DESPESA` |
| Investimentos | `/investimentos`, `/investimentos/projecao` |
| Resumo do mês | `GET /dashboard` |

O login é o primeiro: sem ele nenhuma outra tela abre com o backend real.
Enquanto isso, use `npm run dev:mock` para ver as outras.

---

## 5. Checklist do backend (na ordem recomendada pela especificação)

**Etapa 0 — arrumar o que já existe**
- [ ] Ativar `@EnableJpaAuditing` (sem ele o `@CreatedDate` não preenche e o cadastro falha).
- [ ] `Usuario`: atributos em camelCase (`senhaHash`, `rendaMensalBase`, `criadoEm`) com `@Column(name = "...")`; `@Table(name = "usuarios")`.
- [ ] Criar `@RestControllerAdvice` com o formato de erro da seção 1.1.

**Etapa 1 — domínio e testes** (sem banco ainda)
- [ ] `Conta` abstrata com `depositar` e `sacar` abstrato; `ContaCorrente` (cheque especial) e `ContaPoupanca` (nunca negativa).
- [ ] `Transacao` abstrata com `calcularImpactoNoSaldo()`; `Receita` (`subtipo` FIXA/EXTRA, positivo) e `Despesa` (`pago`, negativo).
- [ ] Interfaces `Rentavel` e `Tributavel`; investimentos (renda fixa e ações) e `ContaPoupanca` implementando `Rentavel`; só os tributados implementando `Tributavel`.
- [ ] Testes JUnit de: impacto no saldo, saque com e sem limite, poupança bloqueando negativo, rendimento e imposto.

**Etapa 2 — banco**
- [ ] Mapear `contas` (herança `SINGLE_TABLE` com `tipo_conta`), `categorias`, `transacoes` (`SINGLE_TABLE` com `tipo_transacao`), `investimentos`. Dinheiro em `@Column(precision = 12, scale = 2)`.
- [ ] Carga das categorias padrão (`data.sql` ou um `CommandLineRunner`).

**Etapa 3 — repositórios**
- [ ] `ContaRepository`, `CategoriaRepository`, `TransacaoRepository` (buscar por usuário e intervalo de datas), `InvestimentoRepository`. Toda busca filtra pelo usuário.

**Etapa 4 — serviços**
- [ ] `AuthService`: cadastro com BCrypt, login gerando JWT.
- [ ] Spring Security + filtro JWT + CORS (seção 4.1). Rotas públicas só `/auth/**`.
- [ ] `FinanceiroService`: lançar receita/despesa (`@Transactional`, atualiza saldo), excluir desfazendo o saldo, dashboard e projeção.

**Etapa 5 — controllers REST** (seção 3), com DTOs e `@Valid`
- [ ] `AuthController` (`/auth/cadastro`, `/auth/login`) e `UsuarioController` (`/usuarios/me`). Remover o `GET /usuario` que lista todos os usuários com hash.
- [ ] `ContaController`, `CategoriaController`, `ReceitaController`, `DespesaController`.
- [ ] `InvestimentoController` (incluindo `/projecao`) e `DashboardController`.
- [ ] Testar cada tela do front com `VITE_USE_MOCK=false`.
