package com.dmveiculos.controller;

import com.dmveiculos.model.Usuario;
import com.dmveiculos.util.Web;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Leva cada perfil para a sua área. */
@WebServlet("/painel")
public class PainelServlet extends HttpServlet {

    static String paginaInicial(Usuario u) {
        switch (u.getPerfil()) {
            case ADMIN:   return "/admin";
            case LOCADOR: return "/locador/veiculos";
            default:      return "/";
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Web.redirect(req, resp, paginaInicial(Web.usuarioLogado(req)));
    }
}
