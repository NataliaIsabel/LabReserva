package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.enums.Perfil;

import java.io.Serializable;

/**
 * S03 / D01: o único objeto guardado na sessão e a saída de /api/auth/me.
 * Só id, nome e perfil — nunca e-mail ou senha.
 */
public class UsuarioLogadoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final String nome;
    private final Perfil perfil;

    public UsuarioLogadoDTO(long id, String nome, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.perfil = perfil;
    }

    public long getId() { return id; }
    public String getNome() { return nome; }
    public Perfil getPerfil() { return perfil; }
    public boolean isAdmin() { return perfil == Perfil.ADMIN; }
    public boolean isPodeRecorrente() { return perfil.podeReservaRecorrente(); }
}