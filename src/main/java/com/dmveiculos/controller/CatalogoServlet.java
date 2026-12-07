package com.dmveiculos.controller;

import com.dmveiculos.dao.VeiculoDAO;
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

/** Tela principal (pública): catálogo de veículos com busca e filtros. */
@WebServlet(urlPatterns = {"", "/catalogo"})
public class CatalogoServlet extends HttpServlet {

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        VeiculoDAO.Filtro f = new VeiculoDAO.Filtro();
        f.texto = Web.texto(req, "q");
        f.categoria = Web.texto(req, "categoria");
        f.cambio = Web.texto(req, "cambio");
        f.combustivel = Web.texto(req, "combustivel");
        f.precoMin = Web.decimal(req, "precoMin");
        f.precoMax = Web.decimal(req, "precoMax");
        f.lugaresMin = Web.inteiro(req, "lugares");
        f.ordem = Web.texto(req, "ordem");

        LocalDate ini = Web.data(req, "dataInicio");
        LocalDate fim = Web.data(req, "dataFim");
        if (ini != null && fim != null) {
            if (fim.isBefore(ini)) {
                req.setAttribute("avisoDatas", "A data de devolução deve ser igual ou posterior à de retirada.");
            } else {
                f.dataInicio = ini;
                f.dataFim = fim;
            }
        }

        try {
            req.setAttribute("veiculos", veiculoDAO.buscarCatalogo(f));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("categorias", Veiculo.CATEGORIAS);
        req.setAttribute("cambios", Veiculo.CAMBIOS);
        req.setAttribute("combustiveis", Veiculo.COMBUSTIVEIS);
        req.setAttribute("hoje", LocalDate.now().toString());
        Web.render(req, resp, "catalogo");
    }
}
