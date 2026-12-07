<%@ include file="/WEB-INF/views/_base.jspf" %>
<c:set var="v" value="${veiculo}"/>
<c:set var="novo" value="${v.id == 0}"/>
<c:set var="titulo" value="${novo ? 'Anunciar veículo' : 'Editar veículo'}"/>
<c:set var="menu" value="veiculos"/>
<%@ include file="/WEB-INF/views/_topo.jspf" %>

<div class="container mt-4" style="max-width: 980px">
    <a href="${ctx}/locador/veiculos" class="small text-decoration-none"><i class="bi bi-arrow-left"></i> Voltar</a>
    <h1 class="h3 page-title mt-2 mb-3">${titulo}</h1>

    <c:if test="${not empty erro}">
        <div class="alert alert-danger"><i class="bi bi-exclamation-triangle me-1"></i><c:out value="${erro}"/></div>
    </c:if>

    <%-- "acao" e "id" vão na URL para não se perderem caso a foto seja grande demais --%>
    <form method="post" action="${ctx}/locador/veiculos?acao=salvar&id=${v.id}" enctype="multipart/form-data" id="formVeiculo">
        <div class="row g-4">
            <div class="col-lg-7">
                <div class="card-painel p-4">
                    <h6 class="fw-bold mb-3">Dados do veículo</h6>

                    <c:if test="${eu.admin}">
                        <div class="mb-3">
                            <label for="locadorId" class="form-label">Locador (dono do anúncio)</label>
                            <select id="locadorId" name="locadorId" class="form-select" required>
                                <option value="">Selecione...</option>
                                <c:forEach var="lo" items="${locadores}">
                                    <option value="${lo.id}" ${lo.id == v.locadorId ? 'selected' : ''}><c:out value="${lo.nome}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </c:if>

                    <div class="row g-3">
                        <div class="col-md-5">
                            <label for="marca" class="form-label">Marca</label>
                            <input type="text" id="marca" name="marca" class="form-control" required maxlength="50" placeholder="Ex.: Toyota"
                                   value="${fn:escapeXml(v.marca)}">
                        </div>
                        <div class="col-md-7">
                            <label for="modelo" class="form-label">Modelo / versão</label>
                            <input type="text" id="modelo" name="modelo" class="form-control" required maxlength="100" placeholder="Ex.: Corolla XEi 2.0"
                                   value="${fn:escapeXml(v.modelo)}">
                        </div>
                        <div class="col-6 col-md-3">
                            <label for="ano" class="form-label">Ano</label>
                            <input type="number" id="ano" name="ano" class="form-control" required min="1950" max="${anoMax}"
                                   value="${v.ano == 0 ? '' : v.ano}">
                        </div>
                        <div class="col-6 col-md-4">
                            <label for="categoria" class="form-label">Categoria</label>
                            <select id="categoria" name="categoria" class="form-select" required>
                                <option value="">Selecione...</option>
                                <c:forEach var="o" items="${categorias}"><option ${v.categoria == o ? 'selected' : ''}>${o}</option></c:forEach>
                            </select>
                        </div>
                        <div class="col-6 col-md-5">
                            <label for="placa" class="form-label">Placa</label>
                            <input type="text" id="placa" name="placa" class="form-control text-uppercase" maxlength="10" placeholder="ABC1D23"
                                   value="${fn:escapeXml(v.placa)}">
                        </div>
                        <div class="col-6 col-md-4">
                            <label for="cambio" class="form-label">Câmbio</label>
                            <select id="cambio" name="cambio" class="form-select" required>
                                <option value="">Selecione...</option>
                                <c:forEach var="o" items="${cambios}"><option ${v.cambio == o ? 'selected' : ''}>${o}</option></c:forEach>
                            </select>
                        </div>
                        <div class="col-6 col-md-4">
                            <label for="combustivel" class="form-label">Combustível</label>
                            <select id="combustivel" name="combustivel" class="form-select" required>
                                <option value="">Selecione...</option>
                                <c:forEach var="o" items="${combustiveis}"><option ${v.combustivel == o ? 'selected' : ''}>${o}</option></c:forEach>
                            </select>
                        </div>
                        <div class="col-6 col-md-4">
                            <label for="lugares" class="form-label">Lugares</label>
                            <input type="number" id="lugares" name="lugares" class="form-control" required min="1" max="20" value="${v.lugares}">
                        </div>
                        <div class="col-md-6">
                            <label for="precoDiaria" class="form-label">Valor da diária (R$)</label>
                            <div class="input-group">
                                <span class="input-group-text">R$</span>
                                <input type="number" id="precoDiaria" name="precoDiaria" class="form-control" required min="1" step="0.01"
                                       value="${v.precoDiaria}">
                            </div>
                        </div>
                        <div class="col-12">
                            <label for="descricao" class="form-label">Descrição</label>
                            <textarea id="descricao" name="descricao" class="form-control" rows="4" maxlength="2000"
                                      placeholder="Itens, conservação, observações..."><c:out value="${v.descricao}"/></textarea>
                        </div>
                        <div class="col-12">
                            <div class="form-check form-switch">
                                <input class="form-check-input" type="checkbox" role="switch" id="ativo" name="ativo" ${v.ativo ? 'checked' : ''}>
                                <label class="form-check-label" for="ativo">Anúncio publicado (aparece no catálogo)</label>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="card-painel p-4">
                    <h6 class="fw-bold mb-3">Foto do veículo</h6>
                    <c:choose>
                        <c:when test="${novo}"><c:set var="srcFoto" value="${ctx}/img/sem-imagem.svg"/></c:when>
                        <c:otherwise><c:set var="srcFoto" value="${ctx}/imagem?id=${v.id}"/></c:otherwise>
                    </c:choose>
                    <div class="foto-detalhe mb-3">
                        <img id="preview" alt="Pré-visualização" src="${srcFoto}"
                             onerror="this.onerror=null;this.src='${ctx}/img/sem-imagem.svg'">
                    </div>

                    <label for="foto" class="form-label">Enviar foto do computador</label>
                    <input type="file" id="foto" name="foto" class="form-control" accept="image/*">
                    <div class="form-text mb-3">JPG, PNG ou WEBP de até 5 MB. Substitui a foto atual.</div>

                    <label for="imagemUrl" class="form-label">ou link de uma imagem da internet</label>
                    <input type="text" id="imagemUrl" name="imagemUrl" class="form-control" maxlength="500" placeholder="https://..."
                           value="${fn:escapeXml(v.imagemUrl)}">
                    <div class="form-text">Usado quando não há foto enviada.</div>
                </div>

                <div class="d-grid gap-2 mt-3">
                    <button type="submit" class="btn btn-destaque btn-lg"><i class="bi bi-check-lg me-1"></i>${novo ? 'Publicar anúncio' : 'Salvar alterações'}</button>
                    <a href="${ctx}/locador/veiculos" class="btn btn-outline-secondary">Cancelar</a>
                </div>
            </div>
        </div>
    </form>

    <c:if test="${not novo and v.temImagemUpload}">
        <form method="post" action="${ctx}/locador/veiculos" class="mt-2 text-lg-end"
              onsubmit="return confirm('Remover a foto enviada?')">
            <input type="hidden" name="id" value="${v.id}">
            <button name="acao" value="removerImagem" class="btn btn-link btn-sm text-danger"><i class="bi bi-image me-1"></i>Remover foto enviada</button>
        </form>
    </c:if>
</div>

<script>
    var foto = document.getElementById('foto'), preview = document.getElementById('preview');
    foto.addEventListener('change', function () {
        var arq = foto.files[0];
        if (!arq) return;
        if (arq.size > 5 * 1024 * 1024) {
            alert('A foto deve ter no máximo 5 MB.');
            foto.value = '';
            return;
        }
        preview.src = URL.createObjectURL(arq);
    });
    document.getElementById('imagemUrl').addEventListener('change', function () {
        if (!foto.files.length && /^https?:\/\//.test(this.value)) preview.src = this.value;
    });
</script>

<%@ include file="/WEB-INF/views/_rodape.jspf" %>
