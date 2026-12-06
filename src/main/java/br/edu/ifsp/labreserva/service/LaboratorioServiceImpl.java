package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.dto.MontadorDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.excecao.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.excecao.NaoEncontradoException;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;

import java.util.List;
import java.util.Optional;

public class LaboratorioServiceImpl implements LaboratorioService {

    private final ConnectionFactory fabrica;
    private final LaboratorioDAO dao = new LaboratorioDAO();
    private final LaboratorioValidator validator = new LaboratorioValidator();

    public LaboratorioServiceImpl(ConnectionFactory fabrica) {
        this.fabrica = fabrica;
    }

    @Override
    public List<LaboratorioDTO> listarAtivos(UsuarioLogadoDTO usuario) {
        Permissoes.exigirLogado(usuario);
        return Transacao.ler(fabrica, c -> dao.listar(c, true)).stream().map(MontadorDTO::laboratorio).toList();
    }

    @Override
    public List<LaboratorioDTO> listar(UsuarioLogadoDTO usuario) {
        Permissoes.exigirLogado(usuario);
        boolean somenteAtivos = !usuario.isAdmin();
        return Transacao.ler(fabrica, c -> dao.listar(c, somenteAtivos)).stream().map(MontadorDTO::laboratorio).toList();
    }

    @Override
    public LaboratorioDTO buscar(UsuarioLogadoDTO usuario, long id) {
        Permissoes.exigirLogado(usuario);
        return Transacao.ler(fabrica, c -> dao.buscarPorId(c, id))
                .map(MontadorDTO::laboratorio)
                .orElseThrow(() -> new NaoEncontradoException("Laboratório " + id + " não encontrado."));
    }

    @Override
    public LaboratorioDTO buscarPorCodigo(UsuarioLogadoDTO usuario, String codigo) {
        Permissoes.exigirLogado(usuario);
        String cod = codigo == null ? "" : codigo.trim().toUpperCase();
        return Transacao.ler(fabrica, c -> dao.buscarPorCodigo(c, cod))
                .map(MontadorDTO::laboratorio)
                .orElseThrow(() -> new NaoEncontradoException("Laboratório " + cod + " não encontrado."));
    }

    @Override
    public LaboratorioDTO criar(UsuarioLogadoDTO usuario, LaboratorioEntradaDTO dados) {
        Permissoes.exigirAdmin(usuario);
        Laboratorio lab = MontadorDTO.laboratorio(dados);
        validar(lab);
        return Transacao.executar(fabrica, c -> {
            if (dao.buscarPorCodigo(c, lab.getCodigo()).isPresent()) {
                throw new DadosInvalidosException("Já existe um laboratório com o código " + lab.getCodigo() + ".");
            }
            return MontadorDTO.laboratorio(dao.inserir(c, lab));
        });
    }

    @Override
    public LaboratorioDTO atualizar(UsuarioLogadoDTO usuario, long id, LaboratorioEntradaDTO dados) {
        Permissoes.exigirAdmin(usuario);
        Laboratorio novo = MontadorDTO.laboratorio(dados);
        return Transacao.executar(fabrica, c -> {
            Laboratorio atual = dao.buscarPorId(c, id)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório " + id + " não encontrado."));
            novo.setId(id);
            if (dados.getAtivo() == null) novo.setAtivo(atual.isAtivo()); // PUT sem "ativo" mantém o atual
            validar(novo);
            Optional<Laboratorio> mesmoCodigo = dao.buscarPorCodigo(c, novo.getCodigo());
            if (mesmoCodigo.isPresent() && !mesmoCodigo.get().getId().equals(id)) {
                throw new DadosInvalidosException("Já existe um laboratório com o código " + novo.getCodigo() + ".");
            }
            dao.atualizar(c, novo);
            return MontadorDTO.laboratorio(novo);
        });
    }

    @Override
    public LaboratorioDTO alterarAtivo(UsuarioLogadoDTO usuario, long id, boolean ativo) {
        Permissoes.exigirAdmin(usuario);
        return Transacao.executar(fabrica, c -> {
            Laboratorio lab = dao.buscarPorId(c, id)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório " + id + " não encontrado."));
            lab.setAtivo(ativo);
            dao.atualizar(c, lab);
            return MontadorDTO.laboratorio(lab);
        });
    }

    private void validar(Laboratorio lab) {
        List<String> erros = validator.validar(lab);
        if (!erros.isEmpty()) throw new DadosInvalidosException(erros);
    }
}
