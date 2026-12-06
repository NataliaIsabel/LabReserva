package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;

import java.util.List;

/** L01: contrato de laboratórios. Todas as operações recebem o usuário autenticado (L03). */
public interface LaboratorioService {
    /** Laboratórios que aceitam reserva (para selects e agenda). */
    List<Laboratorio> listarAtivos(UsuarioLogadoDTO usuario);

    /** ADMIN vê todos; os demais, só os ativos. */
    List<Laboratorio> listar(UsuarioLogadoDTO usuario);

    Laboratorio buscar(UsuarioLogadoDTO usuario, long id);

    /** Laboratório pedido ou, se o id for nulo, o primeiro ativo (abertura da agenda). */
    Laboratorio buscarOuPrimeiroAtivo(UsuarioLogadoDTO usuario, Long id);

    Laboratorio buscarPorCodigo(UsuarioLogadoDTO usuario, String codigo);

    Laboratorio criar(UsuarioLogadoDTO usuario, Laboratorio laboratorio);

    Laboratorio atualizar(UsuarioLogadoDTO usuario, Laboratorio laboratorio);

    /** API (D01): cria a partir do DTO de entrada, nunca da entidade. */
    Laboratorio criar(UsuarioLogadoDTO usuario, LaboratorioEntradaDTO entrada);

    /** API (D01): atualiza o laboratório {id} a partir do DTO de entrada. */
    Laboratorio atualizar(UsuarioLogadoDTO usuario, long id, LaboratorioEntradaDTO entrada);

    Laboratorio alterarAtivo(UsuarioLogadoDTO usuario, long id, boolean ativo);
}
