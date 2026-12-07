<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:choose>
    <c:when test="${eu.admin}"><c:set var="titulo" value="Todas as locações"/></c:when>
    <c:when test="${eu.locador}"><c:set var="titulo" value="Locações recebidas"/></c:when>
    <c:otherwise><c:set var="titulo" value="Minhas locações"/></c:otherwise>
</c:choose>
<c:set var="menu" value="locacoes"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container mt-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div>
            <h1 class="h3 page-title mb-0">${titulo}</h1>
            <p class="text-muted mb-0">
                <c:choose>
                    <c:when test="${eu.cliente}">Acompanhe suas reservas. Você pode cancelar até a véspera da retirada.</c:when>
                    <c:when test="${eu.locador}">Reservas feitas pelos clientes nos seus veículos.</c:when>
                    <c:otherwise>Visão geral de todas as reservas do sistema.</c:otherwise>
                </c:choose>
            </p>
        </div>
        <c:if test="${eu.cliente}">
            <a href="${ctx}/" class="btn btn-destaque"><i class="bi bi-plus-lg me-1"></i>Nova locação</a>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty locacoes}">
            <div class="vazio">
                <i class="bi bi-calendar2-x"></i>
                <p class="mt-2 mb-1 fw-semibold">Nenhuma locação por aqui ainda.</p>
                <c:if test="${eu.cliente}"><a href="${ctx}/">Escolha um carro no catálogo</a></c:if>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card-painel overflow-hidden">
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
                        <thead>
                        <tr>
                            <th>#</th>
                            <th>Veículo</th>
                            <c:if test="${not eu.cliente}"><th>Cliente</th></c:if>
                            <c:if test="${not eu.locador}"><th>Locador</th></c:if>
                            <th>Período</th>
                            <th class="text-end">Valor</th>
                            <th>Status</th>
                            <th class="text-end">Ações</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="l" items="${locacoes}">
                            <tr>
                                <td class="text-muted">${l.id}</td>
                                <td>
                                    <a href="${ctx}/veiculo?id=${l.veiculoId}" class="d-flex align-items-center gap-2 text-decoration-none text-reset">
                                        <img src="${ctx}/imagem?id=${l.veiculoId}" class="thumb" alt="" onerror="this.onerror=null;this.src='${ctx}/img/sem-imagem.svg'">
                                        <span class="fw-semibold"><c:out value="${l.veiculoNome}"/></span>
                                    </a>
                                </td>
                                <c:if test="${not eu.cliente}">
                                    <td>
                                        <div class="fw-semibold"><c:out value="${l.clienteNome}"/></div>
                                        <div class="small text-muted"><c:out value="${l.clienteEmail}"/> <c:if test="${not empty l.clienteTelefone}">· <c:out value="${l.clienteTelefone}"/></c:if></div>
                                    </td>
                                </c:if>
                                <c:if test="${not eu.locador}"><td><c:out value="${l.locadorNome}"/></td></c:if>
                                <td class="text-nowrap">
                                    ${l.dataInicioFmt} → ${l.dataFimFmt}
                                    <div class="small text-muted">${l.diarias} diária(s)</div>
                                </td>
                                <td class="text-end fw-semibold text-nowrap"><fmt:formatNumber value="${l.valorTotal}" type="currency"/></td>
                                <td><span class="badge text-bg-${l.status.cor}">${l.status.descricao}</span></td>
                                <td class="text-end text-nowrap">
                                    <c:if test="${l.confirmada and (eu.admin or eu.locador)}">
                                        <form method="post" action="${ctx}/locacoes" class="d-inline">
                                            <input type="hidden" name="id" value="${l.id}">
                                            <button name="acao" value="finalizar" class="btn btn-sm btn-outline-success" title="Marcar como devolvido">
                                                <i class="bi bi-check2-circle"></i> Finalizar
                                            </button>
                                        </form>
                                    </c:if>
                                    <c:if test="${l.confirmada and (not eu.cliente or l.cancelavelPeloCliente)}">
                                        <form method="post" action="${ctx}/locacoes" class="d-inline"
                                              onsubmit="return confirm('Cancelar a locação #${l.id}?')">
                                            <input type="hidden" name="id" value="${l.id}">
                                            <button name="acao" value="cancelar" class="btn btn-sm btn-outline-danger">
                                                <i class="bi bi-x-circle"></i> Cancelar
                                            </button>
                                        </form>
                                    </c:if>
                                    <c:if test="${eu.admin}">
                                        <form method="post" action="${ctx}/locacoes" class="d-inline"
                                              onsubmit="return confirm('Excluir definitivamente a locação #${l.id}?')">
                                            <input type="hidden" name="id" value="${l.id}">
                                            <button name="acao" value="excluir" class="btn btn-sm btn-outline-secondary" title="Excluir">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
