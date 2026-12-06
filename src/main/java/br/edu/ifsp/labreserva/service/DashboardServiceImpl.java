package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;

import java.time.Clock;
import java.time.LocalDate;

public class DashboardServiceImpl implements DashboardService {

    private final ConnectionFactory fabrica;
    private final Clock relogio;

    public DashboardServiceImpl(ConnectionFactory fabrica, Clock relogio) {
        this.fabrica = fabrica;
        this.relogio = relogio;
    }

    @Override
    public DashboardDTO montar(UsuarioLogadoDTO usuario, LocalDate dataReferencia, int usuariosOnline) {
        Permissoes.exigirAdmin(usuario);
        LocalDate segunda = ReservaServiceImpl.segundaDaSemana(dataReferencia != null ? dataReferencia : LocalDate.now(relogio));
        return new DashboardDTO(segunda.toString(), segunda.plusDays(4).toString(), usuariosOnline);
    }
}
