package com.dmveiculos.controller;

import com.dmveiculos.dao.LocacaoDAO;
import com.dmveiculos.dao.UsuarioDAO;
import com.dmveiculos.dao.VeiculoDAO;
import com.dmveiculos.model.Locacao;
import com.dmveiculos.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Painel do administrador com números gerais do sistema. */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final LocacaoDAO locacaoDAO = new LocacaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            // Chaves como texto para a JSP conseguir ler ${porPerfil['CLIENTE']}
            Map<String, Integer> porPerfil = new HashMap<>();
            usuarioDAO.contarPorPerfil().forEach((perfil, qtd) -> porPerfil.put(perfil.name(), qtd));
            req.setAttribute("porPerfil", porPerfil);
            req.setAttribute("totalVeiculos", veiculoDAO.contar());
            req.setAttribute("totalLocacoes", locacaoDAO.contar());
            req.setAttribute("faturamento", locacaoDAO.faturamento());
            List<Locacao> todas = locacaoDAO.listarTodas();
            req.setAttribute("ultimasLocacoes", todas.subList(0, Math.min(5, todas.size())));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Web.render(req, resp, "admin/painel");
    }
}
