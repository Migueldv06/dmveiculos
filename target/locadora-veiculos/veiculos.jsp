<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Gestão de Veículos</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <div class="container py-4">
        <a href="index.jsp" class="btn btn-outline-secondary mb-3">← Voltar ao Menu</a>
        <h2>🚗 Gestão de Veículos</h2>

        <!-- Formulário de Cadastro -->
        <div class="card p-3 mb-4 shadow-sm">
            <form action="veiculos" method="post" class="row g-3">
                <div class="col-md-3">
                    <input type="text" name="modelo" class="form-control" placeholder="Modelo (ex: Civic)" required>
                </div>
                <div class="col-md-2">
                    <input type="text" name="marca" class="form-control" placeholder="Marca (ex: Honda)" required>
                </div>
                <div class="col-md-2">
                    <input type="text" name="placa" class="form-control" placeholder="Placa" required>
                </div>
                <div class="col-md-2">
                    <input type="number" name="ano" class="form-control" placeholder="Ano" required>
                </div>
                <div class="col-md-2">
                    <input type="number" step="0.01" name="valorDiaria" class="form-control" placeholder="Valor Diária" required>
                </div>
                <div class="col-md-1">
                    <button type="submit" class="btn btn-primary w-100">Salvar</button>
                </div>
            </form>
        </div>

        <!-- Tabela de Listagem -->
        <table class="table table-striped table-hover bg-white rounded shadow-sm">
            <thead class="table-dark">
                <tr>
                    <th>ID</th><th>Modelo</th><th>Marca</th><th>Placa</th><th>Ano</th><th>Diária</th><th>Status</th><th>Ações</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="v" items="${veiculos}">
                    <tr>
                        <td>${v.id}</td>
                        <td>${v.modelo}</td>
                        <td>${v.marca}</td>
                        <td>${v.placa}</td>
                        <td>${v.ano}</td>
                        <td>R$ ${v.valorDiaria}</td>
                        <td><span class="badge bg-success">${v.status}</span></td>
                        <td>
                            <a href="veiculos?acao=excluir&id=${v.id}" class="btn btn-danger btn-sm" onclick="return confirm('Deseja excluir?')">Excluir</a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</body>
</html>
