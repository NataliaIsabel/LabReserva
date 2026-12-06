package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;

import java.util.List;

public interface LaboratorioService {
    /** Laboratórios que aceitam reserva (para selects e agenda). */
    List<LaboratorioDTO> listarAtivos(UsuarioLogadoDTO usuario);

    /** ADMIN vê todos; os demais, só os ativos. */
    List<LaboratorioDTO> listar(UsuarioLogadoDTO usuario);

    LaboratorioDTO buscar(UsuarioLogadoDTO usuario, long id);

    LaboratorioDTO buscarPorCodigo(UsuarioLogadoDTO usuario, String codigo);

    LaboratorioDTO criar(UsuarioLogadoDTO usuario, LaboratorioEntradaDTO dados);

    LaboratorioDTO atualizar(UsuarioLogadoDTO usuario, long id, LaboratorioEntradaDTO dados);

    LaboratorioDTO alterarAtivo(UsuarioLogadoDTO usuario, long id, boolean ativo);
}
