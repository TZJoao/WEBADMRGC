<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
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
            <li><a href="${pageContext.request.contextPath}/OrdemServicoServlet">Ordem Serviços</a></li>
            <li><a href="${pageContext.request.contextPath}/ServicosServlet" class="active">Tabela Serviços</a></li>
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
        <div class="card" style="max-width:1100px;width:100%;background:#171717;color:white">
            <h2 style="color:white">Tabela Serviços</h2>
            <c:if test="${param.incluido eq '1'}">
                <p style="color:#4ade80;margin:16px 0">Serviço cadastrado com sucesso!</p>
            </c:if>
            <c:if test="${param.alterado eq '1'}">
                <p style="color:#4ade80;margin:16px 0">Serviço alterado com sucesso!</p>
            </c:if>
            <c:if test="${param.excluido eq '1'}">
                <p style="color:#4ade80;margin:16px 0">Serviço excluído com sucesso!</p>
            </c:if>
            <c:if test="${param.erro eq 'emUso'}">
                <p style="color:#fbbf24;margin:16px 0">Este serviço já foi utilizado em uma ordem e não pode ser excluído.
                    Para limpar dados de teste, exclua primeiro a ordem correspondente (somente se for teste).</p>
            </c:if>
            <p style="color:#cbd5e1;margin:16px 0">
                <strong>Personalizado</strong> é uma opção especial para descrições e preços definidos na Ordem de Serviços.
                Serviços normais podem ser cadastrados, alterados ou excluídos quando não estiverem em uso.
            </p>

            <div style="overflow-x:auto;margin-bottom:25px">
                <table style="width:100%;border-collapse:collapse;color:white">
                    <thead><tr style="border-bottom:1px solid #555">
                        <th style="padding:12px;text-align:left">Serviço</th>
                        <th style="padding:12px;text-align:left">Descrição</th>
                        <th style="padding:12px;text-align:right">Valor (R$)</th>
                        <th style="padding:12px;text-align:right">Ações</th>
                    </tr></thead>
                    <tbody>
                    <c:forEach var="servico" items="${servicos}">
                        <tr style="border-bottom:1px solid #444">
                            <td style="padding:12px"><c:out value="${servico.nome}" /></td>
                            <td style="padding:12px"><c:out value="${servico.descricao}" /></td>
                            <td style="padding:12px;text-align:right;white-space:nowrap">
                                R$ <fmt:formatNumber value="${servico.valor}" minFractionDigits="2" maxFractionDigits="2" />
                            </td>
                            <td style="padding:12px;text-align:right;white-space:nowrap">
                                <c:choose>
                                    <c:when test="${servico.personalizado}">
                                        <span style="color:#94a3b8">Fixo</span>
                                    </c:when>
                                    <c:otherwise>
                                        <details style="display:inline-block;vertical-align:top;text-align:left;margin-right:14px">
                                            <summary style="color:#c084fc;text-decoration:underline;cursor:pointer">Alt</summary>
                                            <form action="${pageContext.request.contextPath}/ServicosServlet"
                                                  method="POST" accept-charset="UTF-8"
                                                  style="margin-top:10px;background:#292929;padding:14px;border:1px solid #666;
                                                         border-radius:6px;min-width:270px">
                                                <input type="hidden" name="acao" value="alterar">
                                                <input type="hidden" name="id_servico" value="${servico.id}">
                                                <div class="form-group">
                                                    <label>Nome</label>
                                                    <input name="nome" maxlength="150" required
                                                           value="${fn:escapeXml(servico.nome)}">
                                                </div>
                                                <div class="form-group">
                                                    <label>Descrição</label>
                                                    <input name="descricao" maxlength="500"
                                                           value="${fn:escapeXml(servico.descricao)}">
                                                </div>
                                                <div class="form-group">
                                                    <label>Valor (R$)</label>
                                                    <input name="valor" type="number" min="0" step="0.01"
                                                           max="99999999.99" required value="${servico.valor}">
                                                </div>
                                                <button type="submit" class="btn btn-primary">Salvar</button>
                                            </form>
                                        </details>
                                        <form action="${pageContext.request.contextPath}/ServicosServlet" method="POST"
                                              onsubmit="return confirm('Tem certeza que deseja excluir este serviço?');"
                                              style="display:inline;margin:0;padding:0">
                                            <input type="hidden" name="acao" value="excluir">
                                            <input type="hidden" name="id_servico" value="${servico.id}">
                                            <button type="submit" style="background:none!important;border:0!important;
                                                    padding:0!important;width:auto!important;height:auto!important;
                                                    color:#fca5a5;text-decoration:underline;cursor:pointer;font:inherit">Del</button>
                                        </form>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty servicos}">
                        <tr><td colspan="4" style="padding:20px;text-align:center">Nenhum serviço cadastrado.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>

            <details>
                <summary class="btn btn-primary" style="display:inline-block;cursor:pointer">Cadastrar Serviço</summary>
                <form action="${pageContext.request.contextPath}/ServicosServlet" method="POST"
                      accept-charset="UTF-8" style="margin-top:25px">
                    <input type="hidden" name="acao" value="incluir">
                    <div class="form-group">
                        <label for="nome">Nome do serviço *</label>
                        <input id="nome" name="nome" maxlength="150" required>
                    </div>
                    <div class="form-group">
                        <label for="descricao">Descrição</label>
                        <input id="descricao" name="descricao" maxlength="500">
                    </div>
                    <div class="form-group">
                        <label for="valor">Valor padrão (R$) *</label>
                        <input id="valor" name="valor" type="number" min="0" step="0.01"
                               max="99999999.99" required>
                    </div>
                    <button class="btn btn-primary" type="submit">Salvar Serviço</button>
                </form>
            </details>
        </div>
    </div>
</main>
<jsp:include page="page-base-bottom.jsp" />
