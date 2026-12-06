package br.edu.ifsp.labreserva.cli;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.service.Servicos;
import br.edu.ifsp.labreserva.service.excecao.AppException;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

/**
 * L05: importa um CSV de reservas usando a MESMA operação de serviço da web
 * (ReservaService.reservar), então todas as regras valem aqui também.
 *
 * Uso: java ... ImportadorReservas <arquivo.csv> <email-admin> <senha-admin> [db.properties]
 *
 * CSV (separador ';', primeira linha = cabeçalho, UTF-8):
 *   laboratorio;data;hora_inicio;hora_fim;participantes;finalidade
 *   LAB01;2026-12-02;08:00;10:00;25;Aula de POO
 */
public class ImportadorReservas {

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Uso: ImportadorReservas <arquivo.csv> <email-admin> <senha-admin> [db.properties]");
            System.exit(2);
        }
        Path csv = Path.of(args[0]);
        Path propriedades = Path.of(args.length >= 4 ? args[3] : "db.properties");

        Servicos servicos = new Servicos(new ConexaoLinhaDeComando(propriedades));

        UsuarioLogadoDTO admin;
        try {
            admin = servicos.auth().autenticar(args[1], args[2]);
        } catch (AppException e) {
            System.err.println("Falha no login: " + e.getMessage());
            System.exit(1);
            return;
        }
        if (!admin.isAdmin()) {
            System.err.println("O importador exige credenciais de um ADMIN.");
            System.exit(1);
        }

        int ok = 0, erro = 0, numeroLinha = 0;
        Map<String, Long> cacheLabs = new HashMap<>();

        try (BufferedReader in = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = in.readLine()) != null) {
                numeroLinha++;
                if (numeroLinha == 1 || linha.isBlank()) continue; // cabeçalho / linha vazia
                try {
                    String[] c = linha.split(";", -1);
                    if (c.length != 6) {
                        throw new IllegalArgumentException("esperadas 6 colunas, encontradas " + c.length);
                    }
                    String codigo = c[0].trim().toUpperCase();
                    Long labId = cacheLabs.get(codigo);
                    if (labId == null) {
                        Laboratorio lab = servicos.laboratorios().buscarPorCodigo(admin, codigo);
                        labId = lab.getId();
                        cacheLabs.put(codigo, labId);
                    }
                    Reserva r = new Reserva();
                    r.setLaboratorioId(labId);
                    r.setData(data(c[1]));
                    r.setHoraInicio(hora(c[2]));
                    r.setHoraFim(hora(c[3]));
                    r.setParticipantes(Integer.parseInt(c[4].trim()));
                    r.setFinalidade(c[5].trim());

                    Reserva criada = servicos.reservas().reservar(admin, r);
                    ok++;
                    System.out.printf("Linha %d: OK  -> reserva %d (%s %s %s-%s)%n", numeroLinha, criada.getId(),
                            criada.getLaboratorioCodigo(), criada.getData(), criada.getHoraInicio(), criada.getHoraFim());
                } catch (AppException e) {
                    erro++;
                    System.out.printf("Linha %d: ERRO [%s] %s%n", numeroLinha, e.getClass().getSimpleName(), e.getMessage());
                } catch (RuntimeException e) {
                    // NumberFormatException, coluna faltando etc.: registra e continua
                    erro++;
                    System.out.printf("Linha %d: ERRO [linha mal formada] %s%n", numeroLinha, e.getMessage());
                }
            }
        }
        System.out.printf("%nResumo: %d importada(s), %d com erro.%n", ok, erro);
    }

    /** Texto inválido vira null; o ReservaValidator transforma o null em mensagem. */
    private static LocalDate data(String texto) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static LocalTime hora(String texto) {
        try {
            return LocalTime.parse(texto.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
