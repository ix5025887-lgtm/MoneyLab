import { useState } from 'react';
import { criarConta, excluirConta, listarContas, atualizarConta } from '../api/endpoints.js';
import { Campo, Carregando, Erro, useCarregar, useEnvio, Vazio } from '../components/ui.jsx';
import { dinheiro, paraNumero, ROTULOS } from '../util/format.js';

const VAZIO = { nome: '', tipo: 'CORRENTE', saldoInicial: '', limiteChequeEspecial: '' };

export default function Contas() {
  const { dados: contas, erro, carregando, recarregar } = useCarregar(listarContas, []);
  const [form, setForm] = useState(VAZIO);
  const [editando, setEditando] = useState(null); // id da conta em edição
  const envio = useEnvio();
  const [erroAcao, setErroAcao] = useState(null);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const onSubmit = (e) => {
    e.preventDefault();
    const corpo = {
      nome: form.nome,
      tipo: form.tipo,
      limiteChequeEspecial: form.tipo === 'CORRENTE' ? paraNumero(form.limiteChequeEspecial) ?? 0 : null,
    };
    const acao = editando
      ? () => atualizarConta(editando, corpo)
      : () => criarConta({ ...corpo, saldoInicial: paraNumero(form.saldoInicial) ?? 0 });
    envio
      .enviar(acao)
      .then(() => {
        setForm(VAZIO);
        setEditando(null);
        recarregar();
      })
      .catch(() => {});
  };

  const editar = (c) => {
    setEditando(c.id);
    setForm({ nome: c.nome, tipo: c.tipo, saldoInicial: '', limiteChequeEspecial: c.limiteChequeEspecial ?? '' });
  };

  const excluir = async (c) => {
    if (!window.confirm(`Excluir a conta "${c.nome}"?`)) return;
    setErroAcao(null);
    try {
      await excluirConta(c.id);
      recarregar();
    } catch (e) {
      setErroAcao(e);
    }
  };

  const total = (contas || []).reduce((s, c) => s + Number(c.saldo), 0);

  return (
    <>
      <header className="cabecalho">
        <h1>Contas</h1>
        {contas?.length > 0 && <div className="destaque-pequeno">Saldo consolidado: <strong>{dinheiro(total)}</strong></div>}
      </header>
      <div className="grade-2 lista-form">
        <section className="cartao">
          <h2>Suas contas</h2>
          <Erro erro={erro || erroAcao} />
          {carregando && !contas ? (
            <Carregando />
          ) : contas?.length === 0 ? (
            <Vazio>Nenhuma conta ainda. Comece cadastrando sua conta principal (ex.: conta corrente).</Vazio>
          ) : (
            <table className="tabela">
              <thead>
                <tr>
                  <th>Conta</th>
                  <th>Tipo</th>
                  <th className="num">Cheque especial</th>
                  <th className="num">Saldo</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {contas?.map((c) => (
                  <tr key={c.id}>
                    <td>{c.nome}</td>
                    <td>{ROTULOS[c.tipo]}</td>
                    <td className="num">{c.tipo === 'CORRENTE' ? dinheiro(c.limiteChequeEspecial) : '—'}</td>
                    <td className={`num ${Number(c.saldo) < 0 ? 'negativo' : ''}`}>{dinheiro(c.saldo)}</td>
                    <td className="acoes">
                      <button className="link" onClick={() => editar(c)}>Editar</button>
                      <button className="link perigo" onClick={() => excluir(c)}>Excluir</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>

        <form className="cartao" onSubmit={onSubmit}>
          <h2>{editando ? 'Editar conta' : 'Nova conta'}</h2>
          <Erro erro={envio.erro} />
          <Campo rotulo="Nome" erro={envio.erro?.campos?.nome}>
            <input value={form.nome} onChange={set('nome')} placeholder="Ex.: Nubank" required />
          </Campo>
          <Campo rotulo="Tipo" erro={envio.erro?.campos?.tipo}>
            <select value={form.tipo} onChange={set('tipo')} disabled={Boolean(editando)}>
              <option value="CORRENTE">Conta corrente</option>
              <option value="POUPANCA">Poupança</option>
            </select>
          </Campo>
          {!editando && (
            <Campo rotulo="Saldo inicial" erro={envio.erro?.campos?.saldoInicial}>
              <input type="number" step="0.01" value={form.saldoInicial} onChange={set('saldoInicial')} placeholder="0,00" />
            </Campo>
          )}
          {form.tipo === 'CORRENTE' && (
            <Campo
              rotulo="Limite do cheque especial"
              erro={envio.erro?.campos?.limiteChequeEspecial}
              dica="Quanto a conta pode ficar negativa."
            >
              <input type="number" step="0.01" min="0" value={form.limiteChequeEspecial} onChange={set('limiteChequeEspecial')} placeholder="0,00" />
            </Campo>
          )}
          {form.tipo === 'POUPANCA' && <p className="dica">A poupança nunca fica negativa.</p>}
          <div className="botoes">
            <button className="primario" disabled={envio.enviando}>
              {editando ? 'Salvar' : 'Adicionar conta'}
            </button>
            {editando && (
              <button type="button" onClick={() => { setEditando(null); setForm(VAZIO); }}>
                Cancelar
              </button>
            )}
          </div>
        </form>
      </div>
    </>
  );
}
