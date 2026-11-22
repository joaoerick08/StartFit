import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import Login from "./Login.jsx";
import api from "../services/api.js";

vi.mock("../services/api.js", async (original) => {
  const real = await original();
  return { ...real, default: { post: vi.fn(), get: vi.fn() } };
});

function abrir() {
  render(<MemoryRouter><Login /></MemoryRouter>);
}

describe("Login", () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it("mostra erros de validação sem chamar a API", async () => {
    abrir();
    await userEvent.click(screen.getByRole("button", { name: "Entrar" }));
    expect(screen.getByText("Informe um e-mail válido.")).toBeInTheDocument();
    expect(api.post).not.toHaveBeenCalled();
  });

  it("guarda o token após login bem-sucedido", async () => {
    api.post.mockResolvedValue({ data: { token: "abc", nome: "Ana" } });
    abrir();
    await userEvent.type(screen.getByLabelText("E-mail"), "ana@email.com");
    await userEvent.type(screen.getByLabelText("Senha"), "123456");
    await userEvent.click(screen.getByRole("button", { name: "Entrar" }));

    await waitFor(() => expect(localStorage.getItem("token")).toBe("abc"));
    expect(api.post).toHaveBeenCalledWith("/auth/login", { email: "ana@email.com", senha: "123456" });
  });

  it("exibe a mensagem da API quando o login falha", async () => {
    api.post.mockRejectedValue({ response: { data: { mensagem: "E-mail ou senha inválidos." } } });
    abrir();
    await userEvent.type(screen.getByLabelText("E-mail"), "ana@email.com");
    await userEvent.type(screen.getByLabelText("Senha"), "errada");
    await userEvent.click(screen.getByRole("button", { name: "Entrar" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("E-mail ou senha inválidos.");
    expect(localStorage.getItem("token")).toBeNull();
  });
});
