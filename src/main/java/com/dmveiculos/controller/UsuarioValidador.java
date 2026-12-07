package com.dmveiculos.controller;

import com.dmveiculos.dao.UsuarioDAO;
import com.dmveiculos.model.Usuario;

import java.sql.SQLException;

/** Regras de validação de usuário usadas no cadastro público e no painel do admin. */
final class UsuarioValidador {

    private UsuarioValidador() {}

    /** @return mensagem de erro, ou null se estiver tudo certo. */
    static String validar(Usuario u, String senha, boolean senhaObrigatoria, UsuarioDAO dao) throws SQLException {
        if (u.getNome().length() < 3) return "Informe o nome completo.";
        if (u.getNome().length() > 100) return "Nome muito longo.";
        if (!u.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return "Informe um e-mail válido.";
        if (u.getPerfil() == null) return "Escolha o perfil.";
        boolean temSenha = senha != null && !senha.isEmpty();
        if (senhaObrigatoria && !temSenha) return "Informe uma senha.";
        if (temSenha && senha.length() < 6) return "A senha deve ter pelo menos 6 caracteres.";
        if (dao.emailEmUso(u.getEmail(), u.getId())) return "Este e-mail já está cadastrado.";
        return null;
    }
}
