import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import Aviso from '../components/Aviso';
import { mensagemDoErro } from '../services/api';
import { formatarData } from '../services/datas';
import { listarCursos, listarTopicos } from '../services/forumService';
import type { Pagina, TopicoResumo } from '../types';

export default function Topicos() {
  // Os filtros ficam no endereço da página: voltar e compartilhar funcionam.
  const [filtros, setFiltros] = useSearchParams();
  const [texto, setTexto] = useState(filtros.get('texto') ?? '');
  const [dados, setDados] = useState<Pagina<TopicoResumo> | null>(null);
  const [cursos, setCursos] = useState<string[]>([]);
  const [erro, setErro] = useState('');

  const curso = filtros.get('curso') ?? '';
  const estado = filtros.get('estado') ?? '';

  useEffect(() => {
    listarCursos().then(setCursos).catch(() => setCursos([]));
  }, []);

  useEffect(() => {
    let atual = true;
    setErro('');
    listarTopicos(filtros)
      .then((pagina) => atual && setDados(pagina))
      .catch((e) => atual && setErro(mensagemDoErro(e)));
    return () => {
      atual = false;
    };
  }, [filtros]);

  /** Troca um filtro e volta para a primeira página. */
  const filtrar = (nome: string, valor: string) => {
    const novos = new URLSearchParams(filtros);
    if (valor) novos.set(nome, valor);
    else novos.delete(nome);
    if (nome !== 'pagina') novos.delete('pagina');
    setFiltros(novos);
  };

  return (
    <div className="pagina-topicos">
      <aside>
        <Link to="/novo" className="botao botao-principal">Fazer uma pergunta</Link>
        <div className="campo">
          <label htmlFor="estado">Situação</label>
          <select id="estado" value={estado} onChange={(e) => filtrar('estado', e.target.value)}>
            <option value="">Todas</option>
            <option value="ABERTO">Sem solução</option>
            <option value="RESOLVIDO">Resolvidas</option>
          </select>
        </div>
        <div className="campo">
          <label htmlFor="curso">Assunto</label>
          <select id="curso" value={curso} onChange={(e) => filtrar('curso', e.target.value)}>
            <option value="">Todos</option>
            {cursos.map((nome) => <option key={nome}>{nome}</option>)}
          </select>
        </div>
      </aside>

      <section>
        <h1>Dúvidas de quem programa</h1>
        <form className="busca" role="search" onSubmit={(e) => { e.preventDefault(); filtrar('texto', texto.trim()); }}>
          <div className="campo">
            <label htmlFor="busca" className="so-leitor">Buscar nas perguntas</label>
            <input id="busca" type="search" placeholder="Busque por erro, tecnologia ou palavra" value={texto} onChange={(e) => setTexto(e.target.value)} />
          </div>
          <button className="botao">Buscar</button>
        </form>

        {erro && <Aviso tipo="erro">{erro}</Aviso>}
        {!dados && !erro && <Aviso>Carregando perguntas…</Aviso>}
        {dados?.itens.length === 0 && (
          <Aviso>Nenhuma pergunta com esses filtros. Mude a busca ou faça a primeira pergunta.</Aviso>
        )}

        <ul className="topicos">
          {dados?.itens.map((topico) => (
            <li key={topico.id} className="topico">
              <div className={`contagem ${topico.estado === 'RESOLVIDO' ? 'resolvida' : ''}`}>
                <strong className="numero">{topico.totalRespostas}</strong>
                <span>{topico.totalRespostas === 1 ? 'resposta' : 'respostas'}</span>
              </div>
              <div>
                <h2><Link to={`/topicos/${topico.id}`}>{topico.titulo}</Link></h2>
                <p className="detalhe">
                  <span className="assunto">{topico.curso}</span>
                  <span className={topico.estado === 'RESOLVIDO' ? 'texto-resolvida' : ''}>
                    {topico.estado === 'RESOLVIDO' ? 'Resolvida' : 'Sem solução'}
                  </span>
                  <span>{topico.autor}, {formatarData(topico.dataCriacao)}</span>
                </p>
              </div>
            </li>
          ))}
        </ul>

        {dados && dados.totalPaginas > 1 && (
          <nav className="paginas" aria-label="Páginas">
            <button className="botao" disabled={dados.pagina === 0} onClick={() => filtrar('pagina', String(dados.pagina - 1))}>Anterior</button>
            <span className="numero">Página {dados.pagina + 1} de {dados.totalPaginas}</span>
            <button className="botao" disabled={dados.pagina + 1 >= dados.totalPaginas} onClick={() => filtrar('pagina', String(dados.pagina + 1))}>Próxima</button>
          </nav>
        )}
      </section>
    </div>
  );
}
