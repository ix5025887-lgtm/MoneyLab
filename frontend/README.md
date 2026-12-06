# MoneyLab — Frontend

React 19 + Vite 7 + React Router. Sem biblioteca de componentes: o visual está em `src/styles.css`.

## Rodar

Precisa de Node.js 20+.

```
cd frontend
npm install
npm run dev:mock   # sem backend: usa um backend falso no navegador (dados no localStorage)
npm run dev        # com o backend Spring Boot em http://localhost:8080
```

Abre em http://localhost:5173.

## Configuração

Copie `.env.example` para `.env.local`:

| Variável | Padrão | Para quê |
|---|---|---|
| `VITE_API_URL` | `http://localhost:8080` | Endereço do backend |
| `VITE_USE_MOCK` | `false` | `true` liga o backend falso (`src/api/mock.js`) |

O contrato da API está em [`../docs/API_CONTRATO.md`](../docs/API_CONTRATO.md).

## Estrutura

```
src/
  api/client.js      fetch + base URL + token JWT + erros (único lugar que fala com o backend)
  api/endpoints.js   uma função por endpoint do contrato
  api/mock.js        backend falso que segue o contrato
  auth/              login, token e usuário logado
  components/        layout e peças reutilizadas
  pages/             Login, Cadastro, Dashboard, Contas, Lancamentos (receitas e despesas), Investimentos, Perfil
  util/format.js     dinheiro em R$, datas, rótulos
```

Para apagar os dados do modo mock: no navegador, F12 → Application → Local Storage → apague `moneylab.mock.db`.
