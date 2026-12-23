const formato = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' });

export const formatarData = (data: string) => formato.format(new Date(data));
