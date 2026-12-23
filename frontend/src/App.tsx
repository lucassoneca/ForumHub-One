import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import Cabecalho from './components/Cabecalho';
import { AuthProvider } from './context/AuthContext';
import Entrar from './pages/Entrar';
import FormTopico from './pages/FormTopico';
import Topico from './pages/Topico';
import Topicos from './pages/Topicos';

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Cabecalho />
        <main>
          <Routes>
            <Route path="/" element={<Topicos />} />
            <Route path="/novo" element={<FormTopico />} />
            <Route path="/topicos/:id" element={<Topico />} />
            <Route path="/topicos/:id/editar" element={<FormTopico />} />
            <Route path="/entrar" element={<Entrar />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>
        <footer>
          Fórum de demonstração, com perguntas de exemplo. <a href="/api/docs">Documentação da API</a>
        </footer>
      </AuthProvider>
    </BrowserRouter>
  );
}
