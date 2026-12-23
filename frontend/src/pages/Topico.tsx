import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Aviso from '../components/Aviso';
import RespostaItem from '../components/RespostaItem';
import { useAuth } from '../context/AuthContext';
import { ErroApi, mensagemDoErro } from '../services/api';
import { formatarData } from '../services/datas';
import { apagarResposta, apagarTopico, buscarTopico, editarResposta, marcarSolucao, responder } from '../services/forumService';
import type { Topico as TopicoTipo } from '../types';

export default function Topico() {
  const { id = '' } = useParams();
  const { usuario, podeAlterar, sair } = useAuth();
  const navigate = useNavigate();
  const [topico, setTopico] = useState<TopicoTipo | null>(null);
  const [texto, setTexto] = useState('');
  const [erro, setErro] = useState('');

  useEffect(() => {
    buscarTopico(id).then(setTopico).catch((e) => setErro(mensagemDoErro(e)));
  }, [id]);

  /** Executa uma ação, atualiza a tela e mostra o erro se falhar. */
  const executar = async (acao: Promise<TopicoTipo>) => {
    setErro('');
    try {
      setTopico(await acao);
      return true;
    } catch (e) {
      if (e instanceof ErroApi && e.status === 401) sair();
      setErro(mensagemDoErro(e));
      return false;
    }
  };

  const enviarResposta = async (e: React.FormEvent) => {
    e.preventDefault();
    if (await executar(responder(id, texto))) setTexto('');
  };

  const removerTopico = async () => {
    if (!window.confirm('Apagar esta pergunta e todas as respostas?')) return;
    try {
      await apagarTopico(id);
      navigate('/');
    } catch (e) {
      setErro(mensagemDoErro(e));
    }
  };

  const removerResposta = (respostaId: number) => {
    if (window.confirm('Apagar esta resposta?')) executar(apagarResposta(id, respostaId));
  };

  if (!topico) return erro ? <Aviso tipo="erro">{erro}</Aviso> : <Aviso>Carregando a pergunta…</Aviso>;

  // A solução aparece primeiro
  const respostas = [...topico.respostas].sort((a, b) => Number(b.solucao) - Number(a.solucao));

  return (
    <article className="pagina-topico">
      <Link to="/" className="voltar">Todas as perguntas</Link>
      <h1>{topico.titulo}</h1>
      <p className="detalhe">
        <span className="assunto">{topico.curso}</span>
        <span className={topico.estado === 'RESOLVIDO' ? 'texto-resolvida' : ''}>
          {topico.estado === 'RESOLVIDO' ? 'Resolvida' : 'Sem solução'}
        </span>
      </p>
      <p className="mensagem pergunta">{topico.mensagem}</p>
      <div className="rodape-mensagem">
        <span><strong>{topico.autor}</strong> em {formatarData(topico.dataCriacao)}</span>
        {podeAlterar(topico.autor) && (
          <div className="acoes">
            <Link to={`/topicos/${id}/editar`} className="botao-texto">Editar</Link>
            <button className="botao-texto botao-perigo" onClick={removerTopico}>Apagar</button>
          </div>
        )}
      </div>

      <h2>{respostas.length === 0 ? 'Ainda sem respostas' : respostas.length === 1 ? '1 resposta' : `${respostas.length} respostas`}</h2>
      <ul className="respostas">
        {respostas.map((resposta) => (
          <RespostaItem
            key={resposta.id}
            resposta={resposta}
            podeEscolher={podeAlterar(topico.autor)}
            onEscolher={() => executar(marcarSolucao(id, resposta.id))}
            onEditar={(mensagem) => executar(editarResposta(id, resposta.id, mensagem))}
            onApagar={() => removerResposta(resposta.id)}
          />
        ))}
      </ul>

      {erro && <Aviso tipo="erro">{erro}</Aviso>}
      {usuario ? (
        <form className="nova-resposta" onSubmit={enviarResposta}>
          <div className="campo">
            <label htmlFor="resposta">Sua resposta</label>
            <textarea id="resposta" required maxLength={5000} value={texto} onChange={(e) => setTexto(e.target.value)} />
          </div>
          <button className="botao botao-principal">Responder</button>
        </form>
      ) : (
        <p className="convite"><Link to="/entrar" state={{ voltarPara: `/topicos/${id}` }}>Entre na sua conta</Link> para responder.</p>
      )}
    </article>
  );
}
