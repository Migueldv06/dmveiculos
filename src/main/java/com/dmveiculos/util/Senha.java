package com.dmveiculos.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Guarda as senhas com hash SHA-256 + "salt" aleatório (formato: salt$hash).
 * Assim a senha nunca fica em texto puro no banco.
 */
public final class Senha {

    private Senha() {}

    public static String gerarHash(String senha) {
        byte[] salt = new byte[12];
        new SecureRandom().nextBytes(salt);
        String saltB64 = Base64.getEncoder().encodeToString(salt);
        return saltB64 + "$" + sha256(saltB64 + senha);
    }

    public static boolean confere(String senhaDigitada, String hashSalvo) {
        if (senhaDigitada == null || hashSalvo == null) return false;
        int i = hashSalvo.indexOf('$');
        if (i < 0) { // senha antiga em texto puro
            return MessageDigest.isEqual(hashSalvo.getBytes(StandardCharsets.UTF_8),
                    senhaDigitada.getBytes(StandardCharsets.UTF_8));
        }
        String salt = hashSalvo.substring(0, i);
        String esperado = hashSalvo.substring(i + 1);
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                sha256(salt + senhaDigitada).getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256(String texto) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
