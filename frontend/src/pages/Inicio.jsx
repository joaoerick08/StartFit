import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api.js";
import { formatarData } from "../utils/treino.js";

export default function Inicio() {
  const [andamento, setAndamento] = useState(false);
  const [ultimo, setUltimo] = useState(null);

  useEffect(() => {
    api.get("/treinos/em-andamento").then((r) => setAndamento(r.status === 200 && Boolean(r.data))).catch(() => {});
    api.get("/treinos").then((r) => setUltimo(r.data[0] || null)).catch(() => {});
  }, []);

  return (
    <section className="space-y-4">
      <h1 className="text-2xl font-bold text-brand">Bora treinar?</h1>
      <Link to="/treino" className="block rounded-lg bg-brand py-4 text-center font-bold text-white">
        {andamento ? "Continuar treino em andamento" : "Iniciar treino"}
      </Link>
      <div className="rounded-lg border border-slate-200 bg-white p-3 text-sm">
        <h2 className="mb-1 font-bold">Último treino</h2>
        {ultimo ? (
          <p className="text-slate-600">{ultimo.rotinaNome} em {formatarData(ultimo.finalizadoEm)}</p>
        ) : (
          <p className="text-slate-600">Você ainda não finalizou nenhum treino.</p>
        )}
      </div>
    </section>
  );
}
