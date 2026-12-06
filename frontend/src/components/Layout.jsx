import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { BASE_URL, USE_MOCK } from '../api/client.js';

const LINKS = [
  ['/', 'Resumo do mês'],
  ['/contas', 'Contas'],
  ['/receitas', 'Receitas'],
  ['/despesas', 'Despesas'],
  ['/investimentos', 'Investimentos'],
  ['/perfil', 'Perfil'],
];

export default function Layout() {
  const { usuario, sair } = useAuth();
  return (
    <div className="app">
      <aside className="lateral">
        <div className="marca">
          <span className="logo">M</span> MoneyLab
        </div>
        <nav>
          {LINKS.map(([to, rotulo]) => (
            <NavLink key={to} to={to} end={to === '/'}>
              {rotulo}
            </NavLink>
          ))}
        </nav>
        <div className="rodape-lateral">
          <div className="quem">{usuario?.nome}</div>
          <button className="link" onClick={sair}>
            Sair
          </button>
          <div className={`ambiente ${USE_MOCK ? 'mock' : ''}`}>{USE_MOCK ? 'Modo mock (sem backend)' : `API: ${BASE_URL}`}</div>
        </div>
      </aside>
      <main className="conteudo">
        <Outlet />
      </main>
    </div>
  );
}
