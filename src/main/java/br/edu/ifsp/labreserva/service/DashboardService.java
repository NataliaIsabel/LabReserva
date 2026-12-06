package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;

import java.time.LocalDate;

public interface DashboardService {
    /**
     * D02: visão agregada da semana que contém {@code dataReferencia}.
     * O número de usuários on-line vem do HttpSessionListener; a camada web
     * repassa o valor para que o serviço não dependa de jakarta.servlet (L03).
     */
    DashboardDTO montar(UsuarioLogadoDTO usuario, LocalDate dataReferencia, int usuariosOnline);
}
