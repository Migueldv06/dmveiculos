package com.dmveiculos.dao;

import com.dmveiculos.config.Conexao;
import com.dmveiculos.model.Perfil;
import com.dmveiculos.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** CRUD de usuários (tabela usuarios). */
public class UsuarioDAO {

    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE email = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, email);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement st = c.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Lista com filtro opcional por texto (nome/e-mail) e por perfil. */
    public List<Usuario> listar(String busca, Perfil perfil) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM usuarios WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (busca != null && !busca.isEmpty()) {
            sql.append(" AND (nome LIKE ? OR email LIKE ?)");
            params.add("%" + busca + "%");
            params.add("%" + busca + "%");
        }
        if (perfil != null) {
            sql.append(" AND perfil = ?");
            params.add(perfil.name());
        }
        sql.append(" ORDER BY perfil, nome");

        List<Usuario> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao(); PreparedStatement st = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) st.setObject(i + 1, params.get(i));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Usuario> listarLocadores() throws SQLException {
        return listar(null, Perfil.LOCADOR);
    }

    public boolean emailEmUso(String email, int ignorarId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = ? AND id <> ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, email);
            st.setInt(2, ignorarId);
            try (ResultSet rs = st.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void inserir(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (nome, email, senha, cpf, telefone, perfil) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, u.getNome());
            st.setString(2, u.getEmail());
            st.setString(3, u.getSenha());
            st.setString(4, u.getCpf());
            st.setString(5, u.getTelefone());
            st.setString(6, u.getPerfil().name());
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                if (rs.next()) u.setId(rs.getInt(1));
            }
        }
    }

    /** Atualiza os dados. A senha só é alterada se vier preenchida (já com hash). */
    public void atualizar(Usuario u) throws SQLException {
        boolean trocaSenha = u.getSenha() != null && !u.getSenha().isEmpty();
        String sql = "UPDATE usuarios SET nome = ?, email = ?, cpf = ?, telefone = ?, perfil = ?"
                + (trocaSenha ? ", senha = ?" : "") + " WHERE id = ?";
        try (Connection c = Conexao.getConexao(); PreparedStatement st = c.prepareStatement(sql)) {
            int i = 1;
            st.setString(i++, u.getNome());
            st.setString(i++, u.getEmail());
            st.setString(i++, u.getCpf());
            st.setString(i++, u.getTelefone());
            st.setString(i++, u.getPerfil().name());
            if (trocaSenha) st.setString(i++, u.getSenha());
            st.setInt(i, u.getId());
            st.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement("DELETE FROM usuarios WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        }
    }

    public Map<Perfil, Integer> contarPorPerfil() throws SQLException {
        Map<Perfil, Integer> mapa = new EnumMap<>(Perfil.class);
        for (Perfil p : Perfil.values()) mapa.put(p, 0);
        try (Connection c = Conexao.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT perfil, COUNT(*) FROM usuarios GROUP BY perfil")) {
            while (rs.next()) mapa.put(Perfil.valueOf(rs.getString(1)), rs.getInt(2));
        }
        return mapa;
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenha(rs.getString("senha"));
        u.setCpf(rs.getString("cpf"));
        u.setTelefone(rs.getString("telefone"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        Timestamp t = rs.getTimestamp("data_criacao");
        u.setDataCriacao(t == null ? null : t.toLocalDateTime());
        return u;
    }
}
