package com.dmveiculos.controller;

import com.dmveiculos.dao.LocacaoDAO;
import com.dmveiculos.dao.VeiculoDAO;
import com.dmveiculos.model.Locacao;
import com.dmveiculos.model.Usuario;
import com.dmveiculos.model.Veiculo;
import com.dmveiculos.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/** Cliente aluga um veículo (CREATE do CRUD de locações). Acesso: apenas CLIENTE. */
@WebServlet("/alugar")
public class AlugarServlet extends HttpServlet {

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final LocacaoDAO locacaoDAO = new LocacaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Quem chegar aqui por link (ex.: depois do login) volta para a página do carro
        Integer id = Web.inteiro(req, "veiculoId");
        Web.redirect(req, resp, id == null ? "/" : "/veiculo?id=" + id);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario cliente = Web.usuarioLogado(req);
        Integer veiculoId = Web.inteiro(req, "veiculoId");
        LocalDate inicio = Web.data(req, "dataInicio");
        LocalDate fim = Web.data(req, "dataFim");
        String voltar = "/veiculo?id=" + veiculoId;

        try {
            Veiculo v = veiculoId == null ? null : veiculoDAO.buscarPorId(veiculoId);
            if (v == null || !v.isAtivo()) {
                Web.flash(req, "danger", "Veículo indisponível.");
                Web.redirect(req, resp, "/");
                return;
            }
            if (inicio == null || fim == null) {
                Web.flash(req, "danger", "Informe as datas de retirada e devolução.");
            } else if (inicio.isBefore(LocalDate.now())) {
                Web.flash(req, "danger", "A data de retirada não pode estar no passado.");
            } else if (fim.isBefore(inicio)) {
                Web.flash(req, "danger", "A devolução deve ser no mesmo dia ou depois da retirada.");
            } else if (Locacao.calcularDiarias(inicio, fim) > 60) {
                Web.flash(req, "danger", "O período máximo de locação é de 60 dias.");
            } else {
                Locacao l = new Locacao();
                l.setVeiculoId(v.getId());
                l.setClienteId(cliente.getId());
                l.setDataInicio(inicio);
                l.setDataFim(fim);
                l.setValorTotal(v.getPrecoDiaria().multiply(BigDecimal.valueOf(Locacao.calcularDiarias(inicio, fim))));

                if (locacaoDAO.criar(l)) {
                    Web.flash(req, "success", "Locação confirmada! " + v.getNomeCompleto() + " reservado de "
                            + l.getDataInicioFmt() + " a " + l.getDataFimFmt() + ".");
                    Web.redirect(req, resp, "/locacoes");
                    return;
                }
                Web.flash(req, "danger", "Este veículo já está reservado em parte desse período. Escolha outras datas.");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Web.redirect(req, resp, voltar);
    }
}
