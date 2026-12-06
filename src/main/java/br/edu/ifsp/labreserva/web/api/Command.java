package br.edu.ifsp.labreserva.web.api;

/**
 * W05: cada endpoint da API é um Command. Ele só traduz HTTP <-> serviço:
 * lê parâmetros/corpo, chama UM método de serviço e escreve a resposta (L02).
 */
@FunctionalInterface
public interface Command {
    void executar(ApiContexto ctx) throws Exception;
}
