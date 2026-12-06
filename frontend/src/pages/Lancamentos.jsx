// Tela compartilhada por Receitas e Despesas (mesma tabela "transacoes" no backend).
import { useState } from 'react';
import { Link } from 'react-router-dom';
import * as ep from '../api/endpoints.js';
import { Campo, Carregando, Erro, SeletorMes, useCarregar, useEnvio, Vazio } from '../components/ui.jsx';
import { dataBR, dinheiro, hojeISO, mesAtual, paraNumero, ROTULOS } from '../util/format.js';

const CONFIG = {
  RECEITA: {
    titulo: 'Receitas',
    listar: ep.listarReceitas,
    criar: ep.criarReceita,
    excluir: ep.excluirReceita,
    novo: 'Nova receita',
  },
  DESPESA: {
    titulo: 'Despesas',
    listar: ep.listarDespesas,
    criar: ep.criarDespesa,
    excluir: ep.excluirDespesa,
    novo: 'Nova despesa',
  },
};

export default function Lancamentos({ tipo }) {
  const cfg = CONFIG[tipo];
  const ehReceita = tipo === 'RECEITA';
  const [mes, setMes] = useState(mesAtual());
  const lista = useCarregar(() => cfg.listar(mes), [mes, tipo]);
  const contas = useCarregar(ep.listarContas, []);
  const categorias = useCarregar(() => ep.listarCategorias(tipo), [tipo]);
  const vazio = { descricao: '', valor: '', data: hojeISO(), contaId: '', categoriaId: '', subtipo: 'FIXA', pago: true };
  const [form, setForm] = useState(vazio);
  const envio = useEnvio();
  const [erroAcao, setErroAcao] = useState(null);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value });

  const onSubmit = (e) => {
    e.preventDefault();
    const corpo = {
      descricao: form.descricao,
      valor: paraNumero(form.valor),
      data: form.data,
      contaId: Number(form.contaId),
      categoriaId: Number(form.categoriaId),
      ...(ehReceita ? { subtipo: form.subtipo } : { pago: form.pago }),
    };
    envio
      .enviar(() => cfg.criar(corpo))
      .then(() => {
        setForm({ ...vazio, contaId: form.contaId });
        lista.recarregar();
        contas.recarregar();
      })
      .catch(() => {});
  };

  const acao = async (fn) => {
    setErroAcao(null);
    try {
      await fn();
      lista.recarregar();
      contas.recarregar();
    } catch (e) {
      setErroAcao(e);
    }
  };

  const total = (lista.dados || []).reduce((s, t) => s + Number(t.valor), 0);
  const semContas = contas.dados && contas.dados.length === 0;

  return (
    <>
      <header className="cabecalho">
        <h1>{cfg.titulo}</h1>
        <SeletorMes valor={mes} onChange={setMes} />
      </header>
      <div className="grade-2 lista-form">
        <section className="cartao">
          <div className="titulo-linha">
            <h2>Lançamentos do mês</h2>
            <span className={`total ${ehReceita ? 'positivo' : 'negativo'}`}>{dinheiro(total)}</span>
          </div>
          <Erro erro={lista.erro || erroAcao} />
          {lista.carregando && !lista.dados ? (
            <Carregando />
          ) : lista.dados?.length === 0 ? (
            <Vazio>Nenhum lançamento neste mês.</Vazio>
          ) : (
            <table className="tabela">
              <thead>
                <tr>
                  <th>Data</th>
                  <th>Descrição</th>
                  <th>Categoria</th>
                  <th>Conta</th>
                  <th>{ehReceita ? 'Tipo' : 'Pago'}</th>
                  <th className="num">Valor</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {lista.dados?.map((t) => (
                  <tr key={t.id}>
                    <td>{dataBR(t.data)}</td>
                    <td>{t.descricao}</td>
                    <td>{t.categoria?.nome}</td>
                    <td>{t.conta?.nome}</td>
                    <td>
                      {ehReceita ? (
                        <span className={`selo ${t.subtipo === 'FIXA' ? 'fixa' : 'extra'}`}>{t.subtipo === 'FIXA' ? 'Fixa' : 'Extra'}</span>
                      ) : (
                        <label className="check">
                          <input type="checkbox" checked={t.pago} onChange={(e) => acao(() => ep.marcarDespesaPaga(t.id, e.target.checked))} />
                          {t.pago ? 'Sim' : 'Não'}
                        </label>
                      )}
                    </td>
                    <td className={`num ${ehReceita ? 'positivo' : 'negativo'}`}>
                      {ehReceita ? '+' : '−'} {dinheiro(t.valor)}
                    </td>
                    <td className="acoes">
                      <button
                        className="link perigo"
                        onClick={() => window.confirm(`Excluir "${t.descricao}"? O saldo da conta será ajustado.`) && acao(() => cfg.excluir(t.id))}
                      >
                        Excluir
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>

        <form className="cartao" onSubmit={onSubmit}>
          <h2>{cfg.novo}</h2>
          {semContas ? (
            <Vazio>
              Cadastre uma conta antes. <Link to="/contas">Ir para Contas</Link>
            </Vazio>
          ) : (
            <>
              <Erro erro={envio.erro || contas.erro || categorias.erro} />
              <Campo rotulo="Descrição" erro={envio.erro?.campos?.descricao}>
                <input value={form.descricao} onChange={set('descricao')} placeholder={ehReceita ? 'Ex.: Salário' : 'Ex.: Mercado'} required />
              </Campo>
              <Campo rotulo="Valor" erro={envio.erro?.campos?.valor}>
                <input type="number" step="0.01" min="0.01" value={form.valor} onChange={set('valor')} placeholder="0,00" required />
              </Campo>
              <Campo rotulo="Data" erro={envio.erro?.campos?.data}>
                <input type="date" value={form.data} onChange={set('data')} required />
              </Campo>
              {ehReceita && (
                <Campo rotulo="Tipo de renda" erro={envio.erro?.campos?.subtipo}>
                  <select value={form.subtipo} onChange={set('subtipo')}>
                    <option value="FIXA">{ROTULOS.FIXA}</option>
                    <option value="EXTRA">{ROTULOS.EXTRA} (freelance, vendas, bônus)</option>
                  </select>
                </Campo>
              )}
              <Campo rotulo={ehReceita ? 'Conta de destino' : 'Conta de origem'} erro={envio.erro?.campos?.contaId}>
                <select value={form.contaId} onChange={set('contaId')} required>
                  <option value="">Selecione…</option>
                  {contas.dados?.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.nome} ({dinheiro(c.saldo)})
                    </option>
                  ))}
                </select>
              </Campo>
              <Campo rotulo="Categoria" erro={envio.erro?.campos?.categoriaId}>
                <select value={form.categoriaId} onChange={set('categoriaId')} required>
                  <option value="">Selecione…</option>
                  {categorias.dados?.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.nome}
                    </option>
                  ))}
                </select>
              </Campo>
              {!ehReceita && (
                <label className="check">
                  <input type="checkbox" checked={form.pago} onChange={set('pago')} /> Já está paga
                </label>
              )}
              <button className="primario" disabled={envio.enviando}>
                {envio.enviando ? 'Salvando…' : 'Lançar'}
              </button>
            </>
          )}
        </form>
      </div>
    </>
  );
}
