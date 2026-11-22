import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import Treino from "./Treino.jsx";
import api from "../services/api.js";

vi.mock("../services/api.js", async (original) => {
  const real = await original();
  return { ...real, default: { get: vi.fn(), post: vi.fn(), put: vi.fn() } };
});

const treino = {
  id: 1, rotinaNome: "Treino A",
  series: [
    { id: 11, exercicioId: 10, exercicioNome: "Agachamento livre", numero: 1, repeticoes: 12, carga: 20, concluida: false },
    { id: 12, exercicioId: 10, exercicioNome: "Agachamento livre", numero: 2, repeticoes: 12, carga: 20, concluida: false },
  ],
};

function abrir() {
  render(<MemoryRouter><Treino /></MemoryRouter>);
}

describe("Treino", () => {
  beforeEach(() => vi.clearAllMocks());

  it("sem treino aberto, lista as rotinas para iniciar", async () => {
    api.get.mockImplementation((url) =>
      url === "/treinos/em-andamento"
        ? Promise.resolve({ status: 204, data: "" })
        : Promise.resolve({ data: [{ id: 5, nome: "Treino A", itens: [{}, {}] }] }));
    abrir();
    expect(await screen.findByText("Treino A")).toBeInTheDocument();
    expect(screen.getByText("2 exercício(s)")).toBeInTheDocument();
  });

  it("marcar a série como concluída envia a atualização para a API", async () => {
    api.get.mockResolvedValue({ status: 200, data: treino });
    api.put.mockResolvedValue({ data: {} });
    abrir();

    await userEvent.click(await screen.findByLabelText("Concluir série 1 de Agachamento livre"));

    await waitFor(() => expect(api.put).toHaveBeenCalledWith("/treinos/series/11",
      { repeticoes: 12, carga: 20, concluida: true }));
    expect(screen.getByText("1 de 2 séries concluídas")).toBeInTheDocument();
  });

  it("mostra a mensagem da API ao tentar finalizar sem séries concluídas", async () => {
    api.get.mockResolvedValue({ status: 200, data: treino });
    api.post.mockRejectedValue({ response: { data: { mensagem: "Conclua ao menos uma série antes de finalizar o treino." } } });
    abrir();

    await userEvent.click(await screen.findByRole("button", { name: "Finalizar treino" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Conclua ao menos uma série");
  });
});
