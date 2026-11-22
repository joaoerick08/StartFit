import { useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import api, { mensagemDeErro } from "../services/api.js";
import { estaAutenticado, salvarSessao } from "../utils/sessao.js";
import { validarCredenciais } from "../utils/validacao.js";

export default function Login() {
  const navegar = useNavigate();
  const [cadastro, setCadastro] = useState(false);
  const [form, setForm] = useState({ nome: "", email: "", senha: "" });
  const [erros, setErros] = useState({});
  const [erroApi, setErroApi] = useState("");
  const [enviando, setEnviando] = useState(false);

  if (estaAutenticado()) return <Navigate to="/" replace />;

  const alterar = (campo) => (e) => setForm({ ...form, [campo]: e.target.value });

  async function enviar(e) {
    e.preventDefault();
    setErroApi("");
    const errosForm = validarCredenciais(form, cadastro);
    setErros(errosForm);
    if (Object.keys(errosForm).length > 0) return;

    setEnviando(true);
    try {
      const corpo = cadastro
        ? { nome: form.nome, email: form.email, senha: form.senha }
        : { email: form.email, senha: form.senha };
      const { data } = await api.post(cadastro ? "/auth/register" : "/auth/login", corpo);
      salvarSessao(data);
      navegar("/", { replace: true });
    } catch (erro) {
      setErroApi(mensagemDeErro(erro));
    } finally {
      setEnviando(false);
    }
  }

  const campo = "w-full rounded-lg border border-slate-300 px-3 py-2";

  return (
    <main className="mx-auto flex min-h-screen max-w-md flex-col justify-center p-6">
      <h1 className="mb-1 text-center text-3xl font-bold text-brand">FitStart</h1>
      <p className="mb-6 text-center text-slate-600">Seu primeiro passo no treino</p>

      <form onSubmit={enviar} noValidate className="space-y-3">
        {cadastro && (
          <div>
            <label htmlFor="nome" className="mb-1 block text-sm">Nome</label>
            <input id="nome" className={campo} value={form.nome} onChange={alterar("nome")} />
            {erros.nome && <p className="text-sm text-red-600">{erros.nome}</p>}
          </div>
        )}
        <div>
          <label htmlFor="email" className="mb-1 block text-sm">E-mail</label>
          <input id="email" type="email" className={campo} value={form.email} onChange={alterar("email")} />
          {erros.email && <p className="text-sm text-red-600">{erros.email}</p>}
        </div>
        <div>
          <label htmlFor="senha" className="mb-1 block text-sm">Senha</label>
          <input id="senha" type="password" className={campo} value={form.senha} onChange={alterar("senha")} />
          {erros.senha && <p className="text-sm text-red-600">{erros.senha}</p>}
        </div>

        {erroApi && <p role="alert" className="rounded bg-red-50 p-2 text-sm text-red-700">{erroApi}</p>}

        <button type="submit" disabled={enviando}
          className="w-full rounded-lg bg-brand py-3 font-bold text-white disabled:opacity-60">
          {enviando ? "Aguarde..." : cadastro ? "Criar conta" : "Entrar"}
        </button>
      </form>

      <button type="button" className="mt-4 text-center text-sm text-brand underline"
        onClick={() => { setCadastro(!cadastro); setErros({}); setErroApi(""); }}>
        {cadastro ? "Já tenho conta" : "Ainda não tenho conta"}
      </button>
    </main>
  );
}
