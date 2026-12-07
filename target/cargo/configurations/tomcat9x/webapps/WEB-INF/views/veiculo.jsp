<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="titulo" value="${veiculo.nomeCompleto}"/>
<c:set var="menu" value="catalogo"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>
<c:set var="v" value="${veiculo}"/>

<div class="container mt-4">
    <nav aria-label="breadcrumb">
        <ol class="breadcrumb small">
            <li class="breadcrumb-item"><a href="${ctx}/">Catálogo</a></li>
            <li class="breadcrumb-item"><a href="${ctx}/catalogo?categoria=${v.categoria}">${v.categoria}</a></li>
            <li class="breadcrumb-item active" aria-current="page"><c:out value="${v.nomeCompleto}"/></li>
        </ol>
    </nav>

    <c:if test="${not v.ativo}">
        <div class="alert alert-warning"><i class="bi bi-pause-circle me-1"></i>Este anúncio está pausado e não aparece no catálogo.</div>
    </c:if>

    <div class="row g-4">
        <div class="col-lg-8">
            <div class="foto-detalhe mb-3">
                <img src="${ctx}/imagem?id=${v.id}" alt="<c:out value='${v.nomeCompleto}'/>"
                     onerror="this.onerror=null;this.src='${ctx}/img/sem-imagem.svg'">
            </div>

            <div class="d-flex flex-wrap align-items-center gap-2 mb-1">
                <span class="badge text-bg-dark">${v.categoria}</span>
                <c:if test="${not empty v.alugadoAte}">
                    <span class="badge text-bg-warning">Alugado até ${v.alugadoAteFmt}</span>
                </c:if>
            </div>
            <h1 class="page-title h2 mb-1"><c:out value="${v.nomeCompleto}"/></h1>
            <p class="text-muted"><i class="bi bi-shop me-1"></i>Anunciado por <strong><c:out value="${v.locadorNome}"/></strong></p>

            <div class="row row-cols-2 row-cols-md-5 g-2 mb-4">
                <div class="col"><div class="spec-box"><i class="bi bi-calendar3"></i><div class="rotulo">Ano</div><div class="valor">${v.ano}</div></div></div>
                <div class="col"><div class="spec-box"><i class="bi bi-gear"></i><div class="rotulo">Câmbio</div><div class="valor">${v.cambio}</div></div></div>
                <div class="col"><div class="spec-box"><i class="bi bi-fuel-pump"></i><div class="rotulo">Combustível</div><div class="valor">${v.combustivel}</div></div></div>
                <div class="col"><div class="spec-box"><i class="bi bi-people"></i><div class="rotulo">Lugares</div><div class="valor">${v.lugares}</div></div></div>
                <div class="col"><div class="spec-box"><i class="bi bi-tag"></i><div class="rotulo">Categoria</div><div class="valor">${v.categoria}</div></div></div>
            </div>

            <c:if test="${not empty v.descricao}">
                <h5 class="fw-bold">Sobre o veículo</h5>
                <p style="white-space: pre-line"><c:out value="${v.descricao}"/></p>
            </c:if>

            <h5 class="fw-bold mt-4">Datas já reservadas</h5>
            <c:choose>
                <c:when test="${empty reservas}">
                    <p class="text-success"><i class="bi bi-check-circle me-1"></i>Nenhuma reserva futura — disponível em qualquer data.</p>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-wrap gap-2">
                        <c:forEach var="r" items="${reservas}">
                            <span class="badge rounded-pill text-bg-light border px-3 py-2">
                                <i class="bi bi-calendar-x text-danger me-1"></i>${r.dataInicioFmt} a ${r.dataFimFmt}
                            </span>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- ===================== CARD DE ALUGUEL ===================== -->
        <div class="col-lg-4">
            <div class="card card-aluguel">
                <div class="card-body p-4">
                    <div class="preco mb-3"><fmt:formatNumber value="${v.precoDiaria}" type="currency"/> <small>/dia</small></div>

                    <c:choose>
                        <c:when test="${empty eu}">
                            <c:url var="urlVoltar" value="/veiculo"><c:param name="id" value="${v.id}"/></c:url>
                            <c:set var="voltarRel" value="${fn:substringAfter(urlVoltar, ctx)}"/>
                            <p class="text-muted small">Para alugar este carro, entre na sua conta ou crie uma em menos de um minuto.</p>
                            <c:url var="urlLogin" value="/login"><c:param name="voltar" value="${voltarRel}"/></c:url>
                            <c:url var="urlCadastro" value="/cadastro"><c:param name="voltar" value="${voltarRel}"/></c:url>
                            <a href="${urlLogin}" class="btn btn-primary w-100 mb-2">Entrar para alugar</a>
                            <a href="${urlCadastro}" class="btn btn-outline-primary w-100">Criar conta grátis</a>
                        </c:when>

                        <c:when test="${eu.cliente and v.ativo}">
                            <form method="post" action="${ctx}/alugar" id="formAluguel">
                                <input type="hidden" name="veiculoId" value="${v.id}">
                                <div class="row g-2 mb-3">
                                    <div class="col-6">
                                        <label class="form-label small" for="ini">Retirada</label>
                                        <input type="date" class="form-control" id="ini" name="dataInicio" min="${hoje}" required
                                               value="${fn:escapeXml(param.dataInicio)}">
                                    </div>
                                    <div class="col-6">
                                        <label class="form-label small" for="fim">Devolução</label>
                                        <input type="date" class="form-control" id="fim" name="dataFim" min="${hoje}" required
                                               value="${fn:escapeXml(param.dataFim)}">
                                    </div>
                                </div>
                                <div class="resumo-valor p-3 mb-3 small">
                                    <div class="d-flex justify-content-between">
                                        <span><fmt:formatNumber value="${v.precoDiaria}" type="currency"/> × <span id="qtdDiarias">0</span> diária(s)</span>
                                    </div>
                                    <hr class="my-2">
                                    <div class="d-flex justify-content-between fw-bold fs-6">
                                        <span>Total</span><span id="valorTotal">—</span>
                                    </div>
                                </div>
                                <button class="btn btn-destaque w-100 btn-lg" type="submit"><i class="bi bi-key me-2"></i>Alugar agora</button>
                                <p class="small text-muted mt-2 mb-0 text-center">Você pode cancelar até a véspera da retirada.</p>
                            </form>
                            <script>
                                (function () {
                                    var diaria = ${v.precoDiaria};
                                    var ini = document.getElementById('ini'), fim = document.getElementById('fim');
                                    var fmt = new Intl.NumberFormat('pt-BR', {style: 'currency', currency: 'BRL'});
                                    function calcular() {
                                        if (ini.value) fim.min = ini.value;
                                        if (!ini.value || !fim.value || fim.value < ini.value) {
                                            document.getElementById('qtdDiarias').textContent = '0';
                                            document.getElementById('valorTotal').textContent = '—';
                                            return;
                                        }
                                        var dias = Math.round((new Date(fim.value) - new Date(ini.value)) / 86400000);
                                        dias = Math.max(1, dias);
                                        document.getElementById('qtdDiarias').textContent = dias;
                                        document.getElementById('valorTotal').textContent = fmt.format(dias * diaria);
                                    }
                                    ini.addEventListener('change', calcular);
                                    fim.addEventListener('change', calcular);
                                    calcular();
                                })();
                            </script>
                        </c:when>

                        <c:when test="${eu.cliente}">
                            <p class="text-muted mb-0">Este anúncio não está disponível para locação no momento.</p>
                        </c:when>

                        <c:otherwise>
                            <div class="alert alert-info small mb-3">
                                Você está logado como <strong>${eu.perfil.descricao}</strong>. Somente clientes podem alugar veículos.
                            </div>
                            <c:if test="${eu.admin or eu.id == v.locadorId}">
                                <a href="${ctx}/locador/veiculos?acao=editar&id=${v.id}" class="btn btn-outline-primary w-100">
                                    <i class="bi bi-pencil me-1"></i>Editar anúncio
                                </a>
                            </c:if>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
