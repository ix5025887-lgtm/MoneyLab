import { useCallback, useEffect, useState } from 'react';

// Carrega dados de uma função assíncrona e expõe { dados, erro, carregando, recarregar }.
export function useCarregar(fn, deps) {
  const [estado, setEstado] = useState({ dados: null, erro: null, carregando: true });
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const recarregar = useCallback(() => {
    setEstado((s) => ({ ...s, carregando: true }));
    return fn()
      .then((dados) => setEstado({ dados, erro: null, carregando: false }))
      .catch((erro) => setEstado({ dados: null, erro, carregando: false }));
  }, deps);
  useEffect(() => {
    recarregar();
  }, [recarregar]);
  return { ...estado, recarregar };
}

export function Erro({ erro }) {
  if (!erro) return null;
  return (
    <div className="alerta erro" role="alert">
      <strong>{erro.status ? `Erro ${erro.status}: ` : ''}</strong>
      {erro.message}
      {erro.campos && (
        <ul>
          {Object.entries(erro.campos).map(([campo, msg]) => (
            <li key={campo}>
              <code>{campo}</code>: {msg}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

export function Campo({ rotulo, erro, children, dica }) {
  return (
    <label className="campo">
      <span>{rotulo}</span>
      {children}
      {dica && <small className="dica">{dica}</small>}
      {erro && <small className="erro-campo">{erro}</small>}
    </label>
  );
}

export function Carregando() {
  return <p className="muted">Carregando…</p>;
}

export function Vazio({ children }) {
  return <p className="vazio">{children}</p>;
}

export function SeletorMes({ valor, onChange }) {
  return (
    <label className="seletor-mes">
      <span>Mês</span>
      <input type="month" value={valor} onChange={(e) => e.target.value && onChange(e.target.value)} />
    </label>
  );
}

// Envia um formulário tratando "enviando" e erro.
export function useEnvio() {
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState(null);
  const enviar = async (fn) => {
    setEnviando(true);
    setErro(null);
    try {
      return await fn();
    } catch (e) {
      setErro(e);
      throw e;
    } finally {
      setEnviando(false);
    }
  };
  return { enviando, erro, setErro, enviar };
}
