package com.dmveiculos.dao;

import com.dmveiculos.config.Conexao;
import com.dmveiculos.model.Locacao;
import com.dmveiculos.model.StatusLocacao;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** CRUD de locações (tabela locacoes). */
public class LocacaoDAO {

    private static final String SELECT_BASE =
            "SELECT l.*, CONCAT(v.marca, ' ', v.modelo) AS veiculo_nome, v.locador_id, "
          + "c.nome AS cliente_nome, c.email AS cliente_email, c.telefone AS cliente_telefone, "
          + "lo.nome AS locador_nome "
          + "FROM locacoes l "
          + "JOIN veiculos v ON v.id = l.veiculo_id "
          + "JOIN usuarios c ON c.id = l.cliente_id "
          + "JOIN usuarios lo ON lo.id = v.locador_id ";

    /**
     * Cria a locação dentro de uma transação, travando o veículo para evitar
     * que duas pessoas aluguem o mesmo carro no mesmo período.
     * @return false se o carro já estiver reservado em alguma data do período.
     */
    public boolean criar(Locacao l) throws SQLException {
        try (Connection c = Conexao.getConexao()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement trava = c.prepareStatement("SELECT id FROM veiculos WHERE id = ? FOR UPDATE")) {
                    trava.setInt(1, l.getVeiculoId());
                    trava.executeQuery().close();
                }
                if (temConflito(c, l.getVeiculoId(), l.getDataInicio(), l.getDataFim())) {
                    c.rollback();
                    return false;
                }
                String sql = "INSERT INTO locacoes (veiculo_id, cliente_id, data_inicio, data_fim, valor_total, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement st = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    st.setInt(1, l.getVeiculoId());
                    st.setInt(2, l.getClienteId());
                    st.setDate(3, Date.valueOf(l.getDataInicio()));
                    st.setDate(4, Date.valueOf(l.getDataFim()));
                    st.setBigDecimal(5, l.getValorTotal());
                    st.setString(6, StatusLocacao.CONFIRMADA.name());
                    st.executeUpdate();
                    try (ResultSet rs = st.getGeneratedKeys()) {
                        if (rs.next()) l.setId(rs.getInt(1));
                    }
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private boolean temConflito(Connection c, int veiculoId, LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT COUNT(*) FROM locacoes WHERE veiculo_id = ? AND status = 'CONFIRMADA' "
                + "AND data_inicio <= ? AND data_fim >= ?";
        try (PreparedStatement st = c.prepareStatement(sql)) {
            st.setInt(1, veiculoId);
            st.setDate(2, Date.valueOf(fim));
            st.setDate(3, Date.valueOf(inicio));
            try (ResultSet rs = st.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public List<Locacao> listarPorCliente(int clienteId) throws SQLException {
        return consultar(SELECT_BASE + "WHERE l.cliente_id = ? ORDER BY l.data_inicio DESC", clienteId);
    }

    public List<Locacao> listarPorLocador(int locadorId) throws SQLException {
        return consultar(SELECT_BASE + "WHERE v.locador_id = ? ORDER BY l.data_inicio DESC", locadorId);
    }

    public List<Locacao> listarTodas() throws SQLException {
        return consultar(SELECT_BASE + "ORDER BY l.data_inicio DESC");
    }

    /** Períodos já reservados (de hoje em diante) — mostrados na página do carro. */
    public List<Locacao> reservasFuturas(int veiculoId) throws SQLException {
        return consultar(SELECT_BASE + "WHERE l.veiculo_id = ? AND l.status = 'CONFIRMADA' "
                + "AND l.data_fim >= CURDATE() ORDER BY l.data_inicio", veiculoId);
    }

    public Locacao buscarPorId(int id) throws SQLException {
        List<Locacao> l = consultar(SELECT_BASE + "WHERE l.id = ?", id);
        return l.isEmpty() ? null : l.get(0);
    }

    public void alterarStatus(int id, StatusLocacao status) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement("UPDATE locacoes SET status = ? WHERE id = ?")) {
            st.setString(1, status.name());
            st.setInt(2, id);
            st.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement st = c.prepareStatement("DELETE FROM locacoes WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        }
    }

    public int contar() throws SQLException {
        try (Connection c = Conexao.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM locacoes")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Soma das locações não canceladas. */
    public BigDecimal faturamento() throws SQLException {
        try (Connection c = Conexao.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(valor_total), 0) FROM locacoes WHERE status <> 'CANCELADA'")) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    private List<Locacao> consultar(String sql, Object... params) throws SQLException {
        List<Locacao> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao(); PreparedStatement st = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) st.setObject(i + 1, params[i]);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Locacao mapear(ResultSet rs) throws SQLException {
        Locacao l = new Locacao();
        l.setId(rs.getInt("id"));
        l.setVeiculoId(rs.getInt("veiculo_id"));
        l.setClienteId(rs.getInt("cliente_id"));
        l.setDataInicio(rs.getDate("data_inicio").toLocalDate());
        l.setDataFim(rs.getDate("data_fim").toLocalDate());
        l.setValorTotal(rs.getBigDecimal("valor_total"));
        l.setStatus(StatusLocacao.valueOf(rs.getString("status")));
        l.setVeiculoNome(rs.getString("veiculo_nome"));
        l.setLocadorId(rs.getInt("locador_id"));
        l.setClienteNome(rs.getString("cliente_nome"));
        l.setClienteEmail(rs.getString("cliente_email"));
        l.setClienteTelefone(rs.getString("cliente_telefone"));
        l.setLocadorNome(rs.getString("locador_nome"));
        return l;
    }
}
