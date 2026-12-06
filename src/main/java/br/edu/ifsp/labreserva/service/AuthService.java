package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;

public interface AuthService {
    /**
     * S01: autentica por e-mail e senha.
     * @throws br.edu.ifsp.labreserva.service.excecao.CredenciaisInvalidasException
     *         com a MESMA mensagem para e-mail inexistente e senha errada
     */
    UsuarioLogadoDTO autenticar(String email, String senha);
}
