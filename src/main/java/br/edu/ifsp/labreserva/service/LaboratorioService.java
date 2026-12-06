package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.excecao.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.excecao.NaoEncontradoException;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;

import java.util.List;
import java.util.Optional;

/** Cadastro de laboratórios. O acesso de ADMIN é garantido pelo FiltroAutorizacao. */
public class LaboratorioService {

    private final ConnectionFactory fabrica;
    private final LaboratorioDAO dao = new LaboratorioDAO();
    private final LaboratorioValidator validator = new LaboratorioValidator();

    public LaboratorioService(ConnectionFactory fabrica) {
        this.fabrica = fabrica;
    }

    public List<Laboratorio> listarAtivos() {
        return Transacao.ler(fabrica, c -> dao.listar(c, true));
    }

    public List<Laboratorio> listarTodos() {
        return Transacao.ler(fabrica, c -> dao.listar(c, false));
    }

    public Laboratorio buscar(long id) {
        return Transacao.ler(fabrica, c -> dao.buscarPorId(c, id))
                .orElseThrow(() -> new NaoEncontradoException("Laboratório " + id + " não encontrado."));
    }

    /** Laboratório pedido ou, se o id for nulo, o primeiro ativo (abertura da agenda). */
    public Laboratorio buscarOuPrimeiroAtivo(Long id) {
        if (id != null) return buscar(id);
        return listarAtivos().stream().findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Nenhum laboratório ativo cadastrado."));
    }

    public Laboratorio criar(Laboratorio lab) {
        normalizar(lab);
        validar(lab);
        return Transacao.executar(fabrica, c -> {
            if (dao.buscarPorCodigo(c, lab.getCodigo()).isPresent()) {
                throw new DadosInvalidosException("Já existe um laboratório com o código " + lab.getCodigo() + ".");
            }
            return dao.inserir(c, lab);
        });
    }

    public Laboratorio atualizar(Laboratorio lab) {
        normalizar(lab);
        validar(lab);
        return Transacao.executar(fabrica, c -> {
            dao.buscarPorId(c, lab.getId())
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório " + lab.getId() + " não encontrado."));
            Optional<Laboratorio> mesmoCodigo = dao.buscarPorCodigo(c, lab.getCodigo());
            if (mesmoCodigo.isPresent() && !mesmoCodigo.get().getId().equals(lab.getId())) {
                throw new DadosInvalidosException("Já existe um laboratório com o código " + lab.getCodigo() + ".");
            }
            dao.atualizar(c, lab);
            return lab;
        });
    }

    public Laboratorio alterarAtivo(long id, boolean ativo) {
        return Transacao.executar(fabrica, c -> {
            Laboratorio lab = dao.buscarPorId(c, id)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório " + id + " não encontrado."));
            lab.setAtivo(ativo);
            dao.atualizar(c, lab);
            return lab;
        });
    }

    private void normalizar(Laboratorio lab) {
        if (lab.getCodigo() != null) lab.setCodigo(lab.getCodigo().trim().toUpperCase());
        if (lab.getNome() != null) lab.setNome(lab.getNome().trim());
        if (lab.getRecursos() != null && lab.getRecursos().isBlank()) lab.setRecursos(null);
    }

    private void validar(Laboratorio lab) {
        List<String> erros = validator.validar(lab);
        if (!erros.isEmpty()) throw new DadosInvalidosException(erros);
    }
}
