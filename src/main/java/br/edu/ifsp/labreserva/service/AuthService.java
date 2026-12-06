package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.excecao.CredenciaisInvalidasException;

import java.util.Optional;

/** S01: login por e-mail e senha (hash PBKDF2). */
public class AuthService {

    /** A mesma mensagem nos dois casos não revela quais e-mails existem. */
    static final String MENSAGEM_FALHA = "E-mail ou senha inválidos.";

    private final ConnectionFactory fabrica;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public AuthService(ConnectionFactory fabrica) {
        this.fabrica = fabrica;
    }

    public UsuarioLogadoDTO autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isEmpty()) {
            throw new CredenciaisInvalidasException(MENSAGEM_FALHA);
        }
        Optional<Usuario> usuario = Transacao.ler(fabrica, c -> usuarioDAO.buscarPorEmail(c, email.trim().toLowerCase()));
        if (usuario.isEmpty() || !SenhaHasher.confere(senha, usuario.get().getSenhaHash())) {
            throw new CredenciaisInvalidasException(MENSAGEM_FALHA);
        }
        Usuario u = usuario.get();
        return new UsuarioLogadoDTO(u.getId(), u.getNome(), u.getPerfil());   // S03: só id, nome e perfil
    }
}
