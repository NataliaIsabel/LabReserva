package br.edu.ifsp.labreserva.service.excecao;

import java.util.List;

/** Dados de entrada inválidos (saída dos Validators). HTTP 400. */
public class DadosInvalidosException extends AppException {
    private final List<String> erros;

    public DadosInvalidosException(List<String> erros) {
        super(String.join(" ", erros));
        this.erros = List.copyOf(erros);
    }

    public DadosInvalidosException(String erro) {
        this(List.of(erro));
    }

    public List<String> getErros() {
        return erros;
    }
}
