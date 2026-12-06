import { useState } from 'react';
import * as ep from '../api/endpoints.js';
import { Campo, Carregando, Erro, useCarregar, useEnvio, Vazio } from '../components/ui.jsx';
import { dataBR, dinheiro, hojeISO, paraNumero, ROTULOS } from '../util/format.js';

const VAZIO = { nomeAtivo: '', tipoAtivo: 'CDB', valorAplicado: '', taxaRendimentoAnual: '', dataAplicacao: hojeISO() };
const PRAZOS = [6, 12, 24, 60];

export default function Investimentos() {
  const lista = useCarregar(ep.listarInvestimentos, []);
  const [meses, setMeses] = useState(12);
  const projecao = useCarregar(() => ep.projetarInvestimentos(meses), [meses]);
  const [form, setForm] = useState(VAZIO);
  const envio = useEnvio();
  const [erroAcao, setErroAcao] = useState(null);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const recarregarTudo = () => {
    lista.recarregar();
    projecao.recarregar();
  };

  const onSubmit = (e) => {
    e.preventDefault();
    envio
      .enviar(() =>
        ep.criarInvestimento({
          nomeAtivo: form.nomeAtivo,
          tipoAtivo: form.tipoAtivo,
          valorAplicado: paraNumero(form.valorAplicado),
          taxaRendimentoAnual: paraNumero(form.taxaRendimentoAnual),
          dataAplicacao: form.dataAplicacao,
        }),
      )
      .then(() => {
        setForm(VAZIO);
        recarregarTudo();
      })
      .catch(() => {});
  };

  const excluir = async (i) => {
    if (!window.confirm(`Excluir "${i.nomeAtivo}"?`)) return;
    setErroAcao(null);
    try {
      await ep.excluirInvestimento(i.id);
      recarregarTudo();
    } catch (e) {
      setErroAcao(e);
    }
  };

  const p = projecao.dados;

  return (
    <>
      <header className="cabecalho">
        <h1>Investimentos</h1>
      </header>

      <section className="cartao">
        <div className="titulo-linha">
          <h2>Projeção de rendimento</h2>
          <div className="segmentado" role="group" aria-label="Prazo da projeção">
            {PRAZOS.map((n) => (
              <button key={n} type="button" className={n === meses ? 'ativo' : ''} onClick={() => setMeses(n)}>
                {n} meses
              </button>
            ))}
          </div>
        </div>
        <Erro erro={projecao.erro} />
        {!p ? (
          <Carregando />
        ) : p.itens.length === 0 ? (
          <Vazio>Cadastre um investimento (ou tenha saldo em poupança) para ver a projeção.</Vazio>
        ) : (
          <>
            <div className="kpis">
              <Kpi rotulo="Hoje" valor={p.totalAtual} />
              <Kpi rotulo={`Rendimento em ${p.meses} meses`} valor={p.totalRendimento} classe="positivo" />
              <Kpi rotulo="Imposto estimado" valor={p.totalImposto} classe="negativo" />
              <Kpi rotulo="Valor final líquido" valor={p.totalFinal} forte />
            </div>
            <table className="tabela">
              <thead>
                <tr>
                  <th>Ativo</th>
                  <th>Tipo</th>
                  <th className="num">Taxa a.a.</th>
                  <th className="num">Hoje</th>
                  <th className="num">Rendimento</th>
                  <th className="num">Imposto</th>
                  <th className="num">Final</th>
                </tr>
              </thead>
              <tbody>
                {p.itens.map((x) => (
                  <tr key={`${x.origem}-${x.id}`}>
                    <td>{x.nome}</td>
                    <td>{ROTULOS[x.tipo] || x.tipo}</td>
                    <td className="num">{Number(x.taxaRendimentoAnual).toLocaleString('pt-BR')}%</td>
                    <td className="num">{dinheiro(x.valorAtual)}</td>
                    <td className="num positivo">{dinheiro(x.rendimentoProjetado)}</td>
                    <td className="num">{x.imposto == null ? <span className="selo">Isento</span> : dinheiro(x.imposto)}</td>
                    <td className="num"><strong>{dinheiro(x.valorFinal)}</strong></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </>
        )}
      </section>

      <div className="grade-2 lista-form">
        <section className="cartao">
          <h2>Aplicações</h2>
          <Erro erro={lista.erro || erroAcao} />
          {lista.carregando && !lista.dados ? (
            <Carregando />
          ) : lista.dados?.length === 0 ? (
            <Vazio>Nenhuma aplicação cadastrada.</Vazio>
          ) : (
            <table className="tabela">
              <thead>
                <tr>
                  <th>Ativo</th>
                  <th>Tipo</th>
                  <th>Aplicado em</th>
                  <th className="num">Taxa a.a.</th>
                  <th className="num">Valor</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {lista.dados?.map((i) => (
                  <tr key={i.id}>
                    <td>{i.nomeAtivo}</td>
                    <td>{ROTULOS[i.tipoAtivo] || i.tipoAtivo}</td>
                    <td>{dataBR(i.dataAplicacao)}</td>
                    <td className="num">{Number(i.taxaRendimentoAnual).toLocaleString('pt-BR')}%</td>
                    <td className="num">{dinheiro(i.valorAplicado)}</td>
                    <td className="acoes">
                      <button className="link perigo" onClick={() => excluir(i)}>Excluir</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>

        <form className="cartao" onSubmit={onSubmit}>
          <h2>Nova aplicação</h2>
          <Erro erro={envio.erro} />
          <Campo rotulo="Nome do ativo" erro={envio.erro?.campos?.nomeAtivo}>
            <input value={form.nomeAtivo} onChange={set('nomeAtivo')} placeholder="Ex.: CDB Banco X 110% CDI" required />
          </Campo>
          <Campo rotulo="Tipo" erro={envio.erro?.campos?.tipoAtivo}>
            <select value={form.tipoAtivo} onChange={set('tipoAtivo')}>
              <option value="CDB">CDB (renda fixa, tributado)</option>
              <option value="TESOURO">Tesouro Direto (renda fixa, tributado)</option>
              <option value="LCI_LCA">LCI / LCA (renda fixa, isento)</option>
              <option value="ACAO">Ações (tributado)</option>
            </select>
          </Campo>
          <Campo rotulo="Valor aplicado" erro={envio.erro?.campos?.valorAplicado}>
            <input type="number" step="0.01" min="0.01" value={form.valorAplicado} onChange={set('valorAplicado')} required />
          </Campo>
          <Campo rotulo="Taxa de rendimento anual (%)" erro={envio.erro?.campos?.taxaRendimentoAnual} dica="Ex.: 12,5 para 12,5% ao ano.">
            <input type="number" step="0.01" min="0" value={form.taxaRendimentoAnual} onChange={set('taxaRendimentoAnual')} required />
          </Campo>
          <Campo rotulo="Data da aplicação" erro={envio.erro?.campos?.dataAplicacao}>
            <input type="date" value={form.dataAplicacao} onChange={set('dataAplicacao')} />
          </Campo>
          <button className="primario" disabled={envio.enviando}>Adicionar</button>
        </form>
      </div>
    </>
  );
}

function Kpi({ rotulo, valor, classe = '', forte }) {
  return (
    <div className={`kpi ${forte ? 'forte' : ''}`}>
      <span>{rotulo}</span>
      <strong className={classe}>{dinheiro(valor)}</strong>
    </div>
  );
}
