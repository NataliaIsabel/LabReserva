package br.edu.ifsp.labreserva.validator;

import br.edu.ifsp.labreserva.model.Laboratorio;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** W02: regras de formato do laboratório. Devolve todas as mensagens de uma vez. */
public class LaboratorioValidator {

    private static final Pattern CODIGO = Pattern.compile("^[A-Z0-9]{3,10}$");

    public List<String> validar(Laboratorio l) {
        List<String> erros = new ArrayList<>();
        if (l.getCodigo() == null || !CODIGO.matcher(l.getCodigo()).matches()) {
            erros.add("O código deve ter de 3 a 10 letras maiúsculas ou números (ex.: LAB01).");
        }
        String nome = l.getNome() == null ? "" : l.getNome().trim();
        if (nome.length() < 3 || nome.length() > 100) {
            erros.add("O nome deve ter de 3 a 100 caracteres.");
        }
        if (l.getCapacidade() < 1 || l.getCapacidade() > 500) {
            erros.add("A capacidade deve ser um número de 1 a 500.");
        }
        if (l.getRecursos() != null && l.getRecursos().length() > 255) {
            erros.add("Os recursos devem ter no máximo 255 caracteres.");
        }
        return erros;
    }
}
