package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.service.excecao.AcessoNegadoException;

/** Regras de perfil reaproveitadas pelos serviços (L02). */
final class Permissoes {
    private Permissoes() { }

    static void exigirLogado(UsuarioLogadoDTO u) {
        if (u == null) throw new AcessoNegadoException("É preciso estar autenticado.");
    }

    static void exigirAdmin(UsuarioLogadoDTO u) {
        exigirLogado(u);
        if (u.getPerfil() != Perfil.ADMIN) {
            throw new AcessoNegadoException("Operação permitida apenas para o administrador.");
        }
    }
}
