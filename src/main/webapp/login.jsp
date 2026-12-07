<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login - DM Veículos</title>
</head>
<body>
    <h2>Acesso ao Sistema</h2>

    <%-- Exibe mensagem de erro se o login falhar --%>
    <% String erro = (String) request.getAttribute("mensagemErro"); %>
    <% if (erro != null) { %>
        <p style="color: red;"><%= erro %></p>
    <% } %>

    <form action="login" method="post">
        <div>
            <label for="usuario">Usuário:</label>
            <input type="text" id="usuario" name="usuario" required />
        </div>
        <br />
        <div>
            <label for="senha">Senha:</label>
            <input type="password" id="senha" name="senha" required />
        </div>
        <br />
        <button type="submit">Entrar</button>
    </form>
</body>
</html>