import { useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { Campo, Erro, useEnvio } from '../components/ui.jsx';
import { USE_MOCK } from '../api/client.js';

export default function Login() {
  const { usuario, entrar } = useAuth();
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const { enviando, erro, enviar } = useEnvio();

  if (usuario) return <Navigate to="/" replace />;

  const onSubmit = (e) => {
    e.preventDefault();
    enviar(() => entrar(email, senha)).catch(() => {}); // ao entrar, o <Navigate> acima leva ao resumo
  };

  return (
    <div className="tela-auth">
      <form className="cartao auth" onSubmit={onSubmit}>
        <div className="marca grande">
          <span className="logo">M</span> MoneyLab
        </div>
        <h1>Entrar</h1>
        <Erro erro={erro} />
        <Campo rotulo="E-mail">
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoFocus />
        </Campo>
        <Campo rotulo="Senha">
          <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
        </Campo>
        <button className="primario" disabled={enviando}>
          {enviando ? 'Entrando…' : 'Entrar'}
        </button>
        <p className="muted centro">
          Ainda não tem conta? <Link to="/cadastro">Cadastre-se</Link>
        </p>
        {USE_MOCK && <p className="ambiente mock centro">Modo mock: os dados ficam só neste navegador.</p>}
      </form>
    </div>
  );
}
