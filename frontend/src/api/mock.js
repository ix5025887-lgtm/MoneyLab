// Backend FALSO, só para desenvolvimento (VITE_USE_MOCK=true).
// Ele imita o contrato de docs/API_CONTRATO.md e guarda os dados no localStorage.
// As regras aqui são simplificadas: as regras de verdade são do backend Java.

const DB_KEY = 'moneylab.mock.db';
const TAXA_POUPANCA_ANUAL = 6.17; // % a.a., só para a simulação
const ALIQUOTA_IR = 15; // %, simplificação para CDB e Ações

const CATEGORIAS_PADRAO = [
  ['Salário', 'RECEITA'],
  ['Freelance', 'RECEITA'],
  ['Vendas', 'RECEITA'],
  ['Bônus', 'RECEITA'],
  ['Outras receitas', 'RECEITA'],
  ['Alimentação', 'DESPESA'],
  ['Moradia', 'DESPESA'],
  ['Transporte', 'DESPESA'],
  ['Lazer', 'DESPESA'],
  ['Saúde', 'DESPESA'],
  ['Educação', 'DESPESA'],
  ['Outras despesas', 'DESPESA'],
];

function novoBanco() {
  return {
    seq: 100,
    usuarios: [],
    contas: [],
    categorias: CATEGORIAS_PADRAO.map(([nome, tipo], i) => ({ id: i + 1, usuarioId: null, nome, tipo })),
    transacoes: [],
    investimentos: [],
  };
}
function load() {
  const raw = localStorage.getItem(DB_KEY);
  return raw ? JSON.parse(raw) : novoBanco();
}
function save(db) {
  localStorage.setItem(DB_KEY, JSON.stringify(db));
}

const r2 = (n) => Math.round((Number(n) + Number.EPSILON) * 100) / 100;
const ok = (body, status = 200) => ({ status, body });
const erro = (status, mensagem, campos) => ({ status, body: campos ? { mensagem, campos } : { mensagem } });
const hoje = () => new Date().toISOString().slice(0, 10);

function usuarioDto(u) {
  return { id: u.id, nome: u.nome, email: u.email, metaRendaMensal: u.metaRendaMensal, criadoEm: u.criadoEm };
}
function contaDto(c) {
  return {
    id: c.id,
    nome: c.nome,
    tipo: c.tipo,
    saldo: r2(c.saldo),
    limiteChequeEspecial: c.tipo === 'CORRENTE' ? r2(c.limiteChequeEspecial || 0) : null,
  };
}
function transacaoDto(db, t) {
  const conta = db.contas.find((c) => c.id === t.contaId);
  const cat = db.categorias.find((c) => c.id === t.categoriaId);
  const base = {
    id: t.id,
    descricao: t.descricao,
    valor: r2(t.valor),
    data: t.data,
    conta: { id: conta?.id, nome: conta?.nome },
    categoria: { id: cat?.id, nome: cat?.nome },
  };
  return t.tipo === 'RECEITA' ? { ...base, subtipo: t.subtipo } : { ...base, pago: t.pago };
}

// Regras da hierarquia Conta (ContaCorrente / ContaPoupanca)
function sacar(conta, valor) {
  const limite = conta.tipo === 'CORRENTE' ? Number(conta.limiteChequeEspecial || 0) : 0;
  if (conta.saldo - valor < -limite) {
    return conta.tipo === 'POUPANCA'
      ? 'Saldo insuficiente: a conta poupança não pode ficar negativa.'
      : 'Saldo insuficiente: o valor passa do limite do cheque especial.';
  }
  conta.saldo = r2(conta.saldo - valor);
  return null;
}

function validarValor(v) {
  return typeof v === 'number' && Number.isFinite(v) && v > 0;
}

function rendimento(valor, taxaAnual, meses) {
  return r2(valor * (Math.pow(1 + taxaAnual / 100, meses / 12) - 1));
}

export async function mockRequest(method, fullPath, body, token) {
  await new Promise((r) => setTimeout(r, 150)); // simula a rede
  const db = load();
  const [path, query = ''] = fullPath.split('?');
  const params = new URLSearchParams(query);
  const M = (m, re) => method === m && path.match(re);
  let m;

  // ---------- Rotas públicas ----------
  if (M('POST', /^\/auth\/cadastro$/)) {
    const { nome, email, senha } = body || {};
    const campos = {};
    if (!nome?.trim()) campos.nome = 'Informe o nome.';
    if (!email || !/^\S+@\S+\.\S+$/.test(email)) campos.email = 'E-mail inválido.';
    if (!senha || senha.length < 6) campos.senha = 'A senha precisa ter pelo menos 6 caracteres.';
    if (Object.keys(campos).length) return erro(400, 'Dados inválidos.', campos);
    if (db.usuarios.some((u) => u.email.toLowerCase() === email.toLowerCase()))
      return erro(409, 'Já existe um usuário com este e-mail.');
    const u = { id: ++db.seq, nome: nome.trim(), email, senha, metaRendaMensal: null, criadoEm: new Date().toISOString().slice(0, 19) };
    db.usuarios.push(u);
    save(db);
    return ok(usuarioDto(u), 201);
  }
  if (M('POST', /^\/auth\/login$/)) {
    const u = db.usuarios.find((x) => x.email.toLowerCase() === (body?.email || '').toLowerCase());
    if (!u || u.senha !== body?.senha) return erro(401, 'E-mail ou senha inválidos.');
    return ok({ token: `mock-token-${u.id}`, tipo: 'Bearer', usuario: usuarioDto(u) });
  }

  // ---------- Daqui para baixo, precisa de token ----------
  const uid = Number((token || '').replace('mock-token-', ''));
  const usuario = db.usuarios.find((u) => u.id === uid);
  if (!usuario) return erro(401, 'Token ausente ou inválido.');

  const minhasContas = () => db.contas.filter((c) => c.usuarioId === uid);
  const minhaConta = (id) => db.contas.find((c) => c.id === Number(id) && c.usuarioId === uid);
  const categoriaVisivel = (id) => db.categorias.find((c) => c.id === Number(id) && (c.usuarioId === null || c.usuarioId === uid));
  const doMes = (t, mes) => !mes || t.data.startsWith(mes);

  // Perfil
  if (M('GET', /^\/usuarios\/me$/)) return ok(usuarioDto(usuario));
  if (M('PUT', /^\/usuarios\/me$/)) {
    if (!body?.nome?.trim()) return erro(400, 'Dados inválidos.', { nome: 'Informe o nome.' });
    const meta = body.metaRendaMensal;
    if (meta !== null && meta !== undefined && !(typeof meta === 'number' && meta >= 0))
      return erro(400, 'Dados inválidos.', { metaRendaMensal: 'A meta deve ser um valor positivo ou vazia.' });
    usuario.nome = body.nome.trim();
    usuario.metaRendaMensal = meta ?? null;
    save(db);
    return ok(usuarioDto(usuario));
  }

  // Contas
  if (M('GET', /^\/contas$/)) return ok(minhasContas().map(contaDto));
  if (M('POST', /^\/contas$/) || (m = M('PUT', /^\/contas\/(\d+)$/))) {
    const { nome, tipo, saldoInicial, limiteChequeEspecial } = body || {};
    const campos = {};
    if (!nome?.trim()) campos.nome = 'Informe o nome da conta.';
    if (!['CORRENTE', 'POUPANCA'].includes(tipo)) campos.tipo = 'Tipo deve ser CORRENTE ou POUPANCA.';
    if (Object.keys(campos).length) return erro(400, 'Dados inválidos.', campos);
    if (m) {
      const c = minhaConta(m[1]);
      if (!c) return erro(404, 'Conta não encontrada.');
      c.nome = nome.trim();
      c.limiteChequeEspecial = c.tipo === 'CORRENTE' ? Number(limiteChequeEspecial || 0) : null;
      save(db);
      return ok(contaDto(c));
    }
    if (tipo === 'POUPANCA' && Number(saldoInicial || 0) < 0)
      return erro(400, 'Dados inválidos.', { saldoInicial: 'A poupança não pode começar negativa.' });
    const c = {
      id: ++db.seq,
      usuarioId: uid,
      nome: nome.trim(),
      tipo,
      saldo: r2(saldoInicial || 0),
      limiteChequeEspecial: tipo === 'CORRENTE' ? r2(limiteChequeEspecial || 0) : null,
    };
    db.contas.push(c);
    save(db);
    return ok(contaDto(c), 201);
  }
  if ((m = M('DELETE', /^\/contas\/(\d+)$/))) {
    const c = minhaConta(m[1]);
    if (!c) return erro(404, 'Conta não encontrada.');
    if (db.transacoes.some((t) => t.contaId === c.id))
      return erro(409, 'A conta tem lançamentos. Exclua os lançamentos antes.');
    db.contas = db.contas.filter((x) => x !== c);
    save(db);
    return ok(null, 204);
  }

  // Categorias
  if (M('GET', /^\/categorias$/)) {
    const tipo = params.get('tipo');
    return ok(
      db.categorias
        .filter((c) => (c.usuarioId === null || c.usuarioId === uid) && (!tipo || c.tipo === tipo))
        .map((c) => ({ id: c.id, nome: c.nome, tipo: c.tipo, padrao: c.usuarioId === null })),
    );
  }
  if (M('POST', /^\/categorias$/)) {
    if (!body?.nome?.trim() || !['RECEITA', 'DESPESA'].includes(body?.tipo))
      return erro(400, 'Dados inválidos.', { nome: 'Informe nome e tipo (RECEITA ou DESPESA).' });
    const c = { id: ++db.seq, usuarioId: uid, nome: body.nome.trim(), tipo: body.tipo };
    db.categorias.push(c);
    save(db);
    return ok({ id: c.id, nome: c.nome, tipo: c.tipo, padrao: false }, 201);
  }

  // Receitas e despesas
  for (const tipo of ['RECEITA', 'DESPESA']) {
    const base = tipo === 'RECEITA' ? 'receitas' : 'despesas';
    if (M('GET', new RegExp(`^/${base}$`))) {
      const mes = params.get('mes');
      return ok(
        db.transacoes
          .filter((t) => t.usuarioId === uid && t.tipo === tipo && doMes(t, mes))
          .sort((a, b) => b.data.localeCompare(a.data) || b.id - a.id)
          .map((t) => transacaoDto(db, t)),
      );
    }
    if (M('POST', new RegExp(`^/${base}$`))) {
      const { descricao, valor, data, contaId, categoriaId, subtipo, pago } = body || {};
      const campos = {};
      if (!descricao?.trim()) campos.descricao = 'Informe a descrição.';
      if (!validarValor(valor)) campos.valor = 'O valor deve ser maior que zero.';
      if (!data) campos.data = 'Informe a data.';
      if (tipo === 'RECEITA' && !['FIXA', 'EXTRA'].includes(subtipo)) campos.subtipo = 'Subtipo deve ser FIXA ou EXTRA.';
      const conta = minhaConta(contaId);
      if (!conta) campos.contaId = 'Conta não encontrada.';
      const cat = categoriaVisivel(categoriaId);
      if (!cat || cat.tipo !== tipo) campos.categoriaId = 'Categoria inválida.';
      if (Object.keys(campos).length) return erro(400, 'Dados inválidos.', campos);
      if (tipo === 'RECEITA') conta.saldo = r2(conta.saldo + valor);
      else {
        const falha = sacar(conta, valor);
        if (falha) return erro(422, falha);
      }
      const t = {
        id: ++db.seq,
        usuarioId: uid,
        tipo,
        descricao: descricao.trim(),
        valor: r2(valor),
        data,
        contaId: conta.id,
        categoriaId: cat.id,
        ...(tipo === 'RECEITA' ? { subtipo } : { pago: Boolean(pago) }),
      };
      db.transacoes.push(t);
      save(db);
      return ok(transacaoDto(db, t), 201);
    }
    if ((m = M('DELETE', new RegExp(`^/${base}/(\\d+)$`)))) {
      const t = db.transacoes.find((x) => x.id === Number(m[1]) && x.usuarioId === uid && x.tipo === tipo);
      if (!t) return erro(404, 'Lançamento não encontrado.');
      const conta = db.contas.find((c) => c.id === t.contaId);
      // Desfaz o efeito no saldo
      if (tipo === 'RECEITA') {
        const falha = sacar(conta, t.valor);
        if (falha) return erro(422, 'Não dá para excluir: ' + falha.charAt(0).toLowerCase() + falha.slice(1));
      } else conta.saldo = r2(conta.saldo + t.valor);
      db.transacoes = db.transacoes.filter((x) => x !== t);
      save(db);
      return ok(null, 204);
    }
  }
  if ((m = M('PATCH', /^\/despesas\/(\d+)$/))) {
    const t = db.transacoes.find((x) => x.id === Number(m[1]) && x.usuarioId === uid && x.tipo === 'DESPESA');
    if (!t) return erro(404, 'Despesa não encontrada.');
    t.pago = Boolean(body?.pago);
    save(db);
    return ok(transacaoDto(db, t));
  }

  // Investimentos
  const TIPOS_ATIVO = ['CDB', 'LCI_LCA', 'TESOURO', 'ACAO'];
  const TRIBUTAVEIS = ['CDB', 'TESOURO', 'ACAO'];
  const invDto = (i) => ({
    id: i.id,
    nomeAtivo: i.nomeAtivo,
    tipoAtivo: i.tipoAtivo,
    valorAplicado: r2(i.valorAplicado),
    taxaRendimentoAnual: i.taxaRendimentoAnual,
    dataAplicacao: i.dataAplicacao,
  });
  if (M('GET', /^\/investimentos$/)) return ok(db.investimentos.filter((i) => i.usuarioId === uid).map(invDto));
  if (M('POST', /^\/investimentos$/)) {
    const { nomeAtivo, tipoAtivo, valorAplicado, taxaRendimentoAnual, dataAplicacao } = body || {};
    const campos = {};
    if (!nomeAtivo?.trim()) campos.nomeAtivo = 'Informe o nome do ativo.';
    if (!TIPOS_ATIVO.includes(tipoAtivo)) campos.tipoAtivo = 'Tipo de ativo inválido.';
    if (!validarValor(valorAplicado)) campos.valorAplicado = 'O valor deve ser maior que zero.';
    if (!(typeof taxaRendimentoAnual === 'number' && taxaRendimentoAnual >= 0)) campos.taxaRendimentoAnual = 'Informe a taxa anual (%).';
    if (Object.keys(campos).length) return erro(400, 'Dados inválidos.', campos);
    const i = {
      id: ++db.seq,
      usuarioId: uid,
      nomeAtivo: nomeAtivo.trim(),
      tipoAtivo,
      valorAplicado: r2(valorAplicado),
      taxaRendimentoAnual,
      dataAplicacao: dataAplicacao || hoje(),
    };
    db.investimentos.push(i);
    save(db);
    return ok(invDto(i), 201);
  }
  if ((m = M('DELETE', /^\/investimentos\/(\d+)$/))) {
    const i = db.investimentos.find((x) => x.id === Number(m[1]) && x.usuarioId === uid);
    if (!i) return erro(404, 'Investimento não encontrado.');
    db.investimentos = db.investimentos.filter((x) => x !== i);
    save(db);
    return ok(null, 204);
  }
  if (M('GET', /^\/investimentos\/projecao$/)) {
    const meses = Number(params.get('meses') || 12);
    if (!Number.isInteger(meses) || meses < 1 || meses > 600) return erro(400, 'meses deve ser um inteiro entre 1 e 600.');
    // Equivale ao List<Rentavel> do backend: investimentos + contas poupança
    const itens = [
      ...db.investimentos
        .filter((i) => i.usuarioId === uid)
        .map((i) => ({ origem: 'INVESTIMENTO', id: i.id, nome: i.nomeAtivo, tipo: i.tipoAtivo, valorAtual: i.valorAplicado, taxa: i.taxaRendimentoAnual })),
      ...minhasContas()
        .filter((c) => c.tipo === 'POUPANCA' && c.saldo > 0)
        .map((c) => ({ origem: 'CONTA_POUPANCA', id: c.id, nome: c.nome, tipo: 'POUPANCA', valorAtual: c.saldo, taxa: TAXA_POUPANCA_ANUAL })),
    ].map((x) => {
      const rend = rendimento(x.valorAtual, x.taxa, meses);
      const imposto = TRIBUTAVEIS.includes(x.tipo) ? r2((rend * ALIQUOTA_IR) / 100) : null;
      return {
        origem: x.origem,
        id: x.id,
        nome: x.nome,
        tipo: x.tipo,
        valorAtual: r2(x.valorAtual),
        taxaRendimentoAnual: x.taxa,
        rendimentoProjetado: rend,
        imposto,
        valorFinal: r2(x.valorAtual + rend - (imposto || 0)),
      };
    });
    const soma = (k) => r2(itens.reduce((s, x) => s + (x[k] || 0), 0));
    return ok({
      meses,
      itens,
      totalAtual: soma('valorAtual'),
      totalRendimento: soma('rendimentoProjetado'),
      totalImposto: soma('imposto'),
      totalFinal: soma('valorFinal'),
    });
  }

  // Dashboard
  if (M('GET', /^\/dashboard$/)) {
    const mes = params.get('mes') || hoje().slice(0, 7);
    const doMesAtual = db.transacoes.filter((t) => t.usuarioId === uid && doMes(t, mes));
    // Polimorfismo do backend: receita soma, despesa subtrai
    const impacto = (t) => (t.tipo === 'RECEITA' ? t.valor : -t.valor);
    const totalReceitas = r2(doMesAtual.filter((t) => t.tipo === 'RECEITA').reduce((s, t) => s + t.valor, 0));
    const totalDespesas = r2(doMesAtual.filter((t) => t.tipo === 'DESPESA').reduce((s, t) => s + t.valor, 0));
    const porCat = {};
    for (const t of doMesAtual.filter((x) => x.tipo === 'DESPESA')) {
      porCat[t.categoriaId] = r2((porCat[t.categoriaId] || 0) + t.valor);
    }
    return ok({
      mes,
      saldoConsolidado: r2(minhasContas().reduce((s, c) => s + c.saldo, 0)),
      totalReceitas,
      totalDespesas,
      balanco: r2(doMesAtual.reduce((s, t) => s + impacto(t), 0)),
      metaRendaMensal: usuario.metaRendaMensal,
      gastosPorCategoria: Object.entries(porCat)
        .map(([id, total]) => ({
          categoriaId: Number(id),
          categoria: db.categorias.find((c) => c.id === Number(id))?.nome,
          total,
        }))
        .sort((a, b) => b.total - a.total),
    });
  }

  return erro(404, `Rota não encontrada no mock: ${method} ${path}`);
}

export function limparMock() {
  localStorage.removeItem(DB_KEY);
}
