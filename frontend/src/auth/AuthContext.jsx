import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { clearToken, getToken, setOnUnauthorized, setToken } from '../api/client.js';
import * as ep from '../api/endpoints.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null);
  const [carregando, setCarregando] = useState(Boolean(getToken()));

  const sair = useCallback(() => {
    clearToken();
    setUsuario(null);
  }, []);

  useEffect(() => {
    setOnUnauthorized(() => setUsuario(null));
    if (!getToken()) return;
    // Já tinha token salvo: confere com o backend quem é o usuário.
    ep.buscarPerfil()
      .then(setUsuario)
      .catch(() => sair())
      .finally(() => setCarregando(false));
  }, [sair]);

  const entrar = async (email, senha) => {
    const resp = await ep.login({ email, senha });
    setToken(resp.token);
    setUsuario(resp.usuario);
  };

  return (
    <AuthContext.Provider value={{ usuario, setUsuario, carregando, entrar, sair }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
