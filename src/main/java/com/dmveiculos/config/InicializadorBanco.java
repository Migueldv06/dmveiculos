package com.dmveiculos.config;

import com.dmveiculos.util.Senha;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.util.stream.Collectors;

/**
 * Roda quando a aplicação sobe:
 *  1. cria o banco "dmveiculos" se não existir;
 *  2. cria as tabelas (schema.sql);
 *  3. se não houver nenhum usuário, cadastra dados de exemplo.
 */
@WebListener
public class InicializadorBanco implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        inicializar(evento.getServletContext());
    }

    /** Também é chamado de novo pelo ConfiguracaoFilter se o MySQL estava fora do ar na subida. */
    public static synchronized boolean inicializar(ServletContext contexto) {
        return new InicializadorBanco().executar(contexto);
    }

    private boolean executar(ServletContext contexto) {
        try {
            criarBanco();
            try (Connection c = Conexao.getConexao()) {
                removerEstruturaAntiga(c);
                criarTabelas(c);
                if (tabelaVazia(c, "usuarios")) {
                    c.setAutoCommit(false); // tudo ou nada
                    try {
                        inserirDadosExemplo(c);
                        c.commit();
                    } catch (SQLException e) {
                        c.rollback();
                        throw e;
                    }
                    log("Dados de exemplo cadastrados.");
                }
            }
            log("Banco de dados pronto.");
            contexto.removeAttribute("erroBanco");
            return true;
        } catch (Exception e) {
            String msg = "Não foi possível preparar o banco de dados MySQL. Verifique se o MySQL está rodando e se o "
                    + "usuário/senha em src/main/resources/db.properties estão corretos. Detalhe: " + e.getMessage();
            log("ERRO: " + msg);
            contexto.setAttribute("erroBanco", msg);
            return false;
        }
    }

    private void criarBanco() throws SQLException {
        try (Connection c = Conexao.getConexaoServidor(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + Conexao.getNomeBanco()
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }

    /** Se existir a tabela "veiculos" da versão antiga do projeto (sem as colunas novas), recria tudo. */
    private void removerEstruturaAntiga(Connection c) throws SQLException {
        if (!existeTabela(c, "veiculos")) return;
        try (ResultSet rs = c.getMetaData().getColumns(c.getCatalog(), null, "veiculos", "combustivel")) {
            if (rs.next()) return; // estrutura já é a nova
        }
        log("Estrutura antiga encontrada: recriando as tabelas.");
        try (Statement st = c.createStatement()) {
            st.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
            st.executeUpdate("DROP TABLE IF EXISTS locacoes");
            st.executeUpdate("DROP TABLE IF EXISTS veiculos");
            st.executeUpdate("DROP TABLE IF EXISTS usuarios");
            st.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    private void criarTabelas(Connection c) throws Exception {
        String script;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("schema.sql");
             BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            script = br.lines()
                    .filter(l -> !l.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));
        }
        try (Statement st = c.createStatement()) {
            for (String comando : script.split(";")) {
                if (!comando.trim().isEmpty()) st.execute(comando);
            }
        }
    }

    private boolean existeTabela(Connection c, String nome) throws SQLException {
        try (ResultSet rs = c.getMetaData().getTables(c.getCatalog(), null, nome, null)) {
            return rs.next();
        }
    }

    private boolean tabelaVazia(Connection c, String tabela) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabela)) {
            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    // ------------------------------------------------------------------ dados de exemplo

    private void inserirDadosExemplo(Connection c) throws SQLException {
        usuario(c, "Administrador Geral", "admin@dmveiculos.com", "admin123", null, "(11) 4000-0000", "ADMIN");
        int central = usuario(c, "Locadora Central", "locador@dmveiculos.com", "locador123", "12.345.678/0001-90", "(11) 3333-1000", "LOCADOR");
        int prime = usuario(c, "AutoPrime Veículos", "autoprime@dmveiculos.com", "locador123", "98.765.432/0001-10", "(11) 3333-2000", "LOCADOR");
        int joao = usuario(c, "João da Silva", "cliente@gmail.com", "cliente123", "123.456.789-00", "(11) 98888-7777", "CLIENTE");
        usuario(c, "Maria Oliveira", "maria@gmail.com", "cliente123", "987.654.321-00", "(11) 97777-6666", "CLIENTE");

        int corolla = veiculo(c, central, "Toyota", "Corolla XEi 2.0", 2023, "Sedan", "Automático", "Flex", 5, "BRA2E19", "210.00",
                "Sedã confortável e econômico, com central multimídia, câmera de ré e piloto automático.", "img/carros/sedan-prata.svg");
        veiculo(c, central, "Jeep", "Renegade Longitude", 2022, "SUV", "Automático", "Flex", 5, "JEP4R22", "250.00",
                "SUV robusto para cidade e estrada, porta-malas de 320 L e controle de tração.", "img/carros/suv-vermelho.svg");
        veiculo(c, central, "Chevrolet", "Onix 1.0 Turbo", 2024, "Hatch", "Manual", "Flex", 5, "ONX1T24", "130.00",
                "Hatch moderno e muito econômico, ideal para o dia a dia na cidade.", "img/carros/hatch-branco.svg");
        veiculo(c, central, "Fiat", "Mobi Like", 2024, "Hatch", "Manual", "Flex", 5, "MOB1L24", "95.00",
                "O mais em conta da frota. Pequeno, fácil de estacionar e econômico.", "img/carros/hatch-vermelho.svg");
        veiculo(c, central, "Fiat", "Toro Volcano Diesel", 2023, "Picape", "Automático", "Diesel", 5, "TOR0V23", "320.00",
                "Picape com tração 4x4, caçamba ampla e muito conforto para viagens.", "img/carros/picape-branco.svg");
        veiculo(c, prime, "Honda", "Civic Touring", 2022, "Sedan", "Automático", "Gasolina", 5, "CVC7T22", "280.00",
                "Sedã esportivo com motor turbo, bancos de couro e pacote completo de segurança.", "img/carros/sedan-preto.svg");
        veiculo(c, prime, "Volkswagen", "T-Cross Highline", 2023, "SUV", "Automático", "Flex", 5, "TCR0S23", "230.00",
                "SUV compacto com painel digital, teto solar e ótimo espaço interno.", "img/carros/suv-cinza.svg");
        veiculo(c, prime, "Hyundai", "HB20 Comfort", 2023, "Hatch", "Manual", "Flex", 5, "HBV2C23", "120.00",
                "Hatch espaçoso, com ar-condicionado, direção elétrica e multimídia.", "img/carros/hatch-azul.svg");
        veiculo(c, prime, "Toyota", "Hilux SRV 4x4", 2022, "Picape", "Automático", "Diesel", 5, "HLX4S22", "390.00",
                "Picape valente para qualquer terreno, com tração 4x4 e grande capacidade de carga.", "img/carros/picape-prata.svg");
        veiculo(c, prime, "Ford", "Mustang GT V8", 2021, "Esportivo", "Automático", "Gasolina", 4, "MST8G21", "850.00",
                "Esportivo clássico com motor V8 de 483 cv. Para ocasiões especiais!", "img/carros/esportivo-amarelo.svg");
        veiculo(c, prime, "Chevrolet", "Spin Premier", 2023, "Minivan", "Automático", "Flex", 7, "SPN7P23", "190.00",
                "Minivan de 7 lugares, perfeita para viagens em família.", "img/carros/minivan-verde.svg");

        // Uma locação de exemplo: João alugou o Corolla
        LocalDate ini = LocalDate.now().plusDays(3);
        LocalDate fim = ini.plusDays(4);
        try (PreparedStatement st = c.prepareStatement(
                "INSERT INTO locacoes (veiculo_id, cliente_id, data_inicio, data_fim, valor_total, status) VALUES (?, ?, ?, ?, ?, 'CONFIRMADA')")) {
            st.setInt(1, corolla);
            st.setInt(2, joao);
            st.setDate(3, Date.valueOf(ini));
            st.setDate(4, Date.valueOf(fim));
            st.setBigDecimal(5, new java.math.BigDecimal("840.00"));
            st.executeUpdate();
        }
    }

    private int usuario(Connection c, String nome, String email, String senha, String cpf, String tel, String perfil)
            throws SQLException {
        String sql = "INSERT INTO usuarios (nome, email, senha, cpf, telefone, perfil) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement st = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, nome);
            st.setString(2, email);
            st.setString(3, Senha.gerarHash(senha));
            st.setString(4, cpf);
            st.setString(5, tel);
            st.setString(6, perfil);
            st.executeUpdate();
            return idGerado(st);
        }
    }

    private int veiculo(Connection c, int locador, String marca, String modelo, int ano, String categoria, String cambio,
                        String combustivel, int lugares, String placa, String preco, String descricao, String imagem)
            throws SQLException {
        String sql = "INSERT INTO veiculos (locador_id, marca, modelo, ano, categoria, cambio, combustivel, lugares, placa, "
                + "preco_diaria, descricao, imagem_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement st = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setInt(1, locador);
            st.setString(2, marca);
            st.setString(3, modelo);
            st.setInt(4, ano);
            st.setString(5, categoria);
            st.setString(6, cambio);
            st.setString(7, combustivel);
            st.setInt(8, lugares);
            st.setString(9, placa);
            st.setBigDecimal(10, new java.math.BigDecimal(preco));
            st.setString(11, descricao);
            st.setString(12, imagem);
            st.executeUpdate();
            return idGerado(st);
        }
    }

    private int idGerado(Statement st) throws SQLException {
        try (ResultSet rs = st.getGeneratedKeys()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void log(String msg) {
        System.out.println("[DM Veículos] " + msg);
    }
}
