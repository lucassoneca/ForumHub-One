import { useState } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import Aviso from '../components/Aviso';
import { useAuth } from '../context/AuthContext';
import { mensagemDoErro } from '../services/api';
import { cadastrar, entrar } from '../services/forumService';

export default function Entrar() {
  const { usuario, iniciarSessao } = useAuth();
  const destino = useLocation().state?.voltarPara ?? '/';
  const [novaConta, setNovaConta] = useState(false);
  const [username, setUsername] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);

  if (usuario) return <Navigate to={destino} replace />;

  const enviar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      iniciarSessao(await (novaConta ? cadastrar : entrar)(username, senha));
    } catch (falha) {
      setErro(mensagemDoErro(falha));
      setEnviando(false);
    }
  };

  return (
    <form className="formulario formulario-curto" onSubmit={enviar}>
      <h1>{novaConta ? 'Criar conta' : 'Entrar'}</h1>
      <div className="campo">
        <label htmlFor="username">Usuário</label>
        <input id="username" required autoComplete="username" autoCapitalize="none" maxLength={30} value={username} onChange={(e) => setUsername(e.target.value.toLowerCase())} />
        {novaConta && <small>De 3 a 30 letras, números ou _. É o nome que aparece nas perguntas.</small>}
      </div>
      <div className="campo">
        <label htmlFor="senha">Senha</label>
        <input id="senha" type="password" required minLength={novaConta ? 8 : 1} maxLength={72} autoComplete={novaConta ? 'new-password' : 'current-password'} value={senha} onChange={(e) => setSenha(e.target.value)} />
        {novaConta && <small>Pelo menos 8 caracteres. Este é um site de demonstração: não repita uma senha que você já usa.</small>}
      </div>
      {erro && <Aviso tipo="erro">{erro}</Aviso>}
      <button className="botao botao-principal" disabled={enviando}>{novaConta ? 'Criar conta' : 'Entrar'}</button>
      <button type="button" className="botao-texto" onClick={() => { setNovaConta(!novaConta); setErro(''); }}>
        {novaConta ? 'Já tenho uma conta' : 'Criar uma conta'}
      </button>
    </form>
  );
}
