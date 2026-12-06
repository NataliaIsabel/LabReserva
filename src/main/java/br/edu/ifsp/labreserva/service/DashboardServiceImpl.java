package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;

import java.time.Clock;
import java.time.LocalDate;

public class DashboardServiceImpl implements DashboardService {

    private final ConnectionFactory fabrica;
    private final Clock relogio;
    private final ReservaDAO reservaDAO = new ReservaDAO();

    public DashboardServiceImpl(ConnectionFactory fabrica, Clock relogio) {
        this.fabrica = fabrica;
        this.relogio = relogio;
    }

    @Override
    public DashboardDTO montar(UsuarioLogadoDTO usuario, LocalDate dataReferencia, int usuariosOnline) {
        Permissoes.exigirAdmin(usuario);
        LocalDate segunda = ReservaServiceImpl.segundaDaSemana(dataReferencia != null ? dataReferencia : LocalDate.now(relogio));
        LocalDate sexta = segunda.plusDays(4);
        // Uma conexão, quatro consultas agregadas (GROUP BY no banco)
        return Transacao.ler(fabrica, c -> new DashboardDTO(
                segunda.toString(),
                sexta.toString(),
                reservaDAO.ocupacaoSemana(c, segunda, sexta),
                reservaDAO.totaisPorStatus(c),
                reservaDAO.maisUsados(c, 3),
                reservaDAO.horarioMaiorProcura(c).orElse(null),
                usuariosOnline));
    }
}
