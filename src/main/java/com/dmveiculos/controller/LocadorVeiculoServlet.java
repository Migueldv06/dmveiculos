package com.dmveiculos.controller;

import com.dmveiculos.dao.UsuarioDAO;
import com.dmveiculos.dao.VeiculoDAO;
import com.dmveiculos.model.Usuario;
import com.dmveiculos.model.Veiculo;
import com.dmveiculos.util.Web;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * CRUD de veículos (anúncios) do locador, com upload de foto.
 * O ADMIN também acessa e enxerga os veículos de todos os locadores.
 *
 *   GET  /locador/veiculos                 -> lista
 *   GET  /locador/veiculos?acao=novo       -> formulário vazio
 *   GET  /locador/veiculos?acao=editar&id= -> formulário preenchido
 *   POST acao=salvar | excluir | ativar | desativar | removerImagem
 */
@WebServlet("/locador/veiculos")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class LocadorVeiculoServlet extends HttpServlet {

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario u = Web.usuarioLogado(req);
        String acao = Web.texto(req, "acao");
        try {
            if ("novo".equals(acao)) {
                abrirFormulario(req, resp, new Veiculo(), null);
                return;
            }
            if ("editar".equals(acao)) {
                Veiculo v = buscarComPermissao(req, u);
                if (v == null) {
                    Web.redirect(req, resp, "/locador/veiculos");
                    return;
                }
                abrirFormulario(req, resp, v, null);
                return;
            }
            req.setAttribute("veiculos", veiculoDAO.listarPorLocador(u.isAdmin() ? null : u.getId()));
            Web.render(req, resp, "locador/veiculos");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario u = Web.usuarioLogado(req);
        String acao = Web.texto(req, "acao");
        try {
            if ("salvar".equals(acao)) {
                salvar(req, resp, u);
                return;
            }
            Veiculo v = buscarComPermissao(req, u);
            if (v != null) {
                switch (acao) {
                    case "excluir":
                        veiculoDAO.excluir(v.getId());
                        Web.flash(req, "success", v.getNomeCompleto() + " foi excluído.");
                        break;
                    case "ativar":
                    case "desativar":
                        boolean ativo = "ativar".equals(acao);
                        veiculoDAO.alterarAtivo(v.getId(), ativo);
                        Web.flash(req, "success", "Anúncio de " + v.getNomeCompleto() + (ativo ? " publicado." : " pausado (não aparece no catálogo)."));
                        break;
                    case "removerImagem":
                        veiculoDAO.removerImagemUpload(v.getId());
                        Web.flash(req, "success", "Foto removida.");
                        Web.redirect(req, resp, "/locador/veiculos?acao=editar&id=" + v.getId());
                        return;
                    default:
                        Web.flash(req, "danger", "Ação desconhecida.");
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Web.redirect(req, resp, "/locador/veiculos");
    }

    private void salvar(HttpServletRequest req, HttpServletResponse resp, Usuario u)
            throws ServletException, IOException, SQLException {
        Integer id = Web.inteiro(req, "id");
        Veiculo existente = null;
        if (id != null && id > 0) {
            existente = buscarComPermissao(req, u);
            if (existente == null) {
                Web.redirect(req, resp, "/locador/veiculos");
                return;
            }
        }

        Veiculo v = new Veiculo();
        v.setId(id == null ? 0 : id);
        v.setMarca(Web.texto(req, "marca"));
        v.setModelo(Web.texto(req, "modelo"));
        Integer ano = Web.inteiro(req, "ano");
        v.setAno(ano == null ? 0 : ano);
        v.setCategoria(Web.texto(req, "categoria"));
        v.setCambio(Web.texto(req, "cambio"));
        v.setCombustivel(Web.texto(req, "combustivel"));
        Integer lugares = Web.inteiro(req, "lugares");
        v.setLugares(lugares == null ? 0 : lugares);
        v.setPlaca(Web.texto(req, "placa").toUpperCase());
        v.setPrecoDiaria(Web.decimal(req, "precoDiaria"));
        v.setDescricao(Web.texto(req, "descricao"));
        v.setImagemUrl(Web.texto(req, "imagemUrl"));
        v.setAtivo(req.getParameter("ativo") != null);
        if (existente != null) v.setTemImagemUpload(existente.isTemImagemUpload());

        // Dono do anúncio: o próprio locador; o admin escolhe na lista
        if (u.isAdmin()) {
            Integer locadorId = Web.inteiro(req, "locadorId");
            v.setLocadorId(locadorId == null ? 0 : locadorId);
        } else {
            v.setLocadorId(u.getId());
        }

        // Foto enviada (opcional)
        VeiculoDAO.Imagem img = null;
        String erro = null;
        try {
            Part foto = req.getPart("foto");
            if (foto != null && foto.getSize() > 0) {
                String tipo = foto.getContentType();
                if (tipo == null || !tipo.startsWith("image/")) {
                    erro = "O arquivo enviado não é uma imagem.";
                } else {
                    img = new VeiculoDAO.Imagem();
                    img.tipo = tipo;
                    try (InputStream in = foto.getInputStream()) {
                        img.dados = in.readAllBytes();
                    }
                }
            }
        } catch (IllegalStateException tamanhoExcedido) {
            erro = "A foto deve ter no máximo 5 MB.";
        }

        if (erro == null) erro = validar(v, u);
        if (erro != null) {
            abrirFormulario(req, resp, v, erro);
            return;
        }

        if (existente == null) {
            veiculoDAO.inserir(v, img);
            Web.flash(req, "success", v.getNomeCompleto() + " anunciado com sucesso!");
        } else {
            veiculoDAO.atualizar(v, img);
            Web.flash(req, "success", v.getNomeCompleto() + " atualizado.");
        }
        Web.redirect(req, resp, "/locador/veiculos");
    }

    private String validar(Veiculo v, Usuario u) throws SQLException {
        int anoMax = LocalDate.now().getYear() + 1;
        if (v.getMarca().isEmpty()) return "Informe a marca.";
        if (v.getModelo().isEmpty()) return "Informe o modelo.";
        if (v.getAno() < 1950 || v.getAno() > anoMax) return "Ano inválido (entre 1950 e " + anoMax + ").";
        if (!Veiculo.CATEGORIAS.contains(v.getCategoria())) return "Escolha a categoria.";
        if (!Veiculo.CAMBIOS.contains(v.getCambio())) return "Escolha o câmbio.";
        if (!Veiculo.COMBUSTIVEIS.contains(v.getCombustivel())) return "Escolha o combustível.";
        if (v.getLugares() < 1 || v.getLugares() > 20) return "Número de lugares inválido.";
        if (v.getPrecoDiaria() == null || v.getPrecoDiaria().compareTo(BigDecimal.ONE) < 0) return "Informe o valor da diária.";
        if (v.getPrecoDiaria().compareTo(new BigDecimal("99999")) > 0) return "Valor da diária muito alto.";
        if (v.getPlaca().length() > 10) return "Placa inválida.";
        String url = v.getImagemUrl();
        if (!url.isEmpty() && !(url.startsWith("http://") || url.startsWith("https://") || url.startsWith("img/")))
            return "A URL da imagem deve começar com http:// ou https://";
        if (url.length() > 500) return "URL da imagem muito longa.";
        if (u.isAdmin()) {
            Usuario dono = usuarioDAO.buscarPorId(v.getLocadorId());
            if (dono == null || !dono.isLocador()) return "Escolha o locador dono do anúncio.";
        }
        return null;
    }

    private void abrirFormulario(HttpServletRequest req, HttpServletResponse resp, Veiculo v, String erro)
            throws ServletException, IOException, SQLException {
        req.setAttribute("veiculo", v);
        req.setAttribute("erro", erro);
        req.setAttribute("categorias", Veiculo.CATEGORIAS);
        req.setAttribute("cambios", Veiculo.CAMBIOS);
        req.setAttribute("combustiveis", Veiculo.COMBUSTIVEIS);
        req.setAttribute("anoMax", LocalDate.now().getYear() + 1);
        if (Web.usuarioLogado(req).isAdmin()) req.setAttribute("locadores", usuarioDAO.listarLocadores());
        Web.render(req, resp, "locador/veiculo-form");
    }

    /** Busca o veículo do parâmetro "id" garantindo que o locador só mexa nos próprios. */
    private Veiculo buscarComPermissao(HttpServletRequest req, Usuario u) throws SQLException {
        Integer id = Web.inteiro(req, "id");
        Veiculo v = id == null ? null : veiculoDAO.buscarPorId(id);
        if (v == null || (!u.isAdmin() && v.getLocadorId() != u.getId())) {
            Web.flash(req, "danger", "Veículo não encontrado.");
            return null;
        }
        return v;
    }
}
