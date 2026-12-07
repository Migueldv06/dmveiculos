<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="titulo" value="Usuários"/>
<c:set var="menu" value="usuarios"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container mt-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div>
            <h1 class="h3 page-title mb-0">Usuários</h1>
            <p class="text-muted mb-0">Cadastre locadores, clientes e outros administradores.</p>
        </div>
        <a href="${ctx}/admin/usuarios?acao=novo" class="btn btn-destaque"><i class="bi bi-person-plus me-1"></i>Novo usuário</a>
    </div>

    <form method="get" action="${ctx}/admin/usuarios" class="card-painel p-3 mb-3">
        <div class="row g-2">
            <div class="col-md-6">
                <input type="text" name="q" class="form-control" placeholder="Buscar por nome ou e-mail..." value="${fn:escapeXml(param.q)}" aria-label="Buscar">
            </div>
            <div class="col-md-4">
                <select name="perfil" class="form-select" aria-label="Perfil">
                    <option value="">Todos os perfis</option>
                    <c:forEach var="p" items="${perfis}">
                        <option value="${p.name}" ${param.perfil == p.name ? 'selected' : ''}>${p.descricao}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2 d-grid"><button class="btn btn-primary"><i class="bi bi-funnel me-1"></i>Filtrar</button></div>
        </div>
    </form>

    <div class="card-painel overflow-hidden">
        <div class="table-responsive">
            <table class="table align-middle mb-0">
                <thead>
                <tr><th>Nome</th><th>E-mail</th><th>CPF/CNPJ</th><th>Telefone</th><th>Perfil</th><th>Desde</th><th class="text-end">Ações</th></tr>
                </thead>
                <tbody>
                <c:forEach var="u" items="${usuarios}">
                    <tr>
                        <td class="fw-semibold"><c:out value="${u.nome}"/> <c:if test="${u.id == eu.id}"><span class="badge text-bg-light border">você</span></c:if></td>
                        <td><c:out value="${u.email}"/></td>
                        <td class="small"><c:out value="${u.cpf}"/></td>
                        <td class="small text-nowrap"><c:out value="${u.telefone}"/></td>
                        <td>
                            <span class="badge ${u.admin ? 'text-bg-danger' : (u.locador ? 'text-bg-warning' : 'text-bg-primary')}">${u.perfil.descricao}</span>
                        </td>
                        <td class="small text-muted">${u.dataCriacaoFmt}</td>
                        <td class="text-end text-nowrap">
                            <a href="${ctx}/admin/usuarios?acao=editar&id=${u.id}" class="btn btn-sm btn-outline-primary" title="Editar"><i class="bi bi-pencil"></i></a>
                            <c:if test="${u.id != eu.id}">
                                <form method="post" action="${ctx}/admin/usuarios" class="d-inline"
                                      onsubmit="return confirm('Excluir este usuário? Os veículos e locações dele também serão apagados.')">
                                    <input type="hidden" name="id" value="${u.id}">
                                    <button name="acao" value="excluir" class="btn btn-sm btn-outline-danger" title="Excluir"><i class="bi bi-trash"></i></button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty usuarios}">
                    <tr><td colspan="7" class="text-center text-muted py-4">Nenhum usuário encontrado.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
