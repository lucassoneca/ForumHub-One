export type Estado = 'ABERTO' | 'RESOLVIDO';

export interface Sessao {
  token: string;
  username: string;
  perfil: 'USUARIO' | 'MODERADOR';
}

export interface Resposta {
  id: number;
  mensagem: string;
  autor: string;
  solucao: boolean;
  dataCriacao: string;
}

export interface TopicoResumo {
  id: number;
  titulo: string;
  curso: string;
  estado: Estado;
  autor: string;
  dataCriacao: string;
  totalRespostas: number;
}

export interface Topico extends Omit<TopicoResumo, 'totalRespostas'> {
  mensagem: string;
  respostas: Resposta[];
}

export interface NovoTopico {
  titulo: string;
  mensagem: string;
  curso: string;
}

export interface Pagina<T> {
  itens: T[];
  pagina: number;
  totalPaginas: number;
  totalItens: number;
}
