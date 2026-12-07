<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="titulo" value="Alugue seu carro"/>
<c:set var="menu" value="catalogo"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<form method="get" action="${ctx}/catalogo" id="formFiltro">

<section class="hero">
    <div class="container">
        <h1 class="display-6 mb-2">Encontre o carro ideal para a sua viagem</h1>
        <p class="mb-0">Compare modelos, preços e datas disponíveis. Sem precisar de login para consultar.</p>
    </div>
</section>

<div class="container">
    <div class="card busca-principal p-3 p-md-4">
        <div class="row g-3 align-items-end">
            <div class="col-lg-5">
                <label for="q" class="form-label">Marca ou modelo</label>
                <div class="input-group">
                    <span class="input-group-text bg-white"><i class="bi bi-search"></i></span>
                    <input type="text" id="q" name="q" class="form-control" placeholder="Ex.: Corolla, Jeep, Onix..."
                           value="${fn:escapeXml(param.q)}">
                </div>
            </div>
            <div class="col-6 col-lg-2">
                <label for="dataInicio" class="form-label">Retirada</label>
                <input type="date" id="dataInicio" name="dataInicio" class="form-control" min="${hoje}" value="${fn:escapeXml(param.dataInicio)}">
            </div>
            <div class="col-6 col-lg-2">
                <label for="dataFim" class="form-label">Devolução</label>
                <input type="date" id="dataFim" name="dataFim" class="form-control" min="${hoje}" value="${fn:escapeXml(param.dataFim)}">
            </div>
            <div class="col-lg-3 d-grid">
                <button class="btn btn-destaque btn-lg" type="submit"><i class="bi bi-search me-2"></i>Buscar</button>
            </div>
        </div>
        <c:if test="${not empty avisoDatas}">
            <div class="text-danger small mt-2"><i class="bi bi-exclamation-circle me-1"></i>${avisoDatas}</div>
        </c:if>
        <c:if test="${not empty param.dataInicio and not empty param.dataFim and empty avisoDatas}">
            <div class="text-success small mt-2"><i class="bi bi-check-circle me-1"></i>Mostrando apenas carros livres no período escolhido.</div>
        </c:if>
    </div>
</div>

<div class="container mt-4">
    <div class="row g-4">

        <!-- ===================== FILTROS ===================== -->
        <aside class="col-lg-3">
            <div class="filtros p-3">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <strong><i class="bi bi-sliders me-1"></i>Filtros</strong>
                    <a href="${ctx}/" class="small">Limpar</a>
                </div>

                <h6>Categoria</h6>
                <div class="chip-check mb-3">
                    <input type="radio" name="categoria" id="cat_todas" value="" ${empty param.categoria ? 'checked' : ''}>
                    <label for="cat_todas">Todas</label>
                    <c:forEach var="cat" items="${categorias}">
                        <input type="radio" name="categoria" id="cat_${cat}" value="${cat}" ${param.categoria == cat ? 'checked' : ''}>
                        <label for="cat_${cat}">${cat}</label>
                    </c:forEach>
                </div>

                <h6>Câmbio</h6>
                <div class="chip-check mb-3">
                    <input type="radio" name="cambio" id="cam_todos" value="" ${empty param.cambio ? 'checked' : ''}>
                    <label for="cam_todos">Todos</label>
                    <c:forEach var="cam" items="${cambios}" varStatus="s">
                        <input type="radio" name="cambio" id="cam_${s.index}" value="${cam}" ${param.cambio == cam ? 'checked' : ''}>
                        <label for="cam_${s.index}">${cam}</label>
                    </c:forEach>
                </div>

                <h6><label for="combustivel">Combustível</label></h6>
                <select name="combustivel" id="combustivel" class="form-select form-select-sm mb-3">
                    <option value="">Qualquer</option>
                    <c:forEach var="comb" items="${combustiveis}">
                        <option value="${comb}" ${param.combustivel == comb ? 'selected' : ''}>${comb}</option>
                    </c:forEach>
                </select>

                <h6>Diária (R$)</h6>
                <div class="row g-2 mb-3">
                    <div class="col"><input type="number" min="0" step="10" name="precoMin" class="form-control form-control-sm" placeholder="Mín." value="${fn:escapeXml(param.precoMin)}" aria-label="Preço mínimo"></div>
                    <div class="col"><input type="number" min="0" step="10" name="precoMax" class="form-control form-control-sm" placeholder="Máx." value="${fn:escapeXml(param.precoMax)}" aria-label="Preço máximo"></div>
                </div>

                <h6><label for="lugares">Lugares</label></h6>
                <select name="lugares" id="lugares" class="form-select form-select-sm mb-3">
                    <option value="">Qualquer</option>
                    <option value="4" ${param.lugares == '4' ? 'selected' : ''}>4 ou mais</option>
                    <option value="5" ${param.lugares == '5' ? 'selected' : ''}>5 ou mais</option>
                    <option value="7" ${param.lugares == '7' ? 'selected' : ''}>7 ou mais</option>
                </select>

                <button class="btn btn-primary w-100" type="submit">Aplicar filtros</button>
            </div>
        </aside>

        <!-- ===================== RESULTADOS ===================== -->
        <section class="col-lg-9">
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                    <strong>${fn:length(veiculos)}</strong> veículo${fn:length(veiculos) == 1 ? '' : 's'} encontrado${fn:length(veiculos) == 1 ? '' : 's'}
                </div>
                <div class="d-flex align-items-center gap-2">
                    <label for="ordem" class="small text-muted text-nowrap">Ordenar por</label>
                    <select name="ordem" id="ordem" class="form-select form-select-sm" onchange="this.form.submit()">
                        <option value="">Mais recentes</option>
                        <option value="preco_asc"  ${param.ordem == 'preco_asc'  ? 'selected' : ''}>Menor preço</option>
                        <option value="preco_desc" ${param.ordem == 'preco_desc' ? 'selected' : ''}>Maior preço</option>
                        <option value="ano_desc"   ${param.ordem == 'ano_desc'   ? 'selected' : ''}>Mais novos</option>
                    </select>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty veiculos}">
                    <div class="vazio">
                        <i class="bi bi-car-front"></i>
                        <p class="mt-2 mb-1 fw-semibold">Nenhum veículo encontrado com esses filtros.</p>
                        <a href="${ctx}/">Ver todos os veículos</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="row row-cols-1 row-cols-md-2 row-cols-xl-3 g-4">
                        <c:forEach var="v" items="${veiculos}">
                            <c:url var="linkVeiculo" value="/veiculo">
                                <c:param name="id" value="${v.id}"/>
                                <c:if test="${not empty param.dataInicio}"><c:param name="dataInicio" value="${param.dataInicio}"/></c:if>
                                <c:if test="${not empty param.dataFim}"><c:param name="dataFim" value="${param.dataFim}"/></c:if>
                            </c:url>
                            <div class="col">
                                <div class="card-veiculo h-100 d-flex flex-column">
                                    <a href="${linkVeiculo}" class="foto d-block">
                                        <img src="${ctx}/imagem?id=${v.id}" alt="<c:out value='${v.nomeCompleto}'/>" loading="lazy"
                                             onerror="this.onerror=null;this.src='${ctx}/img/sem-imagem.svg'">
                                        <span class="badge bg-dark bg-opacity-75">${v.categoria}</span>
                                        <c:if test="${not empty v.alugadoAte}">
                                            <span class="badge bg-warning text-dark alugado">Alugado até ${v.alugadoAteFmt}</span>
                                        </c:if>
                                    </a>
                                    <div class="p-3 d-flex flex-column flex-grow-1">
                                        <div class="titulo"><c:out value="${v.nomeCompleto}"/></div>
                                        <div class="specs mb-3">
                                            <span class="me-2 text-nowrap"><i class="bi bi-calendar3"></i> ${v.ano}</span>
                                            <span class="me-2 text-nowrap"><i class="bi bi-gear"></i> ${v.cambio}</span>
                                            <span class="me-2 text-nowrap"><i class="bi bi-fuel-pump"></i> ${v.combustivel}</span>
                                            <span class="text-nowrap"><i class="bi bi-people"></i> ${v.lugares}</span>
                                        </div>
                                        <div class="mt-auto d-flex flex-wrap gap-2 justify-content-between align-items-center">
                                            <div class="preco"><fmt:formatNumber value="${v.precoDiaria}" type="currency"/> <small>/dia</small></div>
                                            <a href="${linkVeiculo}" class="btn btn-primary btn-sm">Ver e alugar</a>
                                        </div>
                                        <div class="small text-muted mt-2"><i class="bi bi-shop me-1"></i><c:out value="${v.locadorNome}"/></div>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</div>
</form>

<script>
    // A devolução não pode ser antes da retirada
    document.getElementById('dataInicio').addEventListener('change', function () {
        var fim = document.getElementById('dataFim');
        fim.min = this.value;
        if (fim.value && fim.value < this.value) fim.value = this.value;
    });
    // Os chips de filtro aplicam na hora
    document.querySelectorAll('.chip-check input').forEach(function (el) {
        el.addEventListener('change', function () { document.getElementById('formFiltro').submit(); });
    });
</script>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
