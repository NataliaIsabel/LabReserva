package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.excecao.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.excecao.NaoEncontradoException;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;

import java.util.List;
import java.util.Optional;

/** L02: as regras de perfil ficam aqui também, porque o importador não passa pelos filtros. */
public class LaboratorioServiceImpl implements LaboratorioService {

    private final ConnectionFactory fabrica;
    private final LaboratorioDAO dao = new LaboratorioDAO();
    private final LaboratorioValidator validator = new LaboratorioValidator();

    public LaboratorioServiceImpl(ConnectionFactory fabrica) {
        this.fabrica = fabrica;
    }

    @Override
    public List<Laboratorio> listarAtivos(UsuarioLogadoDTO usuario) {
    	Permissoes.exigirLogado(usuario);
    	return Transacao.ler(fabrica, c -> dao.listar(c, true));
    }

    @Override
    public List<Laboratorio> listar(UsuarioLogadoDTO usuario) {
    	Permissoes.exigirLogado(usuario);
    	boolean somenteAtivos = !usuario.isAdmin();
        return Transacao.ler(fabrica, c -> dao.listar(c, somenteAtivos));
    }

    @Override
    public Laboratorio buscar(UsuarioLogadoDTO usuario, long id) {
    	Permissoes.exigirLogado(usuario);
    	return Transacao.ler(fabrica, c -> dao.buscarPorId(c, id))
                .orElseThrow(() -> new NaoEncontradoException("Laboratório " + id + " não encontrado."));
    }

    @Override
    public Laboratorio buscarOuPrimeiroAtivo(UsuarioLogadoDTO usuario, Long id) {
    	Permissoes.exigirLogado(usuario);
    	if (id != null) return buscar(usuario, id);
        return listarAtivos(usuario).stream().findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Nenhum laboratório ativo cadastrado."));
    }

    @Override
    public Laboratorio buscarPorCodigo(UsuarioLogadoDTO usuario, String codigo) {
    	Permissoes.exigirLogado(usuario);
    	String cod = codigo == null ? "" : codigo.trim().toUpperCase();
        return Transacao.ler(fabrica, c -> dao.buscarPorCodigo(c, cod))
                .orElseThrow(() -> new NaoEncontradoException("Laboratório " + cod + " não encontrado."));
    }

    @Override
    public Laboratorio criar(UsuarioLogadoDTO usuario, Laboratorio lab) {
    	Permissoes.exigirAdmin(usuario);
    	normalizar(lab);
        validar(lab);
        return Transacao.executar(fabrica, c -> {
            if (dao.buscarPorCodigo(c, lab.getCodigo()).isPresent()) {
                throw new DadosInvalidosException("Já existe um laboratório com o código " + lab.getCodigo() + ".");
            }
            return dao.inserir(c, lab);
        });
    }

    @Override
    public Laboratorio atualizar(UsuarioLogadoDTO usuario, Laboratorio lab) {
    	Permissoes.exigirAdmin(usuario);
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

    @Override
    public Laboratorio criar(UsuarioLogadoDTO usuario, LaboratorioEntradaDTO entrada) {
    	Permissoes.exigirAdmin(usuario);
    	return criar(usuario, paraEntidade(entrada, null));
    }

    @Override
    public Laboratorio atualizar(UsuarioLogadoDTO usuario, long id, LaboratorioEntradaDTO entrada) {
    	Permissoes.exigirAdmin(usuario);
    	return atualizar(usuario, paraEntidade(entrada, id));
    }

    /** Converte o DTO em entidade; o id vem do caminho, nunca do corpo. */
    private Laboratorio paraEntidade(LaboratorioEntradaDTO in, Long id) {
        Laboratorio lab = new Laboratorio();
        lab.setId(id);
        lab.setCodigo(in.getCodigo());
        lab.setNome(in.getNome());
        lab.setCapacidade(in.getCapacidade() == null ? 0 : in.getCapacidade());
        lab.setRecursos(in.getRecursos());
        lab.setAtivo(in.getAtivo() == null || in.getAtivo());
        return lab;
    }

    @Override
    public Laboratorio alterarAtivo(UsuarioLogadoDTO usuario, long id, boolean ativo) {
    	Permissoes.exigirAdmin(usuario);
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