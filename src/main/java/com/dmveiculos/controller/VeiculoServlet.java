package com.dmveiculos.controller;

import com.dmveiculos.dao.LocacaoDAO;
import com.dmveiculos.dao.VeiculoDAO;
import com.dmveiculos.model.Usuario;
import com.dmveiculos.model.Veiculo;
import com.dmveiculos.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/** Página de detalhes de um veículo (pública), com o formulário para alugar. */
@WebServlet("/veiculo")
public class VeiculoServlet extends HttpServlet {

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final LocacaoDAO locacaoDAO = new LocacaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = Web.inteiro(req, "id");
        try {
            Veiculo v = id == null ? null : veiculoDAO.buscarPorId(id);
            Usuario u = Web.usuarioLogado(req);
            boolean dono = u != null && (u.isAdmin() || u.getId() == (v == null ? -1 : v.getLocadorId()));
            if (v == null || (!v.isAtivo() && !dono)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Veículo não encontrado.");
                return;
            }
            req.setAttribute("veiculo", v);
            req.setAttribute("reservas", locacaoDAO.reservasFuturas(v.getId()));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("hoje", LocalDate.now().toString());
        Web.render(req, resp, "veiculo");
    }
}
