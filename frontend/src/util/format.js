const brl = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

// Valores chegam do backend como número JSON (BigDecimal com 2 casas).
export const dinheiro = (v) => (v === null || v === undefined ? '—' : brl.format(Number(v)));

export const dataBR = (iso) => {
  if (!iso) return '—';
  const [a, m, d] = iso.slice(0, 10).split('-');
  return `${d}/${m}/${a}`;
};

export const mesAtual = () => new Date().toISOString().slice(0, 7); // AAAA-MM
export const hojeISO = () => new Date().toISOString().slice(0, 10); // AAAA-MM-DD

export const nomeMes = (mes) => {
  const [a, m] = mes.split('-').map(Number);
  const s = new Date(a, m - 1, 1).toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' });
  return s.charAt(0).toUpperCase() + s.slice(1);
};

// Converte o texto de um <input> para número com 2 casas (ou null se vazio).
export const paraNumero = (texto) => {
  if (texto === '' || texto === null || texto === undefined) return null;
  const n = Number(String(texto).replace(',', '.'));
  return Number.isFinite(n) ? Math.round(n * 100) / 100 : NaN;
};

export const ROTULOS = {
  CORRENTE: 'Conta corrente',
  POUPANCA: 'Poupança',
  FIXA: 'Renda fixa (salário)',
  EXTRA: 'Renda extra',
  CDB: 'CDB',
  LCI_LCA: 'LCI / LCA',
  TESOURO: 'Tesouro Direto',
  ACAO: 'Ações',
};
