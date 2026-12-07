<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="titulo" value="Criar conta"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container auth-wrap py-5" style="max-width: 560px">
    <div class="card auth-card">
        <div class="card-body p-4 p-md-5">
            <h1 class="h3 page-title mb-1">Criar conta</h1>
            <p class="text-muted mb-4">Cadastre-se como cliente para alugar veículos.</p>

            <c:if test="${not empty erro}">
                <div class="alert alert-danger py-2"><i class="bi bi-exclamation-triangle me-1"></i>${erro}</div>
            </c:if>

            <form method="post" action="${ctx}/cadastro" id="formCadastro">
                <input type="hidden" name="voltar" value="${fn:escapeXml(param.voltar)}">
                <div class="mb-3">
                    <label for="nome" class="form-label">Nome completo</label>
                    <input type="text" class="form-control" id="nome" name="nome" required maxlength="100" value="${fn:escapeXml(form.nome)}">
                </div>
                <div class="mb-3">
                    <label for="email" class="form-label">E-mail</label>
                    <input type="email" class="form-control" id="email" name="email" required maxlength="100" value="${fn:escapeXml(form.email)}">
                </div>
                <div class="row g-3 mb-3">
                    <div class="col-sm-6">
                        <label for="cpf" class="form-label">CPF</label>
                        <input type="text" class="form-control" id="cpf" name="cpf" maxlength="14" placeholder="000.000.000-00" value="${fn:escapeXml(form.cpf)}">
                    </div>
                    <div class="col-sm-6">
                        <label for="telefone" class="form-label">Telefone</label>
                        <input type="tel" class="form-control" id="telefone" name="telefone" maxlength="20" placeholder="(00) 00000-0000" value="${fn:escapeXml(form.telefone)}">
                    </div>
                </div>
                <div class="row g-3 mb-4">
                    <div class="col-sm-6">
                        <label for="senha" class="form-label">Senha</label>
                        <input type="password" class="form-control" id="senha" name="senha" required minlength="6">
                        <div class="form-text">Mínimo 6 caracteres.</div>
                    </div>
                    <div class="col-sm-6">
                        <label for="confirmarSenha" class="form-label">Confirmar senha</label>
                        <input type="password" class="form-control" id="confirmarSenha" name="confirmarSenha" required minlength="6">
                    </div>
                </div>
                <button type="submit" class="btn btn-destaque btn-lg w-100">Criar minha conta</button>
            </form>

            <c:url var="urlLogin" value="/login"><c:param name="voltar" value="${param.voltar}"/></c:url>
            <p class="text-center mt-4 mb-0">Já tem conta? <a href="${urlLogin}" class="fw-semibold">Entrar</a></p>
        </div>
    </div>
</div>

<script>
    document.getElementById('formCadastro').addEventListener('submit', function (e) {
        var s = document.getElementById('senha'), c = document.getElementById('confirmarSenha');
        if (s.value !== c.value) {
            e.preventDefault();
            c.setCustomValidity('As senhas não conferem');
            c.reportValidity();
        }
    });
    document.getElementById('confirmarSenha').addEventListener('input', function () { this.setCustomValidity(''); });
</script>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
