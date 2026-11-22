import axios from "axios";
import { limparSessao } from "../utils/sessao.js";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "http://localhost:8080",
});

// Envia o token JWT em todas as requisições autenticadas.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Sessão expirada ou token inválido: volta para a tela de login.
api.interceptors.response.use(
  (resposta) => resposta,
  (erro) => {
    const noLogin = window.location.pathname === "/login";
    if (erro.response?.status === 401 && !noLogin) {
      limparSessao();
      window.location.assign("/login");
    }
    return Promise.reject(erro);
  }
);

/** Extrai a mensagem de erro devolvida pela API. */
export function mensagemDeErro(erro) {
  return erro.response?.data?.mensagem || "Não foi possível falar com o servidor.";
}

export default api;
