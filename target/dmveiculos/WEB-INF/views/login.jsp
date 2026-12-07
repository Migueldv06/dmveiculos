<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="titulo" value="Entrar"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container auth-wrap py-5">
    <div class="card auth-card">
        <div class="card-body p-4 p-md-5">
            <h1 class="h3 page-title mb-1">Entrar</h1>
            <p class="text-muted mb-4">Acesse sua conta para alugar ou gerenciar veículos.</p>

            <c:if test="${not empty erro}">
                <div class="alert alert-danger py-2"><i class="bi bi-exclamation-triangle me-1"></i>${erro}</div>
            </c:if>

            <form method="post" action="${ctx}/login">
                <input type="hidden" name="voltar" value="${fn:escapeXml(param.voltar)}">
                <div class="mb-3">
                    <label for="email" class="form-label">E-mail</label>
                    <input type="email" class="form-control form-control-lg" id="email" name="email" required autofocus
                           value="${fn:escapeXml(param.email)}">
                </div>
                <div class="mb-4">
                    <label for="senha" class="form-label">Senha</label>
                    <input type="password" class="form-control form-control-lg" id="senha" name="senha" required>
                </div>
                <button type="submit" class="btn btn-primary btn-lg w-100">Entrar</button>
            </form>

            <c:url var="urlCadastro" value="/cadastro"><c:param name="voltar" value="${param.voltar}"/></c:url>
            <p class="text-center mt-4 mb-0">Ainda não tem conta? <a href="${urlCadastro}" class="fw-semibold">Cadastre-se</a></p>
        </div>
    </div>

    <!-- Contas de demonstração: facilitam a apresentação do trabalho -->
    <div class="card-painel p-3 mt-4 contas-demo">
        <div class="small fw-semibold mb-2"><i class="bi bi-info-circle me-1"></i>Contas de demonstração (clique para preencher)</div>
        <div class="d-flex flex-wrap gap-2">
            <button type="button" class="btn btn-outline-secondary btn-sm" data-email="admin@dmveiculos.com" data-senha="admin123">Admin</button>
            <button type="button" class="btn btn-outline-secondary btn-sm" data-email="locador@dmveiculos.com" data-senha="locador123">Locador</button>
            <button type="button" class="btn btn-outline-secondary btn-sm" data-email="cliente@gmail.com" data-senha="cliente123">Cliente</button>
        </div>
    </div>
</div>

<script>
    document.querySelectorAll('.contas-demo button').forEach(function (b) {
        b.addEventListener('click', function () {
            document.getElementById('email').value = b.dataset.email;
            document.getElementById('senha').value = b.dataset.senha;
        });
    });
</script>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
