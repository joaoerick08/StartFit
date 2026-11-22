import { useEffect, useState } from "react";
import api, { mensagemDeErro } from "../services/api.js";
import { novoItem, paraRequisicao, validarRotina } from "../utils/rotina.js";

const campo = "w-full rounded border border-slate-300 px-2 py-1";

export default function Rotinas() {
  const [rotinas, setRotinas] = useState([]);
  const [exercicios, setExercicios] = useState([]);
  const [form, setForm] = useState(null); // null = lista; objeto = formulário aberto
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(true);

  async function carregar() {
    try {
      const [r, e] = await Promise.all([api.get("/rotinas"), api.get("/exercicios")]);
      setRotinas(r.data);
      setExercicios(e.data);
    } catch (err) {
      setErro(mensagemDeErro(err));
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => { carregar(); }, []);

  function nova() {
    setErro("");
    setForm({ id: null, nome: "", itens: [novoItem()] });
  }

  function editar(rotina) {
    setErro("");
    setForm({
      id: rotina.id,
      nome: rotina.nome,
      itens: rotina.itens.map((i) => ({
        exercicioId: i.exercicioId, series: i.series, repeticoes: i.repeticoes, cargaPlanejada: i.cargaPlanejada,
      })),
    });
  }

  function alterarItem(indice, campoItem, valor) {
    setForm({ ...form, itens: form.itens.map((it, i) => (i === indice ? { ...it, [campoItem]: valor } : it)) });
  }

  async function salvar(e) {
    e.preventDefault();
    const mensagem = validarRotina(form);
    if (mensagem) return setErro(mensagem);
    try {
      const corpo = paraRequisicao(form);
      if (form.id) await api.put(`/rotinas/${form.id}`, corpo);
      else await api.post("/rotinas", corpo);
      setForm(null);
      setErro("");
      await carregar();
    } catch (err) {
      setErro(mensagemDeErro(err));
    }
  }

  async function excluir(rotina) {
    if (!window.confirm(`Excluir a rotina "${rotina.nome}"? O histórico de treinos é mantido.`)) return;
    try {
      await api.delete(`/rotinas/${rotina.id}`);
      await carregar();
    } catch (err) {
      setErro(mensagemDeErro(err));
    }
  }

  if (carregando) return <p className="text-slate-600">Carregando...</p>;

  if (form) {
    return (
      <form onSubmit={salvar} className="space-y-3">
        <h1 className="text-2xl font-bold text-brand">{form.id ? "Editar rotina" : "Nova rotina"}</h1>
        <div>
          <label htmlFor="nome-rotina" className="mb-1 block text-sm">Nome da rotina</label>
          <input id="nome-rotina" className={campo} value={form.nome}
            onChange={(e) => setForm({ ...form, nome: e.target.value })} placeholder="Ex.: Treino A - Pernas" />
        </div>

        {form.itens.map((item, i) => (
          <div key={i} className="space-y-2 rounded-lg border border-slate-200 bg-white p-3">
            <select aria-label={`Exercício ${i + 1}`} className={campo} value={item.exercicioId}
              onChange={(e) => alterarItem(i, "exercicioId", e.target.value)}>
              <option value="">Escolha o exercício</option>
              {exercicios.map((ex) => (
                <option key={ex.id} value={ex.id}>{ex.grupoMuscular} - {ex.nome}</option>
              ))}
            </select>
            <div className="grid grid-cols-3 gap-2 text-sm">
              <label>Séries
                <input type="number" min="1" className={campo} value={item.series}
                  onChange={(e) => alterarItem(i, "series", e.target.value)} />
              </label>
              <label>Repetições
                <input type="number" min="1" className={campo} value={item.repeticoes}
                  onChange={(e) => alterarItem(i, "repeticoes", e.target.value)} />
              </label>
              <label>Carga (kg)
                <input type="number" min="0" step="0.5" className={campo} value={item.cargaPlanejada}
                  onChange={(e) => alterarItem(i, "cargaPlanejada", e.target.value)} />
              </label>
            </div>
            {form.itens.length > 1 && (
              <button type="button" className="text-sm text-red-600 underline"
                onClick={() => setForm({ ...form, itens: form.itens.filter((_, j) => j !== i) })}>
                Remover exercício
              </button>
            )}
          </div>
        ))}

        <button type="button" className="text-sm text-brand underline"
          onClick={() => setForm({ ...form, itens: [...form.itens, novoItem()] })}>
          + Adicionar exercício
        </button>

        {erro && <p role="alert" className="rounded bg-red-50 p-2 text-sm text-red-700">{erro}</p>}

        <div className="flex gap-2">
          <button type="submit" className="flex-1 rounded-lg bg-brand py-3 font-bold text-white">Salvar</button>
          <button type="button" className="flex-1 rounded-lg border border-slate-300 py-3"
            onClick={() => { setForm(null); setErro(""); }}>Cancelar</button>
        </div>
      </form>
    );
  }

  return (
    <section className="space-y-3">
      <h1 className="text-2xl font-bold text-brand">Minhas rotinas</h1>
      {erro && <p role="alert" className="rounded bg-red-50 p-2 text-sm text-red-700">{erro}</p>}
      {rotinas.length === 0 && (
        <p className="text-slate-600">Você ainda não tem rotinas. Crie a primeira para começar a treinar.</p>
      )}
      {rotinas.map((r) => (
        <article key={r.id} className="rounded-lg border border-slate-200 bg-white p-3">
          <h2 className="font-bold">{r.nome}</h2>
          <ul className="my-2 text-sm text-slate-600">
            {r.itens.map((i) => (
              <li key={i.id}>{i.exercicioNome}: {i.series}x{i.repeticoes}{Number(i.cargaPlanejada) > 0 ? ` - ${i.cargaPlanejada} kg` : ""}</li>
            ))}
          </ul>
          <div className="flex gap-4 text-sm">
            <button type="button" className="text-brand underline" onClick={() => editar(r)}>Editar</button>
            <button type="button" className="text-red-600 underline" onClick={() => excluir(r)}>Excluir</button>
          </div>
        </article>
      ))}
      <button type="button" onClick={nova} className="w-full rounded-lg bg-brand py-3 font-bold text-white">
        Nova rotina
      </button>
    </section>
  );
}
