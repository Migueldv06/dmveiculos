<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="titulo" value="${eu.admin ? 'Todos os veículos' : 'Meus veículos'}"/>
<c:set var="menu" value="veiculos"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container mt-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div>
            <h1 class="h3 page-title mb-0">${titulo}</h1>
            <p class="text-muted mb-0">${fn:length(veiculos)} anúncio(s). Anúncios pausados não aparecem no catálogo.</p>
        </div>
        <a href="${ctx}/locador/veiculos?acao=novo" class="btn btn-destaque"><i class="bi bi-plus-lg me-1"></i>Anunciar veículo</a>
    </div>

    <c:choose>
        <c:when test="${empty veiculos}">
            <div class="vazio">
                <i class="bi bi-car-front"></i>
                <p class="mt-2 mb-1 fw-semibold">Você ainda não anunciou nenhum veículo.</p>
                <a href="${ctx}/locador/veiculos?acao=novo">Anunciar o primeiro</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card-painel overflow-hidden">
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
                        <thead>
                        <tr>
                            <th>Veículo</th>
                            <c:if test="${eu.admin}"><th>Locador</th></c:if>
                            <th>Placa</th>
                            <th class="text-end">Diária</th>
                            <th class="text-center">Locações</th>
                            <th>Status</th>
                            <th class="text-end">Ações</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="v" items="${veiculos}">
                            <tr>
                                <td>
                                    <div class="d-flex align-items-center gap-2">
                                        <img src="${ctx}/imagem?id=${v.id}" class="thumb" alt="" onerror="this.onerror=null;this.src='${ctx}/img/sem-imagem.svg'">
                                        <div>
                                            <div class="fw-semibold"><c:out value="${v.nomeCompleto}"/></div>
                                            <div class="small text-muted">${v.ano} · ${v.categoria} · ${v.cambio}</div>
                                        </div>
                                    </div>
                                </td>
                                <c:if test="${eu.admin}"><td><c:out value="${v.locadorNome}"/></td></c:if>
                                <td><code><c:out value="${v.placa}"/></code></td>
                                <td class="text-end fw-semibold text-nowrap"><fmt:formatNumber value="${v.precoDiaria}" type="currency"/></td>
                                <td class="text-center">${v.totalLocacoes}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not v.ativo}"><span class="badge text-bg-secondary">Pausado</span></c:when>
                                        <c:when test="${not empty v.alugadoAte}"><span class="badge text-bg-warning">Alugado até ${v.alugadoAteFmt}</span></c:when>
                                        <c:otherwise><span class="badge text-bg-success">Disponível</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end text-nowrap">
                                    <a href="${ctx}/veiculo?id=${v.id}" class="btn btn-sm btn-outline-secondary" title="Ver anúncio"><i class="bi bi-eye"></i></a>
                                    <a href="${ctx}/locador/veiculos?acao=editar&id=${v.id}" class="btn btn-sm btn-outline-primary" title="Editar"><i class="bi bi-pencil"></i></a>
                                    <form method="post" action="${ctx}/locador/veiculos" class="d-inline">
                                        <input type="hidden" name="id" value="${v.id}">
                                        <c:choose>
                                            <c:when test="${v.ativo}">
                                                <button name="acao" value="desativar" class="btn btn-sm btn-outline-warning" title="Pausar anúncio"><i class="bi bi-pause-fill"></i></button>
                                            </c:when>
                                            <c:otherwise>
                                                <button name="acao" value="ativar" class="btn btn-sm btn-outline-success" title="Publicar anúncio"><i class="bi bi-play-fill"></i></button>
                                            </c:otherwise>
                                        </c:choose>
                                    </form>
                                    <form method="post" action="${ctx}/locador/veiculos" class="d-inline"
                                          onsubmit="return confirm('Excluir este veículo? As locações dele também serão apagadas.')">
                                        <input type="hidden" name="id" value="${v.id}">
                                        <button name="acao" value="excluir" class="btn btn-sm btn-outline-danger" title="Excluir"><i class="bi bi-trash"></i></button>
                                    </form>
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
