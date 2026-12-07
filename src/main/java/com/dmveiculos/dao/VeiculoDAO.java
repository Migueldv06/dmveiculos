package com.dmveiculos.dao;

import com.dmveiculos.model.Veiculo;
import com.dmveiculos.util.ConexaoBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VeiculoDAO {

    // Busca pública de veículos disponíveis com filtros dinâmicos
    public List<Veiculo> buscarDisponiveisComFiltro(String busca, String categoria, Double precoMax) {
        List<Veiculo> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM veiculos WHERE disponivel = TRUE ");

        if (busca != null && !busca.trim().isEmpty()) {
            sql.append(" AND (LOWER(modelo) LIKE ? OR LOWER(marca) LIKE ?)");
        }
        if (categoria != null && !categoria.trim().isEmpty()) {
            sql.append(" AND categoria = ?");
        }
        if (precoMax != null && precoMax > 0) {
            sql.append(" AND preco_diaria <= ?");
        }

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (busca != null && !busca.trim().isEmpty()) {
                String term = "%" + busca.toLowerCase().trim() + "%";
                stmt.setString(paramIndex++, term);
                stmt.setString(paramIndex++, term);
            }
            if (categoria != null && !categoria.trim().isEmpty()) {
                stmt.setString(paramIndex++, categoria);
            }
            if (precoMax != null && precoMax > 0) {
                stmt.setDouble(paramIndex++, precoMax);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Veiculo v = new Veiculo();
                v.setId(rs.getInt("id"));
                v.setModelo(rs.getString("modelo"));
                v.setMarca(rs.getString("marca"));
                v.setCategoria(rs.getString("categoria"));
                v.setPrecoDiaria(rs.getDouble("preco_diaria"));
                v.setImagemUrl(rs.getString("imagem_url"));
                v.setDisponivel(rs.getBoolean("disponivel"));
                v.setLocadorId(rs.getInt("locador_id"));
                lista.add(v);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Inserção de novos anúncios por Locadores
    public boolean cadastrarVeiculo(Veiculo v) {
        String sql = "INSERT INTO veiculos (modelo, marca, categoria, preco_diaria, imagem_url, locador_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, v.getModelo());
            stmt.setString(2, v.getMarca());
            stmt.setString(3, v.getCategoria());
            stmt.setDouble(4, v.getPrecoDiaria());
            stmt.setString(5, v.getImagemUrl());
            stmt.setInt(6, v.getLocadorId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}