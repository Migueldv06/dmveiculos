<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="novo" value="${form.id == 0}"/>
<c:set var="titulo" value="${novo ? 'Novo usuário' : 'Editar usuário'}"/>
<c:set var="menu" value="usuarios"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container mt-4" style="max-width: 720px">
    <a href="${ctx}/admin/usuarios" class="small text-decoration-none"><i class="bi bi-arrow-left"></i> Voltar</a>
    <h1 class="h3 page-title mt-2 mb-3">${titulo}</h1>

    <c:if test="${not empty erro}">
        <div class="alert alert-danger"><i class="bi bi-exclamation-triangle me-1"></i><c:out value="${erro}"/></div>
    </c:if>

    <form method="post" action="${ctx}/admin/usuarios" class="card-painel p-4">
        <input type="hidden" name="acao" value="salvar">
        <input type="hidden" name="id" value="${form.id}">

        <div class="mb-3">
            <label class="form-label">Perfil de acesso</label>
            <div class="d-flex flex-wrap gap-3">
                <c:forEach var="p" items="${perfis}">
                    <div class="form-check">
                        <input class="form-check-input" type="radio" name="perfil" id="perfil_${p.name}" value="${p.name}" ${form.perfil == p ? 'checked' : ''} required>
                        <label class="form-check-label" for="perfil_${p.name}">${p.descricao}</label>
                    </div>
                </c:forEach>
            </div>
            <div class="form-text">Locador: anuncia carros. Cliente: aluga carros. Administrador: gerencia tudo.</div>
        </div>

        <div class="mb-3">
            <label for="nome" class="form-label">Nome (pessoa ou empresa)</label>
            <input type="text" class="form-control" id="nome" name="nome" required maxlength="100" value="${fn:escapeXml(form.nome)}">
        </div>
        <div class="mb-3">
            <label for="email" class="form-label">E-mail (login)</label>
            <input type="email" class="form-control" id="email" name="email" required maxlength="100" value="${fn:escapeXml(form.email)}">
        </div>
        <div class="row g-3 mb-3">
            <div class="col-sm-6">
                <label for="cpf" class="form-label">CPF / CNPJ</label>
                <input type="text" class="form-control" id="cpf" name="cpf" maxlength="18" value="${fn:escapeXml(form.cpf)}">
            </div>
            <div class="col-sm-6">
                <label for="telefone" class="form-label">Telefone</label>
                <input type="tel" class="form-control" id="telefone" name="telefone" maxlength="20" value="${fn:escapeXml(form.telefone)}">
            </div>
        </div>
        <div class="mb-4">
            <label for="senha" class="form-label">${novo ? 'Senha' : 'Nova senha'}</label>
            <input type="password" class="form-control" id="senha" name="senha" minlength="6" ${novo ? 'required' : ''}
                   placeholder="${novo ? 'Mínimo 6 caracteres' : 'Deixe em branco para manter a atual'}">
        </div>

        <div class="d-flex gap-2">
            <button type="submit" class="btn btn-destaque"><i class="bi bi-check-lg me-1"></i>Salvar</button>
            <a href="${ctx}/admin/usuarios" class="btn btn-outline-secondary">Cancelar</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
