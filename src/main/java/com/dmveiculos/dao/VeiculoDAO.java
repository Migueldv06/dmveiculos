package com.dmveiculos.dao;

import com.dmveiculos.config.Conexao;
import com.dmveiculos.model.Veiculo;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** CRUD de veículos (tabela veiculos) + busca com filtros do catálogo. */
public class VeiculoDAO {

    /** Filtros da busca pública. Campos nulos/vazios são ignorados. */
    public static class Filtro {
        public String texto;
        public String categoria;
        public String cambio;
        public String combustivel;
        public BigDecimal precoMin;
        public BigDecimal precoMax;
        public Integer lugaresMin;
        public LocalDate dataInicio; // se informadas, só traz carros livres no período
        public LocalDate dataFim;
        public String ordem;
    }

    /** Imagem enviada por upload, guardada no banco. */
    public static class Imagem {
        public byte[] dados;
        public String tipo;
        public String url;
    }

    // Colunas usadas nas listagens (não traz o BLOB da imagem, que é pesado)
    private static final String SELECT_BASE =
            "SELECT v.id, v.locador_id, u.nome AS locador_nome, v.marca, v.modelo, v.ano, v.categoria, v.cambio, "
          + "v.combustivel, v.lugares, v.placa, v.preco_diaria, v.descricao, v.imagem_url, "
          + "(v.imagem IS NOT NULL) AS tem_upload, v.ativo, "
          + "(SELECT MAX(l.data_fim) FROM locacoes l WHERE l.veiculo_id = v.id AND l.status = 'CONFIRMADA' "
          + "   AND CURDATE() BETWEEN l.data_inicio AND l.data_fim) AS alugado_ate, "
          + "(SELECT COUNT(*) FROM locacoes l2 WHERE l2.veiculo_id = v.id) AS total_locacoes "
          + "FROM veiculos v JOIN usuarios u ON u.id = v.locador_id ";

    /** Busca do catálogo público: apenas anúncios ativos. */
    public List<Veiculo> buscarCatalogo(Filtro f) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE v.ativo = TRUE");
        List<Object> p = new ArrayList<>();

        if (!vazio(f.texto)) {
            sql.append(" AND (v.marca LIKE ? OR v.modelo LIKE ? OR CONCAT(v.marca, ' ', v.modelo) LIKE ?)");
            String t = "%" + f.texto + "%";
            p.add(t); p.add(t); p.add(t);
        }
        if (!vazio(f.categoria))   { sql.append(" AND v.categoria = ?");   p.add(f.categoria); }
        if (!vazio(f.cambio))      { sql.append(" AND v.cambio = ?");      p.add(f.cambio); }
        if (!vazio(f.combustivel)) { sql.append(" AND v.combustivel = ?"); p.add(f.combustivel); }
        if (f.precoMin != null)    { sql.append(" AND v.preco_diaria >= ?"); p.add(f.precoMin); }
        if (f.precoMax != null)    { sql.append(" AND v.preco_diaria <= ?"); p.add(f.precoMax); }
        if (f.lugaresMin != null)  { sql.append(" AND v.lugares >= ?");    p.add(f.lugaresMin); }
        if (f.dataInicio != null && f.dataFim != null) {
            sql.append(" AND NOT EXISTS (SELECT 1 FROM locacoes l3 WHERE l3.veiculo_id = v.id AND l3.status = 'CONFIRMADA'"
                     + " AND l3.data_inicio <= ? AND l3.data_fim >= ?)");
            p.add(f.dataFim);
            p.add(f.dataInicio);
        }

        String ordem = f.ordem == null ? "" : f.ordem;
        switch (ordem) {
            case "preco_asc":  sql.append(" ORDER BY v.preco_diaria ASC");  break;
            case "preco_desc": sql.append(" ORDER BY v.preco_diaria DESC"); break;
            case "ano_desc":   sql.append(" ORDER BY v.ano DESC, v.preco_diaria"); break;
            default:           sql.append(" ORDER BY v.data_criacao DESC, v.id DESC");
        }
        return consultar(sql.toString(), p);
    }

    /** Veículos de um locador; se locadorId for null, traz todos (visão do admin). */
    public List<Veiculo> listarPorLocador(Integer locadorId) throws SQLException {
        List<Object> p = new ArrayList<>();
        String sql = SELECT_BASE;
        if (locadorId != null) {
            sql += "WHERE v.locador_id = ? ";
            p.add(locadorId);
        }
        sql += "ORDER BY v.marca, v.modelo";
        return consultar(sql, p);
    }

    public Veiculo buscarPorId(int id) throws SQLException {
        List<Object> p = new ArrayList<>();
        p.add(id);
        List<Veiculo> l = consultar(SELECT_BASE + "WHERE v.id = ?", p);
        return l.isEmpty() ? null : l.get(0);
    }

    public void inserir(Veiculo v, Imagem img) throws SQLException {
        String sql = "INSERT INTO veiculos (locador_id, marca, modelo, ano, categoria, cambio, combustivel, lugares, "
                + "placa, preco_diaria, descricao, imagem_url, ativo, imagem, imagem_tipo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i = preencher(st, v);
            st.setBytes(i++, img == null ? null : img.dados);
            st.setString(i, img == null ? null : img.tipo);
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                if (rs.next()) v.setId(rs.getInt(1));
            }
        }
    }

    /** Atualiza o anúncio. Se vier imagem nova (upload), substitui a anterior. */
    public void atualizar(Veiculo v, Imagem img) throws SQLException {
        String sql = "UPDATE veiculos SET locador_id = ?, marca = ?, modelo = ?, ano = ?, categoria = ?, cambio = ?, "
                + "combustivel = ?, lugares = ?, placa = ?, preco_diaria = ?, descricao = ?, imagem_url = ?, ativo = ?"
                + (img != null ? ", imagem = ?, imagem_tipo = ?" : "") + " WHERE id = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement st = c.prepareStatement(sql)) {
            int i = preencher(st, v);
            if (img != null) {
                st.setBytes(i++, img.dados);
                st.setString(i++, img.tipo);
            }
            st.setInt(i, v.getId());
            st.executeUpdate();
        }
    }

    public void removerImagemUpload(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement("UPDATE veiculos SET imagem = NULL, imagem_tipo = NULL WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        }
    }

    public void alterarAtivo(int id, boolean ativo) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement("UPDATE veiculos SET ativo = ? WHERE id = ?")) {
            st.setBoolean(1, ativo);
            st.setInt(2, id);
            st.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement("DELETE FROM veiculos WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        }
    }

    public Imagem buscarImagem(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement("SELECT imagem, imagem_tipo, imagem_url FROM veiculos WHERE id = ?")) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (!rs.next()) return null;
                Imagem img = new Imagem();
                img.dados = rs.getBytes("imagem");
                img.tipo = rs.getString("imagem_tipo");
                img.url = rs.getString("imagem_url");
                return img;
            }
        }
    }

    public int contar() throws SQLException {
        try (Connection c = Conexao.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM veiculos")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // ---------------------------------------------------------------- auxiliares

    private int preencher(PreparedStatement st, Veiculo v) throws SQLException {
        int i = 1;
        st.setInt(i++, v.getLocadorId());
        st.setString(i++, v.getMarca());
        st.setString(i++, v.getModelo());
        st.setInt(i++, v.getAno());
        st.setString(i++, v.getCategoria());
        st.setString(i++, v.getCambio());
        st.setString(i++, v.getCombustivel());
        st.setInt(i++, v.getLugares());
        st.setString(i++, v.getPlaca());
        st.setBigDecimal(i++, v.getPrecoDiaria());
        st.setString(i++, v.getDescricao());
        st.setString(i++, v.getImagemUrl());
        st.setBoolean(i++, v.isAtivo());
        return i;
    }

    private List<Veiculo> consultar(String sql, List<Object> params) throws SQLException {
        List<Veiculo> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao(); PreparedStatement st = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) st.setObject(i + 1, params.get(i));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Veiculo mapear(ResultSet rs) throws SQLException {
        Veiculo v = new Veiculo();
        v.setId(rs.getInt("id"));
        v.setLocadorId(rs.getInt("locador_id"));
        v.setLocadorNome(rs.getString("locador_nome"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAno(rs.getInt("ano"));
        v.setCategoria(rs.getString("categoria"));
        v.setCambio(rs.getString("cambio"));
        v.setCombustivel(rs.getString("combustivel"));
        v.setLugares(rs.getInt("lugares"));
        v.setPlaca(rs.getString("placa"));
        v.setPrecoDiaria(rs.getBigDecimal("preco_diaria"));
        v.setDescricao(rs.getString("descricao"));
        v.setImagemUrl(rs.getString("imagem_url"));
        v.setTemImagemUpload(rs.getBoolean("tem_upload"));
        v.setAtivo(rs.getBoolean("ativo"));
        Date ate = rs.getDate("alugado_ate");
        v.setAlugadoAte(ate == null ? null : ate.toLocalDate());
        v.setTotalLocacoes(rs.getInt("total_locacoes"));
        return v;
    }

    private static boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
