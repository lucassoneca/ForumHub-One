import { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { formatarData } from '../services/datas';
import type { Resposta } from '../types';

interface RespostaItemProps {
  resposta: Resposta;
  podeEscolher: boolean;
  onEscolher: () => void;
  onEditar: (mensagem: string) => Promise<boolean>;
  onApagar: () => void;
}

export default function RespostaItem({ resposta, podeEscolher, onEscolher, onEditar, onApagar }: RespostaItemProps) {
  const { podeAlterar } = useAuth();
  const [editando, setEditando] = useState(false);
  const [texto, setTexto] = useState(resposta.mensagem);

  const salvar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (await onEditar(texto)) setEditando(false);
  };

  return (
    <li className={resposta.solucao ? 'resposta solucao' : 'resposta'}>
      {resposta.solucao && <p className="selo-solucao">Esta resposta resolveu a dúvida</p>}
      {editando ? (
        <form onSubmit={salvar} className="campo">
          <label htmlFor={`editar-${resposta.id}`}>Editar resposta</label>
          <textarea id={`editar-${resposta.id}`} required maxLength={5000} value={texto} onChange={(e) => setTexto(e.target.value)} />
          <div className="acoes">
            <button className="botao botao-principal">Salvar</button>
            <button type="button" className="botao" onClick={() => setEditando(false)}>Cancelar</button>
          </div>
        </form>
      ) : (
        <p className="mensagem">{resposta.mensagem}</p>
      )}
      <div className="rodape-mensagem">
        <span><strong>{resposta.autor}</strong> em {formatarData(resposta.dataCriacao)}</span>
        {!editando && (
          <div className="acoes">
            {podeEscolher && !resposta.solucao && (
              <button className="botao-texto" onClick={onEscolher}>Resolveu minha dúvida</button>
            )}
            {podeAlterar(resposta.autor) && (
              <>
                <button className="botao-texto" onClick={() => setEditando(true)}>Editar</button>
                <button className="botao-texto botao-perigo" onClick={onApagar}>Apagar</button>
              </>
            )}
          </div>
        )}
      </div>
    </li>
  );
}
