import { Navigate, NavLink, Outlet, useNavigate } from "react-router-dom";
import { estaAutenticado, limparSessao, nomeDoUsuario } from "../utils/sessao.js";

const itens = [
  { to: "/", rotulo: "Início" },
  { to: "/rotinas", rotulo: "Rotinas" },
  { to: "/treino", rotulo: "Treino" },
  { to: "/historico", rotulo: "Histórico" },
];

export default function Layout() {
  const navegar = useNavigate();
  if (!estaAutenticado()) return <Navigate to="/login" replace />;

  function sair() {
    limparSessao();
    navegar("/login", { replace: true });
  }

  return (
    <div className="mx-auto flex min-h-screen max-w-md flex-col bg-slate-50">
      <header className="flex items-center justify-between border-b border-slate-200 bg-white px-4 py-2 text-sm">
        <span className="text-slate-600">Olá, {nomeDoUsuario()}</span>
        <button type="button" onClick={sair} className="text-brand underline">Sair</button>
      </header>
      <main className="flex-1 p-4">
        <Outlet />
      </main>
      <nav className="sticky bottom-0 flex border-t border-slate-200 bg-white">
        {itens.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.to === "/"}
            className={({ isActive }) =>
              "flex-1 py-4 text-center text-sm " +
              (isActive ? "font-bold text-brand" : "text-slate-500")
            }
          >
            {item.rotulo}
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
