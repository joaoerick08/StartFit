// Guarda o token JWT e o nome do usuário no navegador.
export function salvarSessao({ token, nome }) {
  localStorage.setItem("token", token);
  localStorage.setItem("nome", nome);
}

export function limparSessao() {
  localStorage.removeItem("token");
  localStorage.removeItem("nome");
}

export function estaAutenticado() {
  return Boolean(localStorage.getItem("token"));
}

export function nomeDoUsuario() {
  return localStorage.getItem("nome") || "";
}
