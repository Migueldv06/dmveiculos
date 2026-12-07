package com.dmveiculos.controller;

import com.dmveiculos.dao.UsuarioDAO;
import com.dmveiculos.model.Usuario;
import com.dmveiculos.util.Senha;
import com.dmveiculos.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (Web.usuarioLogado(req) != null) {
            Web.redirect(req, resp, "/painel");
            return;
        }
        Web.render(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Web.texto(req, "email").toLowerCase();
        String senha = req.getParameter("senha");

        Usuario u;
        try {
            u = usuarioDAO.buscarPorEmail(email);
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        if (u == null || !Senha.confere(senha, u.getSenha())) {
            req.setAttribute("erro", "E-mail ou senha incorretos.");
            Web.render(req, resp, "login");
            return;
        }
        entrar(req, resp, u, Web.texto(req, "voltar"));
    }

    /** Coloca o usuário na sessão e redireciona (usado também pelo cadastro). */
    static void entrar(HttpServletRequest req, HttpServletResponse resp, Usuario u, String voltar) throws IOException {
        HttpSession antiga = req.getSession(false);
        if (antiga != null) antiga.invalidate(); // nova sessão a cada login (segurança)
        HttpSession s = req.getSession(true);
        u.setSenha(null); // não guarda o hash na sessão
        s.setAttribute(Web.USUARIO_SESSAO, u);
        Web.flash(req, "success", "Bem-vindo(a), " + u.getPrimeiroNome() + "!");

        String destino = Web.caminhoSeguro(voltar);
        Web.redirect(req, resp, destino != null ? destino : PainelServlet.paginaInicial(u));
    }
}
