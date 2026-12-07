<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="titulo" value="Painel do administrador"/>
<c:set var="menu" value="admin"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container mt-4">
    <h1 class="h3 page-title mb-0">Olá, <c:out value="${eu.primeiroNome}"/>!</h1>
    <p class="text-muted">Visão geral da locadora.</p>

    <div class="row row-cols-2 row-cols-lg-4 g-3 mb-4">
        <div class="col">
            <div class="stat">
                <div class="icone bg-primary-subtle text-primary mb-2"><i class="bi bi-people"></i></div>
                <div class="numero">${porPerfil['CLIENTE']}</div>
                <div class="rotulo">Clientes</div>
            </div>
        </div>
        <div class="col">
            <div class="stat">
                <div class="icone bg-warning-subtle text-warning-emphasis mb-2"><i class="bi bi-shop"></i></div>
                <div class="numero">${porPerfil['LOCADOR']}</div>
                <div class="rotulo">Locadores</div>
            </div>
        </div>
        <div class="col">
            <div class="stat">
                <div class="icone bg-info-subtle text-info-emphasis mb-2"><i class="bi bi-car-front"></i></div>
                <div class="numero">${totalVeiculos}</div>
                <div class="rotulo">Veículos anunciados</div>
            </div>
        </div>
        <div class="col">
            <div class="stat">
                <div class="icone bg-success-subtle text-success mb-2"><i class="bi bi-cash-coin"></i></div>
                <div class="numero"><fmt:formatNumber value="${faturamento}" type="currency" maxFractionDigits="0"/></div>
                <div class="rotulo">Faturamento (${totalLocacoes} locações)</div>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <div class="col-lg-4">
            <div class="card-painel p-4 h-100">
                <h6 class="fw-bold mb-3">Ações rápidas</h6>
                <div class="d-grid gap-2">
                    <a href="${ctx}/admin/usuarios?acao=novo&perfil=LOCADOR" class="btn btn-destaque"><i class="bi bi-person-plus me-1"></i>Cadastrar locador</a>
                    <a href="${ctx}/admin/usuarios?acao=novo&perfil=CLIENTE" class="btn btn-outline-primary"><i class="bi bi-person-plus me-1"></i>Cadastrar cliente</a>
                    <a href="${ctx}/admin/usuarios" class="btn btn-outline-primary"><i class="bi bi-people me-1"></i>Gerenciar usuários</a>
                    <a href="${ctx}/locador/veiculos" class="btn btn-outline-primary"><i class="bi bi-car-front me-1"></i>Gerenciar veículos</a>
                    <a href="${ctx}/locacoes" class="btn btn-outline-primary"><i class="bi bi-calendar-check me-1"></i>Ver locações</a>
                </div>
            </div>
        </div>
        <div class="col-lg-8">
            <div class="card-painel h-100 overflow-hidden">
                <div class="p-4 pb-2 d-flex justify-content-between">
                    <h6 class="fw-bold mb-0">Últimas locações</h6>
                    <a href="${ctx}/locacoes" class="small">Ver todas</a>
                </div>
                <c:choose>
                    <c:when test="${empty ultimasLocacoes}">
                        <p class="text-muted px-4">Nenhuma locação ainda.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead><tr><th>Veículo</th><th>Cliente</th><th>Período</th><th class="text-end">Valor</th><th>Status</th></tr></thead>
                                <tbody>
                                <c:forEach var="l" items="${ultimasLocacoes}">
                                    <tr>
                                        <td class="fw-semibold"><c:out value="${l.veiculoNome}"/></td>
                                        <td><c:out value="${l.clienteNome}"/></td>
                                        <td class="text-nowrap small">${l.dataInicioFmt} → ${l.dataFimFmt}</td>
                                        <td class="text-end text-nowrap"><fmt:formatNumber value="${l.valorTotal}" type="currency"/></td>
                                        <td><span class="badge text-bg-${l.status.cor}">${l.status.descricao}</span></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
