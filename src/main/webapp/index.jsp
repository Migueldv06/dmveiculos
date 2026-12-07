<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>DM Veículos - Locadora de Veículos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<!-- Navbar Dinâmica -->
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
  <div class="container">
    <a class="navbar-brand fw-bold" href="index.jsp">🚗 DM Veículos</a>
    <div class="d-flex">
      <c:choose>
        <c:when test="${empty sessionScope.usuarioLogado}">
          <a href="login.jsp" class="btn btn-outline-light me-2">Entrar</a>
          <a href="cadastro.jsp" class="btn btn-primary">Cadastrar-se</a>
        </c:when>
        <c:otherwise>
          <span class="navbar-text me-3">Olá, <strong>${sessionScope.usuarioLogado.nome}</strong> (${sessionScope.usuarioLogado.perfil})</span>
          <c:if test="${sessionScope.usuarioLogado.perfil == 'ADMIN'}">
             <a href="admin/usuarios.jsp" class="btn btn-warning btn-sm me-2">Painel Admin</a>
          </c:if>
          <c:if test="${sessionScope.usuarioLogado.perfil == 'LOCADOR'}">
             <a href="locador/anunciar.jsp" class="btn btn-success btn-sm me-2">+ Anunciar Carro</a>
          </c:if>
          <a href="logout" class="btn btn-outline-danger btn-sm">Sair</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</nav>

<!-- Filtro de Busca de Veículos -->
<div class="container my-4">
  <div class="card p-3 shadow-sm mb-4">
    <h5 class="mb-3">🔍 Encontre seu veículo ideal</h5>
    <form action="veiculos" method="GET" class="row g-3">
      <div class="col-md-4">
        <input type="text" name="busca" class="form-control" placeholder="Marca ou Modelo..." value="${param.busca}">
      </div>
      <div class="col-md-3">
        <select name="categoria" class="form-select">
          <option value="">Todas as Categorias</option>
          <option value="Sedan" ${param.categoria == 'Sedan' ? 'selected' : ''}>Sedan</option>
          <option value="SUV" ${param.categoria == 'SUV' ? 'selected' : ''}>SUV</option>
          <option value="Hatch" ${param.categoria == 'Hatch' ? 'selected' : ''}>Hatch</option>
        </select>
      </div>
      <div class="col-md-3">
        <input type="number" name="precoMax" class="form-control" placeholder="Preço Máx / dia (R$)" value="${param.precoMax}">
      </div>
      <div class="col-md-2">
        <button type="submit" class="btn btn-primary w-100">Filtrar</button>
      </div>
    </form>
  </div>

  <!-- Catálogo de Veículos com Imagens -->
  <div class="row">
    <c:forEach var="v" items="${veiculosList}">
      <div class="col-md-4 mb-4">
        <div class="card h-100 shadow-sm">
          <img src="${v.imagemUrl}" class="card-img-top" alt="${v.modelo}" style="height: 200px; object-fit: cover;">
          <div class="card-body">
            <span class="badge bg-secondary mb-2">${v.categoria}</span>
            <h5 class="card-title">${v.marca} ${v.modelo}</h5>
            <p class="text-primary fw-bold fs-5 mb-3">R$ ${v.precoDiaria} <small class="text-muted fs-6">/ dia</small></p>
            
            <c:choose>
              <c:when test="${empty sessionScope.usuarioLogado}">
                <a href="login.jsp?msg=alugar" class="btn btn-outline-primary w-100">Faça login para alugar</a>
              </c:when>
              <c:when test="${sessionScope.usuarioLogado.perfil == 'CLIENTE'}">
                <a href="alugar?veiculoId=${v.id}" class="btn btn-success w-100">Alugar Agora</a>
              </c:when>
              <c:otherwise>
                <button class="btn btn-secondary w-100" disabled>Conta não-cliente</button>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </c:forEach>
  </div>
</div>
</body>
</html>