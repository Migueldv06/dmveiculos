package com.dmveiculos.controller;

import com.dmveiculos.dao.LocacaoDAO;
import com.dmveiculos.model.Locacao;
import com.dmveiculos.model.StatusLocacao;
import com.dmveiculos.model.Usuario;
import com.dmveiculos.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Lista e gerencia locações (READ / UPDATE / DELETE do CRUD de locações).
 *  - CLIENTE: vê as suas e pode cancelar antes da retirada;
 *  - LOCADOR: vê as dos seus carros e pode finalizar ou cancelar;
 *  - ADMIN:   vê todas e pode finalizar, cancelar ou excluir.
 */
@WebServlet("/locacoes")
public class LocacoesServlet extends HttpServlet {

    private final LocacaoDAO locacaoDAO = new LocacaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario u = Web.usuarioLogado(req);
        try {
            List<Locacao> lista;
            switch (u.getPerfil()) {
                case ADMIN:   lista = locacaoDAO.listarTodas(); break;
                case LOCADOR: lista = locacaoDAO.listarPorLocador(u.getId()); break;
                default:      lista = locacaoDAO.listarPorCliente(u.getId());
            }
            req.setAttribute("locacoes", lista);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Web.render(req, resp, "locacoes");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario u = Web.usuarioLogado(req);
        String acao = Web.texto(req, "acao");
        Integer id = Web.inteiro(req, "id");

        try {
            Locacao l = id == null ? null : locacaoDAO.buscarPorId(id);
            if (l == null) {
                Web.flash(req, "danger", "Locação não encontrada.");
            } else if ("cancelar".equals(acao) && podeCancelar(u, l)) {
                locacaoDAO.alterarStatus(l.getId(), StatusLocacao.CANCELADA);
                Web.flash(req, "success", "Locação #" + l.getId() + " cancelada.");
            } else if ("finalizar".equals(acao) && l.isConfirmada() && ehDonoOuAdmin(u, l)) {
                locacaoDAO.alterarStatus(l.getId(), StatusLocacao.FINALIZADA);
                Web.flash(req, "success", "Locação #" + l.getId() + " finalizada (veículo devolvido).");
            } else if ("excluir".equals(acao) && u.isAdmin()) {
                locacaoDAO.excluir(l.getId());
                Web.flash(req, "success", "Locação #" + l.getId() + " excluída.");
            } else {
                Web.flash(req, "danger", "Ação não permitida.");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Web.redirect(req, resp, "/locacoes");
    }

    private boolean ehDonoOuAdmin(Usuario u, Locacao l) {
        return u.isAdmin() || (u.isLocador() && l.getLocadorId() == u.getId());
    }

    private boolean podeCancelar(Usuario u, Locacao l) {
        if (!l.isConfirmada()) return false;
        if (u.isCliente()) return l.getClienteId() == u.getId() && l.isCancelavelPeloCliente();
        return ehDonoOuAdmin(u, l);
    }
}
