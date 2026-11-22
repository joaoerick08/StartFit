const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

/** Valida o formulário de login/cadastro. Devolve um objeto { campo: mensagem } (vazio = válido). */
export function validarCredenciais({ nome, email, senha }, cadastro) {
  const erros = {};
  if (cadastro && !nome?.trim()) erros.nome = "Informe seu nome.";
  if (!EMAIL.test(email?.trim() || "")) erros.email = "Informe um e-mail válido.";
  if (!senha || (cadastro && senha.length < 6)) {
    erros.senha = cadastro ? "A senha deve ter ao menos 6 caracteres." : "Informe a senha.";
  }
  return erros;
}
