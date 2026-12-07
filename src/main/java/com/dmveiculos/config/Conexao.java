package com.dmveiculos.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fornece conexões com o MySQL.
 * As configurações ficam em src/main/resources/db.properties
 * (também podem ser sobrescritas pelas variáveis de ambiente DB_HOST, DB_PORTA, DB_NOME, DB_USUARIO, DB_SENHA).
 */
public final class Conexao {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = Conexao.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) CONFIG.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Não foi possível ler db.properties: " + e.getMessage());
        }
        carregarDriver();
    }

    private Conexao() {}

    private static void carregarDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            try { // alternativa: driver do MariaDB, também compatível
                Class.forName("org.mariadb.jdbc.Driver");
            } catch (ClassNotFoundException ignorado) {
                System.err.println("[DM Veículos] Nenhum driver JDBC do MySQL encontrado no classpath.");
            }
        }
    }

    private static String cfg(String chave, String env, String padrao) {
        String v = System.getenv(env);
        if (v != null && !v.isEmpty()) return v;
        return CONFIG.getProperty(chave, padrao).trim();
    }

    public static String getNomeBanco() {
        return cfg("db.nome", "DB_NOME", "dmveiculos");
    }

    private static String url(String banco) {
        return "jdbc:mysql://" + cfg("db.host", "DB_HOST", "localhost") + ":" + cfg("db.porta", "DB_PORTA", "3306")
                + "/" + banco
                + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";
    }

    /** Conexão com o banco da aplicação. */
    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(url(getNomeBanco()),
                cfg("db.usuario", "DB_USUARIO", "root"), cfg("db.senha", "DB_SENHA", ""));
    }

    /** Conexão com o servidor, sem escolher banco (usada para criar o banco). */
    static Connection getConexaoServidor() throws SQLException {
        return DriverManager.getConnection(url(""),
                cfg("db.usuario", "DB_USUARIO", "root"), cfg("db.senha", "DB_SENHA", ""));
    }
}
