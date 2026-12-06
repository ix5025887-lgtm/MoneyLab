import { useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { cadastrar } from '../api/endpoints.js';
import { Campo, Erro, useEnvio } from '../components/ui.jsx';

export default function Cadastro() {
  const { usuario, entrar } = useAuth();
  const [novo, setNovo] = useState(false); // acabou de se cadastrar -> vai para Contas
  const [form, setForm] = useState({ nome: '', email: '', senha: '', confirmar: '' });
  const { enviando, erro, setErro, enviar } = useEnvio();

  if (usuario) return <Navigate to={novo ? '/contas' : '/'} replace />;
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const onSubmit = (e) => {
    e.preventDefault();
    if (form.senha !== form.confirmar) {
      setErro({ message: 'As senhas não conferem.' });
      return;
    }
    enviar(async () => {
      await cadastrar({ nome: form.nome, email: form.email, senha: form.senha });
      setNovo(true);
      await entrar(form.email, form.senha); // já entra depois de cadastrar
    }).catch(() => {});
  };

  return (
    <div className="tela-auth">
      <form className="cartao auth" onSubmit={onSubmit}>
        <div className="marca grande">
          <span className="logo">M</span> MoneyLab
        </div>
        <h1>Criar conta</h1>
        <Erro erro={erro} />
        <Campo rotulo="Nome" erro={erro?.campos?.nome}>
          <input value={form.nome} onChange={set('nome')} required autoFocus />
        </Campo>
        <Campo rotulo="E-mail" erro={erro?.campos?.email}>
          <input type="email" value={form.email} onChange={set('email')} required />
        </Campo>
        <Campo rotulo="Senha" erro={erro?.campos?.senha} dica="Mínimo de 6 caracteres.">
          <input type="password" value={form.senha} onChange={set('senha')} minLength={6} required />
        </Campo>
        <Campo rotulo="Confirmar senha">
          <input type="password" value={form.confirmar} onChange={set('confirmar')} required />
        </Campo>
        <button className="primario" disabled={enviando}>
          {enviando ? 'Criando…' : 'Criar conta'}
        </button>
        <p className="muted centro">
          Já tem conta? <Link to="/login">Entrar</Link>
        </p>
      </form>
    </div>
  );
}
