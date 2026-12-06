import { useState } from 'react';
import { useAuth } from '../auth/AuthContext.jsx';
import { atualizarPerfil } from '../api/endpoints.js';
import { Campo, Erro, useEnvio } from '../components/ui.jsx';
import { dataBR, dinheiro, paraNumero } from '../util/format.js';

export default function Perfil() {
  const { usuario, setUsuario } = useAuth();
  const [nome, setNome] = useState(usuario.nome);
  const [meta, setMeta] = useState(usuario.metaRendaMensal ?? '');
  const [salvo, setSalvo] = useState(false);
  const { enviando, erro, enviar } = useEnvio();

  const onSubmit = (e) => {
    e.preventDefault();
    setSalvo(false);
    enviar(() => atualizarPerfil({ nome, metaRendaMensal: paraNumero(meta) }))
      .then((u) => {
        setUsuario(u);
        setSalvo(true);
      })
      .catch(() => {});
  };

  return (
    <>
      <header className="cabecalho">
        <h1>Perfil</h1>
      </header>
      <div className="grade-2">
        <section className="cartao">
          <h2>Seus dados</h2>
          <dl className="dados">
            <dt>Nome</dt>
            <dd>{usuario.nome}</dd>
            <dt>E-mail</dt>
            <dd>{usuario.email}</dd>
            <dt>Meta de renda mensal</dt>
            <dd>{usuario.metaRendaMensal != null ? dinheiro(usuario.metaRendaMensal) : 'Não definida'}</dd>
            <dt>Membro desde</dt>
            <dd>{dataBR(usuario.criadoEm)}</dd>
          </dl>
        </section>
        <form className="cartao" onSubmit={onSubmit}>
          <h2>Editar</h2>
          <Erro erro={erro} />
          {salvo && <div className="alerta ok">Perfil atualizado.</div>}
          <Campo rotulo="Nome" erro={erro?.campos?.nome}>
            <input value={nome} onChange={(e) => setNome(e.target.value)} required />
          </Campo>
          <Campo rotulo="Meta de renda mensal (opcional)" erro={erro?.campos?.metaRendaMensal} dica="Deixe vazio para não ter meta.">
            <input type="number" step="0.01" min="0" value={meta} onChange={(e) => setMeta(e.target.value)} placeholder="Ex.: 5000,00" />
          </Campo>
          <button className="primario" disabled={enviando}>
            {enviando ? 'Salvando…' : 'Salvar'}
          </button>
        </form>
      </div>
    </>
  );
}
