import { createContext, useContext, useState } from 'react';
import type { ReactNode } from 'react';
import type { Sessao } from '../types';

interface AuthContextType {
  usuario: Sessao | null;
  iniciarSessao: (sessao: Sessao) => void;
  sair: () => void;
  /** O autor cuida do que escreveu; o moderador cuida de tudo. O servidor confere de novo. */
  podeAlterar: (autor: string) => boolean;
}

const AuthContext = createContext<AuthContextType | null>(null);

function lerSessao(): Sessao | null {
  try {
    return JSON.parse(localStorage.getItem('sessao') || 'null');
  } catch {
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<Sessao | null>(lerSessao);

  const iniciarSessao = (sessao: Sessao) => {
    localStorage.setItem('token', sessao.token);
    localStorage.setItem('sessao', JSON.stringify(sessao));
    setUsuario(sessao);
  };

  const sair = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('sessao');
    setUsuario(null);
  };

  const podeAlterar = (autor: string) =>
    usuario !== null && (usuario.username === autor || usuario.perfil === 'MODERADOR');

  return (
    <AuthContext.Provider value={{ usuario, iniciarSessao, sair, podeAlterar }}>{children}</AuthContext.Provider>
  );
}

export function useAuth() {
  const contexto = useContext(AuthContext);
  if (!contexto) throw new Error('useAuth precisa estar dentro de AuthProvider');
  return contexto;
}
