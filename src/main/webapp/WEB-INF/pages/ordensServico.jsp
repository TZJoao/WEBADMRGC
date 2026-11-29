<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<fmt:setLocale value="pt_BR" />
<jsp:include page="page-base-top.jsp" />

<body>
<aside>
    <div class="menu-header">Menu</div>
    <nav>
        <ul id="menu-list">
            <div class="menu-indicator" id="indicator"></div>
            <li><a href="${pageContext.request.contextPath}/index.jsp">Login</a></li>
            <li><a href="${pageContext.request.contextPath}/ListClientesServlet">Clientes</a></li>
            <li><a href="${pageContext.request.contextPath}/OrdemServicoServlet" class="active">Ordem Serviços</a></li>
            <li><a href="${pageContext.request.contextPath}/ServicosServlet">Tabela Serviços</a></li>
            <li><a href="#">Usuários</a></li>
            <li><a href="#" class="disabled-option">Configurações (Bloqueado)</a></li>
            <li>
                <form action="${pageContext.request.contextPath}/LogoutServlet" method="POST" style="margin:0">
                    <button type="submit" class="logout-btn">Sair</button>
                </form>
            </li>
        </ul>
    </nav>
</aside>

<main>
    <header><h1>RegisChaves Luthier - Administração</h1></header>
    <div class="content-container" style="background:#202124;color:white">
        <div class="card" style="background:#141414;color:white;max-width:1200px;width:100%">
            <h2 style="color:white">Ordem de Serviços</h2>

            <c:if test="${param.incluido eq '1'}">
                <p style="color:#4ade80;margin:18px 0">Ordem cadastrada com sucesso!</p>
            </c:if>

            <c:if test="${param.alterado eq '1'}">
                <p style="color:#4ade80;margin:18px 0">Ordem alterada com sucesso!</p>
            </c:if>
            <c:if test="${param.excluido eq '1'}">
                <p style="color:#4ade80;margin:18px 0">Ordem excluída com sucesso!</p>
            </c:if>

            <h3 style="margin:22px 0 12px">Ordens cadastradas</h3>
            <c:if test="${empty ordens}">
                <p style="padding:14px;color:#cbd5e1">Nenhuma ordem cadastrada.</p>
            </c:if>

            <c:forEach var="ordem" items="${ordens}">
                <section style="margin:16px 0;padding:18px;border:1px solid #444;border-radius:8px">
                    <div style="display:flex;flex-wrap:wrap;justify-content:space-between;gap:12px;margin-bottom:12px">
                        <strong>OS Nº <c:out value="${ordem.id}" /> — <c:out value="${ordem.cliente}" /></strong>
                        <span><c:out value="${ordem.situacao}" /> · <c:out value="${ordem.data}" /></span>
                    </div>
                    <p style="margin:6px 0">Instrumento: <c:out value="${ordem.instrumento}" />
                       | Marca: <c:out value="${ordem.marca}" /> | Modelo: <c:out value="${ordem.modelo}" /></p>
                    <p style="margin:8px 0">Necessidades: <c:out value="${ordem.descricaoNecessidades}" /></p>
                    <div style="overflow-x:auto">
                        <table style="width:100%;border-collapse:collapse;color:white;margin-top:12px">
                            <thead><tr style="border-bottom:1px solid #666">
                                <th style="padding:8px;text-align:left">Item</th>
                                <th style="padding:8px;text-align:left">Descrição da execução</th>
                                <th style="padding:8px;text-align:right">Valor</th>
                            </tr></thead>
                            <tbody>
                            <c:forEach var="item" items="${ordem.itens}">
                                <tr style="border-bottom:1px solid #333">
                                    <td style="padding:8px"><c:out value="${item.numero}" /></td>
                                    <td style="padding:8px"><c:out value="${item.descricao}" /></td>
                                    <td style="padding:8px;text-align:right">R$ <fmt:formatNumber value="${item.valor}" minFractionDigits="2" maxFractionDigits="2" /></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div style="text-align:right;padding-top:12px;line-height:1.9">
                        <div>Subtotal: R$ <fmt:formatNumber value="${ordem.subtotal}" minFractionDigits="2" maxFractionDigits="2" /></div>
                        <div>Desconto: R$ <fmt:formatNumber value="${ordem.desconto}" minFractionDigits="2" maxFractionDigits="2" /></div>
                        <strong>Total: R$ <fmt:formatNumber value="${ordem.total}" minFractionDigits="2" maxFractionDigits="2" /></strong>
                    </div>
                    <div style="display:flex;align-items:center;gap:18px;flex-wrap:wrap;margin-top:12px">
                        <a href="${pageContext.request.contextPath}/OrdemServicoServlet?editar=${ordem.id}#form-ordem"
                           style="color:#c084fc;text-decoration:underline">Alt</a>
                        <form action="${pageContext.request.contextPath}/OrdemServicoServlet" method="POST"
                              onsubmit="return confirm('Excluir a OS nº ${ordem.id} e todos os seus itens?');"
                              style="display:inline;margin:0;padding:0">
                            <input type="hidden" name="acao" value="excluir">
                            <input type="hidden" name="id_ordem" value="${ordem.id}">
                            <button type="submit" style="background:none!important;border:0!important;padding:0!important;
                                    width:auto!important;height:auto!important;min-width:0!important;
                                    color:#fca5a5;text-decoration:underline;cursor:pointer;font:inherit">Del</button>
                        </form>
                    </div>
                    <p style="margin-top:10px">Prazo estimado: <c:out value="${ordem.prazoEstimado}" /> | Garantia: <c:out value="${ordem.garantia}" /></p>
                    <c:if test="${not empty ordem.dataEntrega}">
                        <p style="margin-top:6px">Data de entrega: <fmt:formatDate value="${ordem.dataEntrega}" pattern="dd/MM/yyyy" /></p>
                    </c:if>
                </section>
            </c:forEach>

            <details id="form-ordem" style="margin-top:28px">
                <summary class="btn btn-primary" style="display:inline-block;cursor:pointer">
                    <c:choose><c:when test="${not empty editar}">Alterar Ordem Nº <c:out value="${editar.id}" /></c:when>
                    <c:otherwise>Cadastrar Ordem</c:otherwise></c:choose>
                </summary>
                <c:if test="${not empty editar}">
                    <p style="margin-top:14px;color:#fbbf24">Editando a OS Nº <c:out value="${editar.id}" />.
                       <a href="${pageContext.request.contextPath}/OrdemServicoServlet" style="color:#93c5fd">Cancelar edição</a></p>
                </c:if>
                <form action="${pageContext.request.contextPath}/OrdemServicoServlet" method="POST"
                      accept-charset="UTF-8" style="margin-top:25px">
                    <input type="hidden" name="acao" value="${empty editar ? 'incluir' : 'alterar'}">
                    <c:if test="${not empty editar}">
                        <input type="hidden" name="id_ordem" value="${editar.id}">
                    </c:if>
                    <h3 style="margin:16px 0">1. Cadastro do instrumento</h3>
                    <div class="form-group">
                        <label style="color:white" for="id_cliente">Cliente / Proprietário *</label>
                        <select id="id_cliente" name="id_cliente" required data-selected="${editar.idCliente}"
                                style="width:100%;padding:10px">
                            <option value="">Selecione um cliente</option>
                            <c:forEach var="cliente" items="${clientes}">
                                <option value="${cliente.id}"><c:out value="${cliente.nome}" /></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label style="color:white" for="instrumento">Instrumento *</label>
                        <input id="instrumento" name="instrumento" maxlength="100" placeholder="Violão, guitarra, baixo..."
                               value="${fn:escapeXml(editar.instrumento)}" required>
                    </div>
                    <div class="form-group">
                        <label style="color:white" for="marca">Marca</label>
                        <input id="marca" name="marca" maxlength="100" value="${fn:escapeXml(editar.marca)}">
                    </div>
                    <div class="form-group">
                        <label style="color:white" for="modelo">Modelo</label>
                        <input id="modelo" name="modelo" maxlength="100" value="${fn:escapeXml(editar.modelo)}">
                    </div>

                    <h3 style="margin:20px 0 12px">2. Descrição das necessidades do serviço</h3>
                    <div class="form-group">
                        <label style="color:white" for="descricao_necessidades">Qual é o problema do instrumento?</label>
                        <textarea id="descricao_necessidades" name="descricao_necessidades"
                                  maxlength="500" rows="4" style="width:100%;padding:12px"><c:out value="${editar.descricaoNecessidades}" /></textarea>
                    </div>

                    <h3 style="margin:20px 0 12px">3. Detalhamento da execução (até 9 serviços)</h3>
                    <p style="color:#cbd5e1;margin-bottom:10px">Selecione os serviços. Para <strong>Personalizado</strong>,
                       escreva a descrição. O preço pode ser alterado por item sem mudar a Tabela Serviços.</p>
                    <div style="overflow-x:auto">
                        <table style="width:100%;color:white;border-collapse:collapse">
                            <thead><tr>
                                <th style="padding:8px;text-align:left">Item</th>
                                <th style="padding:8px;text-align:left">Serviço</th>
                                <th style="padding:8px;text-align:left">Descrição detalhada</th>
                                <th style="padding:8px;text-align:right">Valor</th>
                            </tr></thead>
                            <tbody>
                                <c:forEach begin="1" end="9" var="n">
                                    <c:set var="linha" value="${editar.itensPorLinha[n]}" />
                                    <tr style="border-top:1px solid #333">
                                        <td style="padding:8px"><c:out value="${n}" /></td>
                                        <td style="padding:8px">
                                            <select name="servico_${n}" class="servico-select" data-selected="${linha.idServico}"
                                                    style="padding:10px;width:100%;min-width:160px">
                                                <option value="" data-preco="0">Não usar</option>
                                                <c:forEach var="servico" items="${servicos}">
                                                    <option value="${servico.id}" data-preco="${servico.valor}"
                                                            data-personalizado="${servico.personalizado}"
                                                            >
                                                        <c:out value="${servico.nome}" />
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </td>
                                        <td style="padding:8px">
                                            <input name="descricao_${n}" maxlength="500" placeholder="Descreva o serviço personalizado"
                                                   value="${fn:escapeXml(linha.descricao)}"
                                                   class="descricao-item" style="width:100%;min-width:200px;padding:10px">
                                        </td>
                                        <td style="padding:8px;text-align:right;white-space:nowrap">
                                            <input type="number" name="valor_${n}" class="valor-item"
                                                   min="0" max="99999999.99" step="0.01"
                                                   value="${linha.valor}" placeholder="0.00"
                                                   style="width:125px;padding:10px;text-align:right">
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <h3 style="margin:20px 0 12px">4. Total e desconto</h3>
                    <div class="form-group">
                        <label style="color:white" for="desconto">Desconto (R$)</label>
                        <input id="desconto" type="number" name="desconto" step="0.01" min="0"
                               value="${empty editar ? '0.00' : editar.desconto}" style="max-width:220px">
                    </div>
                    <div style="font-size:1.1rem;text-align:right;line-height:1.9">
                        <div>Subtotal: <strong id="subtotal-preview">R$ 0,00</strong></div>
                        <div>Total após desconto: <strong id="total-preview">R$ 0,00</strong></div>
                    </div>

                    <h3 style="margin:20px 0 12px">5. Prazo estimado e garantia</h3>
                    <div class="form-group">
                        <label style="color:white" for="prazo_estimado">Prazo estimado</label>
                        <input id="prazo_estimado" name="prazo_estimado" maxlength="100"
                               value="${fn:escapeXml(editar.prazoEstimado)}" placeholder="Ex.: 3 dias, 2 semanas">
                    </div>
                    <div class="form-group">
                        <label style="color:white" for="garantia">Garantia (opcional)</label>
                        <input id="garantia" name="garantia" maxlength="255"
                               value="${fn:escapeXml(editar.garantia)}" placeholder="Ex.: 3 meses">
                    </div>
                    <div class="form-group">
                        <label style="color:white" for="data_entrega">Data de entrega prevista (opcional)</label>
                        <input id="data_entrega" type="date" name="data_entrega" value="${editar.dataEntrega}">
                    </div>

                    <c:if test="${not empty editar}">
                        <div class="form-group">
                            <label style="color:white" for="situacao">Situação</label>
                            <select id="situacao" name="situacao" data-selected="${fn:escapeXml(editar.situacao)}"
                                    style="width:100%;padding:12px">
                                <option value="Aberta">Aberta</option>
                                <option value="Em andamento">Em andamento</option>
                                <option value="Concluída">Concluída</option>
                                <option value="Cancelada">Cancelada</option>
                            </select>
                        </div>
                    </c:if>
                    <button type="submit" class="btn btn-primary" style="margin-top:12px">
                        ${empty editar ? 'Salvar Ordem' : 'Salvar alterações'}
                    </button>
                </form>
            </details>

            <c:if test="${empty clientes or empty servicos}">
                <p style="color:#fbbf24;margin-top:15px">Cadastre ao menos um cliente e um serviço antes de criar uma ordem.</p>
            </c:if>
        </div>
    </div>
</main>
<script>
document.addEventListener('DOMContentLoaded', function () {
    const money = n => 'R$ ' + n.toFixed(2).replace('.', ',');
    const form = document.querySelector('#form-ordem form');
    const descontoInput = document.getElementById('desconto');
    const clienteSelect = document.getElementById('id_cliente');
    if (clienteSelect.dataset.selected) clienteSelect.value = clienteSelect.dataset.selected;
    const situacao = document.getElementById('situacao');
    if (situacao && situacao.dataset.selected) situacao.value = situacao.dataset.selected;
    const selecionados = form.querySelectorAll('.servico-select');
    selecionados.forEach(s => { if (s.dataset.selected) s.value = s.dataset.selected; });
    function valorNumerico(s) { return Math.max(0, Number(String(s || '0').replace(',', '.')) || 0); }
    function atualizar() {
        let subtotal = 0;
        selecionados.forEach(function (select) {
            const tr = select.closest('tr');
            const preco = tr.querySelector('.valor-item');
            const descricao = tr.querySelector('.descricao-item');
            const ativo = select.value !== '';
            const opt = select.options[select.selectedIndex];
            const personalizado = ativo && opt.dataset.personalizado === 'true';
            preco.disabled = !ativo;
            descricao.disabled = !ativo;
            descricao.required = personalizado;
            if (ativo) subtotal += valorNumerico(preco.value);
        });
        const desconto = valorNumerico(descontoInput.value);
        document.getElementById('subtotal-preview').textContent = money(subtotal);
        document.getElementById('total-preview').textContent = money(Math.max(0, subtotal - desconto));
        descontoInput.setCustomValidity(desconto > subtotal ? 'Desconto maior que o subtotal.' : '');
    }
    selecionados.forEach(function (select) {
        select.addEventListener('change', function () {
            const tr = select.closest('tr');
            const preco = tr.querySelector('.valor-item');
            const descricao = tr.querySelector('.descricao-item');
            const opt = select.options[select.selectedIndex];
            preco.value = select.value ? (opt.dataset.preco || '0.00') : '';
            if (select.value) {
                descricao.placeholder = opt.dataset.personalizado === 'true'
                    ? 'Descreva o serviço personalizado *' : 'Detalhes deste serviço (opcional)';
            } else {
                descricao.value = '';
            }
            atualizar();
        });
        select.closest('tr').querySelector('.valor-item')
                .addEventListener('input', atualizar);
    });
    descontoInput.addEventListener('input', atualizar);
    atualizar();
    if (${not empty editar}) {
        const detalhe = document.getElementById('form-ordem');
        detalhe.open = true;
        detalhe.scrollIntoView({block: 'start'});
    }
});
</script>
<jsp:include page="page-base-bottom.jsp" />
