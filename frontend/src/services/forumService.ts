import { apiRequest } from './api';
import type { NovoTopico, Pagina, Sessao, Topico, TopicoResumo } from '../types';

const enviar = (method: string, corpo?: unknown): RequestInit => ({ method, body: corpo ? JSON.stringify(corpo) : undefined });

// Acesso
export const entrar = (username: string, senha: string) =>
  apiRequest<Sessao>('/login', enviar('POST', { username, senha }));
export const cadastrar = (username: string, senha: string) =>
  apiRequest<Sessao>('/cadastro', enviar('POST', { username, senha }));

// Tópicos
export const listarTopicos = (filtros: URLSearchParams) => apiRequest<Pagina<TopicoResumo>>(`/topicos?${filtros}`);
export const listarCursos = () => apiRequest<string[]>('/topicos/cursos');
export const buscarTopico = (id: string) => apiRequest<Topico>(`/topicos/${id}`);
export const criarTopico = (dados: NovoTopico) => apiRequest<Topico>('/topicos', enviar('POST', dados));
export const editarTopico = (id: string, dados: NovoTopico) => apiRequest<Topico>(`/topicos/${id}`, enviar('PUT', dados));
export const apagarTopico = (id: string) => apiRequest<void>(`/topicos/${id}`, enviar('DELETE'));

// Respostas: todas devolvem o tópico atualizado
export const responder = (topicoId: string, mensagem: string) =>
  apiRequest<Topico>(`/topicos/${topicoId}/respostas`, enviar('POST', { mensagem }));
export const editarResposta = (topicoId: string, id: number, mensagem: string) =>
  apiRequest<Topico>(`/topicos/${topicoId}/respostas/${id}`, enviar('PUT', { mensagem }));
export const apagarResposta = (topicoId: string, id: number) =>
  apiRequest<Topico>(`/topicos/${topicoId}/respostas/${id}`, enviar('DELETE'));
export const marcarSolucao = (topicoId: string, id: number) =>
  apiRequest<Topico>(`/topicos/${topicoId}/respostas/${id}/solucao`, enviar('PUT'));
