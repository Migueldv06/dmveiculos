package com.dmveiculos.controller;

import com.dmveiculos.dao.UsuarioDAO;
import com.dmveiculos.model.Perfil;
import com.dmveiculos.model.Usuario;
import com.dmveiculos.util.Senha;
import com.dmveiculos.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Cadastro público: qualquer pessoa pode criar uma conta de CLIENTE. */
@WebServlet("/cadastro")
public class CadastroServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.render(req, resp, "cadastro");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario u = new Usuario();
        u.setNome(Web.texto(req, "nome"));
        u.setEmail(Web.texto(req, "email").toLowerCase());
        u.setCpf(Web.texto(req, "cpf"));
        u.setTelefone(Web.texto(req, "telefone"));
        u.setPerfil(Perfil.CLIENTE);
        String senha = req.getParameter("senha");
        String confirmar = req.getParameter("confirmarSenha");

        try {
            String erro = UsuarioValidador.validar(u, senha, true, usuarioDAO);
            if (erro == null && !senha.equals(confirmar)) erro = "As senhas não conferem.";
            if (erro != null) {
                req.setAttribute("erro", erro);
                req.setAttribute("form", u);
                Web.render(req, resp, "cadastro");
                return;
            }
            u.setSenha(Senha.gerarHash(senha));
            usuarioDAO.inserir(u);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        LoginServlet.entrar(req, resp, u, Web.texto(req, "voltar"));
    }
}
