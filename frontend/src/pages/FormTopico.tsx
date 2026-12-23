import { useEffect, useState } from 'react';
import { Navigate, useNavigate, useParams } from 'react-router-dom';
import Aviso from '../components/Aviso';
import { useAuth } from '../context/AuthContext';
import { ErroApi, mensagemDoErro } from '../services/api';
import { buscarTopico, criarTopico, editarTopico, listarCursos } from '../services/forumService';

/** Serve para criar (/novo) e para editar (/topicos/:id/editar). */
export default function FormTopico() {
  const { id } = useParams();
  const { usuario, sair } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ titulo: '', mensagem: '', curso: '' });
  const [cursos, setCursos] = useState<string[]>([]);
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    listarCursos().then(setCursos).catch(() => setCursos([]));
    if (id) {
      buscarTopico(id)
        .then(({ titulo, mensagem, curso }) => setForm({ titulo, mensagem, curso }))
        .catch((e) => setErro(mensagemDoErro(e)));
    }
  }, [id]);

  if (!usuario) return <Navigate to="/entrar" replace state={{ voltarPara: id ? `/topicos/${id}/editar` : '/novo' }} />;

  const mudar = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
    setForm({ ...form, [e.target.name]: e.target.value });

  const enviar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      const topico = id ? await editarTopico(id, form) : await criarTopico(form);
      navigate(`/topicos/${topico.id}`);
    } catch (falha) {
      if (falha instanceof ErroApi && falha.status === 401) sair();
      setErro(mensagemDoErro(falha));
      setEnviando(false);
    }
  };

  return (
    <form className="formulario" onSubmit={enviar}>
      <h1>{id ? 'Editar pergunta' : 'Fazer uma pergunta'}</h1>
      <div className="campo">
        <label htmlFor="titulo">Título</label>
        <input id="titulo" name="titulo" required maxLength={150} value={form.titulo} onChange={mudar} aria-describedby="dica-titulo" />
        <small id="dica-titulo">Resuma o problema em uma frase, com a mensagem de erro se houver.</small>
      </div>
      <div className="campo">
        <label htmlFor="curso">Assunto</label>
        <input id="curso" name="curso" required maxLength={60} list="cursos" value={form.curso} onChange={mudar} />
        <datalist id="cursos">{cursos.map((nome) => <option key={nome} value={nome} />)}</datalist>
      </div>
      <div className="campo">
        <label htmlFor="mensagem">Detalhes</label>
        <textarea id="mensagem" name="mensagem" required maxLength={5000} rows={10} value={form.mensagem} onChange={mudar} aria-describedby="dica-mensagem" />
        <small id="dica-mensagem">Conte o que você tentou e o que esperava que acontecesse.</small>
      </div>
      {erro && <Aviso tipo="erro">{erro}</Aviso>}
      <div className="acoes">
        <button className="botao botao-principal" disabled={enviando}>{id ? 'Salvar pergunta' : 'Publicar pergunta'}</button>
        <button type="button" className="botao" onClick={() => navigate(-1)}>Cancelar</button>
      </div>
    </form>
  );
}
