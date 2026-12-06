package br.edu.ifsp.labreserva.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * S01: hash de senha com PBKDF2-HMAC-SHA256 (só JDK, sem dependência externa).
 * Formato gravado: pbkdf2_sha256$iteracoes$saltBase64$hashBase64
 */
public final class SenhaHasher {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 120_000;
    private static final int BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SenhaHasher() { }

    public static String gerar(String senha) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(senha.toCharArray(), salt, ITERACOES);
        return "pbkdf2_sha256$" + ITERACOES + "$" + b64(salt) + "$" + b64(hash);
    }

    public static boolean confere(String senha, String armazenado) {
        if (senha == null || armazenado == null) return false;
        String[] p = armazenado.split("\\$");
        if (p.length != 4 || !"pbkdf2_sha256".equals(p[0])) return false;
        byte[] salt = Base64.getDecoder().decode(p[2]);
        byte[] esperado = Base64.getDecoder().decode(p[3]);
        byte[] calculado = pbkdf2(senha.toCharArray(), salt, Integer.parseInt(p[1]));
        return MessageDigest.isEqual(esperado, calculado); // comparação em tempo constante
    }

    private static byte[] pbkdf2(char[] senha, byte[] salt, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, BITS);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponível", e);
        }
    }

    private static String b64(byte[] b) {
        return Base64.getEncoder().encodeToString(b);
    }

    /** Utilitário para gerar hashes do schema.sql: java ... SenhaHasher minhaSenha */
    public static void main(String[] args) {
        System.out.println(gerar(args.length > 0 ? args[0] : "123456"));
    }
}
