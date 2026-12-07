package com.dmveiculos.filter;

import com.dmveiculos.config.InicializadorBanco;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * Primeiro filtro de todas as requisições:
 *  - define UTF-8 (acentos nos formulários);
 *  - se o banco não estava disponível na subida, tenta de novo e, se continuar fora, mostra uma tela explicando.
 * Registrado no web.xml.
 */
public class ConfiguracaoFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpServletRequest req = (HttpServletRequest) request;
        String caminho = req.getServletPath();
        boolean estatico = caminho.startsWith("/css/") || caminho.startsWith("/img/") || caminho.startsWith("/vendor/");

        ServletContext ctx = req.getServletContext();
        if (!estatico && ctx.getAttribute("erroBanco") != null && !InicializadorBanco.inicializar(ctx)) {
            req.setAttribute("mensagemErro", ctx.getAttribute("erroBanco"));
            req.setAttribute("tituloErro", "Banco de dados indisponível");
            req.getRequestDispatcher("/WEB-INF/views/erro.jsp").forward(request, response);
            return;
        }
        chain.doFilter(request, response);
    }
}
