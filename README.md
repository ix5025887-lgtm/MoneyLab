# MoneyLab

App de finanças pessoais: backend Java (Spring Boot + MySQL) e frontend React.

## O que precisa ter instalado

- Java 17 ou mais novo
- MySQL Server rodando em `localhost:3306`
- Node.js 20 ou mais novo (para o frontend)

## 1. Banco de dados

Só precisa do MySQL ligado e da senha do usuário `root`.
O banco `moneylab` e as tabelas são criados sozinhos quando o backend sobe,
e as categorias padrão (Salário, Alimentação, Moradia...) também.

Se você usa outro usuário do MySQL, troque o `DB_USER` abaixo.

## 2. Backend (terminal 1, na pasta do projeto)

PowerShell:

```
$env:DB_PASSWORD="sua_senha_do_mysql"
.\mvnw.cmd spring-boot:run
```

Pronto quando aparecer `Started MoneyLabApplication`. O backend fica em http://localhost:8080.

No IntelliJ: rode a classe `MoneyLabApplication` e coloque `DB_PASSWORD=sua_senha_do_mysql`
em *Run > Edit Configurations > Environment variables*.

Testes dos cálculos (não precisam do banco): `.\mvnw.cmd test -Dtest=RegrasDeNegocioTest`

## 3. Frontend (terminal 2)

```
cd frontend
copy .env.example .env.local
npm install
npm run dev
```

Abra http://localhost:5173, crie uma conta em "Cadastro" e faça login.
(`npm run dev:mock` abre o front com dados falsos, sem precisar do backend.)

## Onde está cada coisa

```
src/main/java/dev/projetoicaro/moneyLab
 ├── model          entidades (Usuario, Categoria, Contas/, Transacoes/, Investimentos/)
 ├── interfaces     Rentavel e Tributavel
 ├── repository     acesso ao banco (Spring Data JPA)
 ├── service        regras de negócio
 ├── controller     endpoints REST (lista completa em docs/API_CONTRATO.md)
 ├── dto            o que entra e sai em JSON (nunca devolve a senha)
 ├── exception      erros e o TratadorDeErros (transforma exceção em resposta JSON)
 └── config         segurança (login com token JWT, BCrypt, CORS) e categorias padrão
```

## Problemas comuns

- `Access denied for user 'root'`: a senha em `DB_PASSWORD` está errada.
- `Communications link failure`: o MySQL não está ligado.
- Front diz "Não foi possível falar com o backend": o backend não está rodando na porta 8080.
- Depois de 8 horas o login expira e o front volta para a tela de login. É normal.
