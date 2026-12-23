import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Cabecalho() {
  const { usuario, sair } = useAuth();
  return (
    <header className="topo">
      <div className="topo-conteudo">
        <Link to="/" className="marca">ForumHub</Link>
        {usuario ? (
          <div className="conta">
            <span>{usuario.username}</span>
            <button className="botao-texto" onClick={sair}>Sair</button>
          </div>
        ) : (
          <Link to="/entrar" className="link-entrar">Entrar</Link>
        )}
      </div>
    </header>
  );
}
