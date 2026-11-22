import { describe, expect, it } from "vitest";
import { validarCredenciais } from "./validacao.js";

describe("validarCredenciais", () => {
  it("aceita um cadastro completo", () => {
    expect(validarCredenciais({ nome: "Ana", email: "ana@email.com", senha: "123456" }, true)).toEqual({});
  });

  it("exige nome apenas no cadastro", () => {
    const base = { nome: "", email: "ana@email.com", senha: "123456" };
    expect(validarCredenciais(base, true).nome).toBeDefined();
    expect(validarCredenciais(base, false).nome).toBeUndefined();
  });

  it("recusa e-mail inválido", () => {
    expect(validarCredenciais({ email: "sem-arroba", senha: "123456" }, false).email).toBeDefined();
  });

  it("recusa senha curta no cadastro, mas não no login", () => {
    const dados = { nome: "Ana", email: "ana@email.com", senha: "123" };
    expect(validarCredenciais(dados, true).senha).toBeDefined();
    expect(validarCredenciais(dados, false).senha).toBeUndefined();
  });
});
