import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth/AuthContext.jsx';
import Layout from './components/Layout.jsx';
import Login from './pages/Login.jsx';
import Cadastro from './pages/Cadastro.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Contas from './pages/Contas.jsx';
import Lancamentos from './pages/Lancamentos.jsx';
import Investimentos from './pages/Investimentos.jsx';
import Perfil from './pages/Perfil.jsx';

function Protegida({ children }) {
  const { usuario, carregando } = useAuth();
  if (carregando) return <p className="muted centro" style={{ marginTop: 80 }}>Carregando…</p>;
  return usuario ? children : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/cadastro" element={<Cadastro />} />
      <Route
        element={
          <Protegida>
            <Layout />
          </Protegida>
        }
      >
        <Route index element={<Dashboard />} />
        <Route path="contas" element={<Contas />} />
        <Route path="receitas" element={<Lancamentos key="r" tipo="RECEITA" />} />
        <Route path="despesas" element={<Lancamentos key="d" tipo="DESPESA" />} />
        <Route path="investimentos" element={<Investimentos />} />
        <Route path="perfil" element={<Perfil />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
