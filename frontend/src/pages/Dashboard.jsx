import { useState } from 'react';
import { Link } from 'react-router-dom';
import { buscarDashboard } from '../api/endpoints.js';
import { Carregando, Erro, SeletorMes, useCarregar, Vazio } from '../components/ui.jsx';
import { dinheiro, mesAtual, nomeMes } from '../util/format.js';

export default function Dashboard() {
  const [mes, setMes] = useState(mesAtual());
  const { dados: d, erro, carregando } = useCarregar(() => buscarDashboard(mes), [mes]);

  return (
    <>
      <header className="cabecalho">
        <div>
          <h1>Resumo do mês</h1>
          <p className="muted">{nomeMes(mes)}</p>
        </div>
        <SeletorMes valor={mes} onChange={setMes} />
      </header>
      <Erro erro={erro} />
      {carregando && !d ? (
        <Carregando />
      ) : d ? (
        <>
          <div className="kpis grandes">
            <div className="kpi forte">
              <span>Saldo consolidado (todas as contas)</span>
              <strong className={Number(d.saldoConsolidado) < 0 ? 'negativo' : ''}>{dinheiro(d.saldoConsolidado)}</strong>
            </div>
            <div className="kpi">
              <span>Receitas do mês</span>
              <strong className="positivo">{dinheiro(d.totalReceitas)}</strong>
            </div>
            <div className="kpi">
              <span>Despesas do mês</span>
              <strong className="negativo">{dinheiro(d.totalDespesas)}</strong>
            </div>
            <div className="kpi">
              <span>Balanço (receitas − despesas)</span>
              <strong className={Number(d.balanco) < 0 ? 'negativo' : 'positivo'}>{dinheiro(d.balanco)}</strong>
            </div>
          </div>

          <div className="grade-2">
            <section className="cartao">
              <h2>Gastos por categoria</h2>
              {d.gastosPorCategoria.length === 0 ? (
                <Vazio>
                  Nenhuma despesa neste mês. <Link to="/despesas">Lançar despesa</Link>
                </Vazio>
              ) : (
                <BarrasCategoria itens={d.gastosPorCategoria} total={d.totalDespesas} />
              )}
            </section>
            <section className="cartao">
              <h2>Meta de renda mensal</h2>
              <Meta meta={d.metaRendaMensal} receitas={d.totalReceitas} />
            </section>
          </div>
        </>
      ) : null}
    </>
  );
}

// Barras horizontais, uma série só (cor única), ordenadas do maior para o menor.
function BarrasCategoria({ itens, total }) {
  const max = Math.max(...itens.map((i) => Number(i.total)));
  return (
    <ul className="barras" aria-label="Gastos por categoria">
      {itens.map((i) => {
        const pct = total > 0 ? (Number(i.total) / Number(total)) * 100 : 0;
        return (
          <li key={i.categoriaId} title={`${i.categoria}: ${dinheiro(i.total)} (${pct.toFixed(1)}% das despesas)`}>
            <span className="barra-rotulo">{i.categoria}</span>
            <span className="barra-trilho">
              <span className="barra" style={{ width: `${(Number(i.total) / max) * 100}%` }} />
            </span>
            <span className="barra-valor">
              {dinheiro(i.total)} <small>{pct.toFixed(0)}%</small>
            </span>
          </li>
        );
      })}
    </ul>
  );
}

function Meta({ meta, receitas }) {
  if (meta == null) {
    return (
      <Vazio>
        Você ainda não definiu uma meta. <Link to="/perfil">Definir no perfil</Link>
      </Vazio>
    );
  }
  const pct = meta > 0 ? Math.min(100, (Number(receitas) / Number(meta)) * 100) : 100;
  const falta = Math.max(0, Number(meta) - Number(receitas));
  return (
    <div className="meta">
      <div className="meta-numeros">
        <strong>{dinheiro(receitas)}</strong> de {dinheiro(meta)}
      </div>
      <div className="progresso" role="progressbar" aria-valuenow={Math.round(pct)} aria-valuemin={0} aria-valuemax={100}>
        <span style={{ width: `${pct}%` }} />
      </div>
      <p className="muted">{falta > 0 ? `Faltam ${dinheiro(falta)} para bater a meta.` : 'Meta atingida neste mês.'}</p>
    </div>
  );
}
