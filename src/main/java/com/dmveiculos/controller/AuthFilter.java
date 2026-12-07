package com.dmveiculos.filter;

import com.dmveiculos.model.Usuario;
import com.dmveiculos.model.Perfil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        String uri = req.getRequestURI();
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuarioLogado") : null;

        // Páginas e recursos públicos (Acesso sem login)
        boolean isPublicUrl = uri.endsWith("/") || uri.endsWith("index.jsp") || uri.contains("veiculos") 
                           || uri.contains("login") || uri.contains("cadastro") || uri.contains("/css/");

        if (isPublicUrl) {
            chain.doFilter(request, response);
            return;
        }

        if (usuario == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?erro=necessario_login");
            return;
        }

        // Restrições de perfil
        if (uri.contains("/admin/") && usuario.getPerfil() != Perfil.ADMIN) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso restrito ao Administrador.");
            return;
        }

        if (uri.contains("/locador/") && usuario.getPerfil() != Perfil.LOCADOR && usuario.getPerfil() != Perfil.ADMIN) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso restrito a Locadores.");
            return;
        }

        chain.doFilter(request, response);
    }
}