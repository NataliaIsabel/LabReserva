package br.edu.ifsp.labreserva.dto;

/** W06: formato único de erro da API: {"erro": "..."} */
public class ErroDTO {
    private final String erro;

    public ErroDTO(String erro) { this.erro = erro; }

    public String getErro() { return erro; }
}
