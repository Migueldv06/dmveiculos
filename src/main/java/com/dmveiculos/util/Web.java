package com.dmveiculos.util;

import com.dmveiculos.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Pequenos atalhos usados pelos servlets. */
public final class Web {

    public static final String USUARIO_SESSAO = "usuarioLogado";

    private Web() {}

    public static Usuario usuarioLogado(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (Usuario) s.getAttribute(USUARIO_SESSAO);
    }

    /** Abre uma JSP de /WEB-INF/views. */
    public static void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String caminho) throws IOException {
        resp.sendRedirect(req.getContextPath() + caminho);
    }

    /** Mensagem que aparece uma vez na próxima tela (tipo: success, danger, warning, info). */
    public static void flash(HttpServletRequest req, String tipo, String texto) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("tipo", tipo);
        m.put("texto", texto);
        req.getSession().setAttribute("flash", m);
    }

    public static String texto(HttpServletRequest req, String nome) {
        String v = req.getParameter(nome);
        return v == null ? "" : v.trim();
    }

    public static Integer inteiro(HttpServletRequest req, String nome) {
        try {
            return Integer.valueOf(texto(req, nome));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static BigDecimal decimal(HttpServletRequest req, String nome) {
        String v = texto(req, nome).replace(",", ".");
        if (v.isEmpty()) return null;
        try {
            return new BigDecimal(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static LocalDate data(HttpServletRequest req, String nome) {
        try {
            return LocalDate.parse(texto(req, nome));
        } catch (Exception e) {
            return null;
        }
    }

    /** Só aceita caminhos internos (evita redirecionar o usuário para outro site). */
    public static String caminhoSeguro(String caminho) {
        if (caminho == null || !caminho.startsWith("/") || caminho.startsWith("//") || caminho.contains("\\")) {
            return null;
        }
        return caminho;
    }
}
