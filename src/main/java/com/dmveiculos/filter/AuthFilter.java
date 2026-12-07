package com.dmveiculos.filter;

import com.dmveiculos.model.Perfil;
import com.dmveiculos.model.Usuario;
import com.dmveiculos.util.Web;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Controle de acesso por perfil. Mapeado no web.xml apenas para as áreas restritas:
 *   /admin/*    -> somente ADMIN
 *   /locador/*  -> LOCADOR ou ADMIN
 *   /alugar     -> somente CLIENTE
 *   /locacoes, /painel -> qualquer usuário logado
 * O catálogo e a página de cada veículo são públicos (não passam por aqui).
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        Usuario usuario = Web.usuarioLogado(req);
        String caminho = req.getServletPath();

        if (usuario == null) {
            // Guarda a página pedida para voltar a ela depois do login
            String voltar = "GET".equals(req.getMethod()) ? caminho + (req.getQueryString() != null ? "?" + req.getQueryString() : "") : "/";
            Web.flash(req, "warning", "Faça login para continuar.");
            Web.redirect(req, resp, "/login?voltar=" + URLEncoder.encode(voltar, StandardCharsets.UTF_8.name()));
            return;
        }

        Perfil p = usuario.getPerfil();
        boolean permitido = true;
        if (caminho.startsWith("/admin")) {
            permitido = p == Perfil.ADMIN;
        } else if (caminho.startsWith("/locador")) {
            permitido = p == Perfil.LOCADOR || p == Perfil.ADMIN;
        } else if (caminho.startsWith("/alugar")) {
            permitido = p == Perfil.CLIENTE;
        }

        if (!permitido) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Seu perfil não tem acesso a esta área.");
            return;
        }
        chain.doFilter(request, response);
    }
}
