<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Gestão de Clientes</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <div class="container py-4">
        <a href="index.jsp" class="btn btn-outline-secondary mb-3">← Voltar ao Menu</a>
        <h2>👤 Gestão de Clientes</h2>

        <!-- Formulário de Cadastro -->
        <div class="card p-3 mb-4 shadow-sm">
            <form action="clientes" method="post" class="row g-3">
                <div class="col-md-4">
                    <input type="text" name="nome" class="form-control" placeholder="Nome Completo" required>
                </div>
                <div class="col-md-3">
                    <input type="text" name="cpf" class="form-control" placeholder="CPF" required>
                </div>
                <div class="col-md-2">
                    <input type="text" name="cnh" class="form-control" placeholder="Nº CNH" required>
                </div>
                <div class="col-md-2">
                    <input type="text" name="telefone" class="form-control" placeholder="Telefone" required>
                </div>
                <div class="col-md-1">
                    <button type="submit" class="btn btn-success w-100">Salvar</button>
                </div>
            </form>
        </div>

        <!-- Tabela de Listagem -->
        <table class="table table-striped table-hover bg-white rounded shadow-sm">
            <thead class="table-dark">
                <tr>
                    <th>ID</th><th>Nome</th><th>CPF</th><th>CNH</th><th>Telefone</th><th>Ações</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${clientes}">
                    <tr>
                        <td>${c.id}</td>
                        <td>${c.nome}</td>
                        <td>${c.cpf}</td>
                        <td>${c.cnh}</td>
                        <td>${c.telefone}</td>
                        <td>
                            <a href="clientes?acao=excluir&id=${c.id}" class="btn btn-danger btn-sm" onclick="return confirm('Deseja excluir?')">Excluir</a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</body>
</html>
