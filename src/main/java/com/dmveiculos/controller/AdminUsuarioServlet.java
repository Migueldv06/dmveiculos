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

/**
 * CRUD completo de usuários, feito pelo ADMIN (cria locadores, clientes e outros admins).
 *   GET  /admin/usuarios[?q=&perfil=]       -> lista com filtro
 *   GET  /admin/usuarios?acao=novo          -> formulário vazio
 *   GET  /admin/usuarios?acao=editar&id=    -> formulário preenchido
 *   POST acao=salvar | excluir
 */
@WebServlet("/admin/usuarios")
public class AdminUsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String acao = Web.texto(req, "acao");
        try {
            if ("novo".equals(acao)) {
                Usuario novo = new Usuario();
                novo.setPerfil(perfilParam(req) != null ? perfilParam(req) : Perfil.LOCADOR);
                abrirFormulario(req, resp, novo, null);
                return;
            }
            if ("editar".equals(acao)) {
                Integer id = Web.inteiro(req, "id");
                Usuario u = id == null ? null : usuarioDAO.buscarPorId(id);
                if (u == null) {
                    Web.flash(req, "danger", "Usuário não encontrado.");
                    Web.redirect(req, resp, "/admin/usuarios");
                    return;
                }
                abrirFormulario(req, resp, u, null);
                return;
            }
            req.setAttribute("usuarios", usuarioDAO.listar(Web.texto(req, "q"), perfilParam(req)));
            req.setAttribute("perfis", Perfil.values());
            Web.render(req, resp, "admin/usuarios");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario logado = Web.usuarioLogado(req);
        String acao = Web.texto(req, "acao");
        try {
            if ("excluir".equals(acao)) {
                Integer id = Web.inteiro(req, "id");
                if (id == null) {
                    Web.flash(req, "danger", "Usuário não encontrado.");
                } else if (id == logado.getId()) {
                    Web.flash(req, "danger", "Você não pode excluir a sua própria conta.");
                } else {
                    usuarioDAO.excluir(id);
                    Web.flash(req, "success", "Usuário excluído (junto com seus anúncios e locações).");
                }
                Web.redirect(req, resp, "/admin/usuarios");
                return;
            }

            // salvar (novo ou edição)
            Usuario u = new Usuario();
            Integer id = Web.inteiro(req, "id");
            u.setId(id == null ? 0 : id);
            u.setNome(Web.texto(req, "nome"));
            u.setEmail(Web.texto(req, "email").toLowerCase());
            u.setCpf(Web.texto(req, "cpf"));
            u.setTelefone(Web.texto(req, "telefone"));
            u.setPerfil(perfilParam(req));
            String senha = req.getParameter("senha");
            boolean novo = u.getId() == 0;

            String erro = UsuarioValidador.validar(u, senha, novo, usuarioDAO);
            if (erro == null && !novo && usuarioDAO.buscarPorId(u.getId()) == null) erro = "Usuário não encontrado.";
            if (erro == null && u.getId() == logado.getId() && u.getPerfil() != Perfil.ADMIN)
                erro = "Você não pode remover o seu próprio acesso de administrador.";
            if (erro != null) {
                abrirFormulario(req, resp, u, erro);
                return;
            }

            u.setSenha(senha == null || senha.isEmpty() ? null : Senha.gerarHash(senha));
            if (novo) {
                usuarioDAO.inserir(u);
                Web.flash(req, "success", u.getPerfil().getDescricao() + " " + u.getNome() + " cadastrado.");
            } else {
                usuarioDAO.atualizar(u);
                Web.flash(req, "success", "Dados de " + u.getNome() + " atualizados.");
                if (u.getId() == logado.getId()) { // atualiza o nome mostrado no topo
                    Usuario atualizado = usuarioDAO.buscarPorId(u.getId());
                    atualizado.setSenha(null);
                    req.getSession().setAttribute(Web.USUARIO_SESSAO, atualizado);
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Web.redirect(req, resp, "/admin/usuarios");
    }

    private void abrirFormulario(HttpServletRequest req, HttpServletResponse resp, Usuario u, String erro)
            throws ServletException, IOException {
        req.setAttribute("form", u);
        req.setAttribute("erro", erro);
        req.setAttribute("perfis", Perfil.values());
        Web.render(req, resp, "admin/usuario-form");
    }

    private Perfil perfilParam(HttpServletRequest req) {
        try {
            return Perfil.valueOf(Web.texto(req, "perfil"));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
