package com.locadora.controller;

import com.locadora.dao.ClienteDAO;
import com.locadora.model.Cliente;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/clientes")
public class ClienteServlet extends HttpServlet {
    private ClienteDAO dao = new ClienteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String acao = req.getParameter("acao");
        try {
            if ("excluir".equals(acao)) {
                int id = Integer.parseInt(req.getParameter("id"));
                dao.excluir(id);
            }
            req.setAttribute("clientes", dao.listar());
            req.getRequestDispatcher("clientes.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setCharacterEncoding("UTF-8");
            Cliente c = new Cliente();
            c.setNome(req.getParameter("nome"));
            c.setCpf(req.getParameter("cpf"));
            c.setCnh(req.getParameter("cnh"));
            c.setTelefone(req.getParameter("telefone"));

            dao.salvar(c);
            resp.sendRedirect("clientes");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
