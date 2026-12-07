<%@ page isErrorPage="true" %>
<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="codigo" value="${requestScope['javax.servlet.error.status_code']}"/>
<c:choose>
    <c:when test="${not empty tituloErro}"><c:set var="titulo" value="${tituloErro}"/></c:when>
    <c:when test="${codigo == 403}"><c:set var="titulo" value="Acesso negado"/></c:when>
    <c:when test="${codigo == 404}"><c:set var="titulo" value="Página não encontrada"/></c:when>
    <c:otherwise><c:set var="titulo" value="Algo deu errado"/></c:otherwise>
</c:choose>
<c:choose>
    <c:when test="${not empty mensagemErro}"><c:set var="detalhe" value="${mensagemErro}"/></c:when>
    <c:when test="${codigo == 403 or codigo == 404}"><c:set var="detalhe" value="${requestScope['javax.servlet.error.message']}"/></c:when>
    <c:otherwise><c:set var="detalhe" value="Ocorreu um erro inesperado. Tente novamente; se continuar, verifique o console do servidor."/></c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container py-5 text-center" style="max-width: 640px">
    <div class="display-1 fw-bold text-body-tertiary">${empty codigo ? '!' : codigo}</div>
    <h1 class="h3 page-title"><c:out value="${titulo}"/></h1>
    <p class="text-muted"><c:out value="${detalhe}"/></p>
    <a href="${ctx}/" class="btn btn-primary mt-2"><i class="bi bi-house me-1"></i>Voltar ao catálogo</a>
</div>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
