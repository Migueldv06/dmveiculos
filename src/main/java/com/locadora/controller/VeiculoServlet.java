package com.locadora.controller;

import com.locadora.dao.VeiculoDAO;
import com.locadora.model.Veiculo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/veiculos")
public class VeiculoServlet extends HttpServlet {
    private VeiculoDAO dao = new VeiculoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String acao = req.getParameter("acao");
        try {
            if ("excluir".equals(acao)) {
                int id = Integer.parseInt(req.getParameter("id"));
                dao.excluir(id);
            }
            req.setAttribute("veiculos", dao.listar());
            req.getRequestDispatcher("veiculos.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setCharacterEncoding("UTF-8");
            Veiculo v = new Veiculo();
            v.setModelo(req.getParameter("modelo"));
            v.setMarca(req.getParameter("marca"));
            v.setPlaca(req.getParameter("placa"));
            v.setAno(Integer.parseInt(req.getParameter("ano")));
            v.setValorDiaria(Double.parseDouble(req.getParameter("valorDiaria")));
            v.setStatus(req.getParameter("status"));

            dao.salvar(v);
            resp.sendRedirect("veiculos");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
