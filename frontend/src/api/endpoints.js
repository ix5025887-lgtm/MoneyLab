// Um função por endpoint do contrato (docs/API_CONTRATO.md).
// Se mudar um caminho no backend, mude aqui também.
import { api } from './client.js';

const q = (params) => {
  const s = new URLSearchParams(Object.entries(params).filter(([, v]) => v !== undefined && v !== null && v !== ''));
  const str = s.toString();
  return str ? `?${str}` : '';
};

// Autenticação
export const cadastrar = (dados) => api.post('/auth/cadastro', dados); // { nome, email, senha }
export const login = (dados) => api.post('/auth/login', dados); // { email, senha } -> { token, tipo, usuario }

// Perfil
export const buscarPerfil = () => api.get('/usuarios/me');
export const atualizarPerfil = (dados) => api.put('/usuarios/me', dados); // { nome, metaRendaMensal }

// Contas
export const listarContas = () => api.get('/contas');
export const criarConta = (dados) => api.post('/contas', dados);
export const atualizarConta = (id, dados) => api.put(`/contas/${id}`, dados);
export const excluirConta = (id) => api.del(`/contas/${id}`);

// Categorias
export const listarCategorias = (tipo) => api.get(`/categorias${q({ tipo })}`); // tipo: RECEITA | DESPESA
export const criarCategoria = (dados) => api.post('/categorias', dados);

// Receitas
export const listarReceitas = (mes) => api.get(`/receitas${q({ mes })}`); // mes: AAAA-MM
export const criarReceita = (dados) => api.post('/receitas', dados);
export const excluirReceita = (id) => api.del(`/receitas/${id}`);

// Despesas
export const listarDespesas = (mes) => api.get(`/despesas${q({ mes })}`);
export const criarDespesa = (dados) => api.post('/despesas', dados);
export const marcarDespesaPaga = (id, pago) => api.patch(`/despesas/${id}`, { pago });
export const excluirDespesa = (id) => api.del(`/despesas/${id}`);

// Investimentos
export const listarInvestimentos = () => api.get('/investimentos');
export const criarInvestimento = (dados) => api.post('/investimentos', dados);
export const excluirInvestimento = (id) => api.del(`/investimentos/${id}`);
export const projetarInvestimentos = (meses) => api.get(`/investimentos/projecao${q({ meses })}`);

// Dashboard
export const buscarDashboard = (mes) => api.get(`/dashboard${q({ mes })}`);
