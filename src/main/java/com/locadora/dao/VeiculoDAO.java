package com.locadora.dao;

import com.locadora.config.Conexao;
import com.locadora.model.Veiculo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VeiculoDAO {

    public void salvar(Veiculo v) throws SQLException {
        String sql = "INSERT INTO veiculos (modelo, marca, placa, ano, valor_diaria, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConexao(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, v.getModelo());
            stmt.setString(2, v.getMarca());
            stmt.setString(3, v.getPlaca());
            stmt.setInt(4, v.getAno());
            stmt.setDouble(5, v.getValorDiaria());
            stmt.setString(6, v.getStatus() != null ? v.getStatus() : "DISPONIVEL");
            stmt.executeUpdate();
        }
    }

    public List<Veiculo> listar() throws SQLException {
        List<Veiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM veiculos";
        try (Connection conn = Conexao.getConexao(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Veiculo(
                    rs.getInt("id"),
                    rs.getString("modelo"),
                    rs.getString("marca"),
                    rs.getString("placa"),
                    rs.getInt("ano"),
                    rs.getDouble("valor_diaria"),
                    rs.getString("status")
                ));
            }
        }
        return lista;
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM veiculos WHERE id=?";
        try (Connection conn = Conexao.getConexao(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
