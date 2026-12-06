package br.edu.ifsp.labreserva.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * F06: contagem de usuários on-line exibida no dashboard.
 * Funciona porque a aplicação só cria sessão no login: as JSPs usam
 * session="false" e o FiltroAutenticacao usa getSession(false).
 * Logo, 1 sessão = 1 usuário autenticado. O logout (invalidate) e o
 * timeout de 30 min disparam sessionDestroyed.
 */
@WebListener
public class SessaoListener implements HttpSessionListener {

    private static final AtomicInteger ONLINE = new AtomicInteger();

    public static int usuariosOnline() {
        return ONLINE.get();
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ONLINE.incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ONLINE.updateAndGet(v -> Math.max(0, v - 1));
    }
}
