package com.dmveiculos.controller;

import com.dmveiculos.dao.VeiculoDAO;
import com.dmveiculos.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Entrega a foto de um veículo: /imagem?id=5
 *  1. se foi feito upload, devolve a imagem guardada no banco;
 *  2. senão, redireciona para a URL/arquivo cadastrado;
 *  3. senão, mostra uma imagem padrão.
 */
@WebServlet("/imagem")
public class ImagemServlet extends HttpServlet {

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = Web.inteiro(req, "id");
        VeiculoDAO.Imagem img;
        try {
            img = id == null ? null : veiculoDAO.buscarImagem(id);
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        if (img != null && img.dados != null && img.dados.length > 0) {
            resp.setContentType(img.tipo != null ? img.tipo : "image/jpeg");
            resp.setContentLength(img.dados.length);
            resp.setHeader("Cache-Control", "no-cache");
            resp.getOutputStream().write(img.dados);
            return;
        }
        if (img != null && img.url != null && !img.url.trim().isEmpty()) {
            String url = img.url.trim();
            if (url.startsWith("http://") || url.startsWith("https://")) {
                resp.sendRedirect(url);
            } else {
                Web.redirect(req, resp, "/" + url.replaceFirst("^/+", ""));
            }
            return;
        }
        Web.redirect(req, resp, "/img/sem-imagem.svg");
    }
}
