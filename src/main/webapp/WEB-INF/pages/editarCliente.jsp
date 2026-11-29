
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<jsp:include page="page-base-top.jsp" />

<!-- Menu lateral -->
<aside>
    <div class="menu-header">Menu</div>

    <nav>
        <ul id="menu-list">
            <div class="menu-indicator" id="indicator"></div>

            <li>
                <a href="${pageContext.request.contextPath}/index.jsp">
                    Login
                </a>
            </li>

            <li>
                <a href="${pageContext.request.contextPath}/ListClientesServlet"
                   class="active">
                    Clientes
                </a>
            </li>
            
<li>
    <form action="${pageContext.request.contextPath}/LogoutServlet"
          method="POST" style="margin: 0;">

        <button type="submit" class="logout-btn">
            Sair
        </button>

    </form>
</li>
            
        </ul>
    </nav>
</aside>

<main>
    <header>
        <h1>RegisChaves Luthier - Administração</h1>
    </header>

    <div class="content-container">

        <div class="card">

            <h2>Alterar Cliente</h2>

            <form action="${pageContext.request.contextPath}/EditarClienteServlet"
                  method="POST" accept-charset="UTF-8">

                <!-- ID do cliente selecionado -->
                <input type="hidden" name="id"
                       value="${cliente.idCliente}">

                <div class="form-group">
                    <label for="nome">Nome do cliente *</label>
                    <input type="text" id="nome" name="nome"
                           value="${fn:escapeXml(cliente.nome)}"
                           maxlength="150" required>
                </div>

                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email"
                           value="${fn:escapeXml(cliente.email)}"
                           maxlength="150">
                </div>

                <div class="form-group">
                    <label for="celular">Telefone</label>
                    <input type="tel" id="celular" name="celular"
                           value="${fn:escapeXml(cliente.celular)}"
                           maxlength="30">
                </div>

                <div class="form-group">
                    <label for="whatssapp">WhatsApp</label>
                    <input type="tel" id="whatssapp" name="whatssapp"
                           value="${fn:escapeXml(cliente.whatssapp)}"
                           maxlength="30">
                </div>

                <div class="form-group">
                    <label for="comunidade">Comunidade</label>
                    <input type="text" id="comunidade" name="comunidade"
                           value="${fn:escapeXml(cliente.comunidade)}"
                           maxlength="150">
                </div>

                <div class="form-group">
                    <label for="complemento">Complemento Comunidade</label>
                    <input type="text" id="complemento"
                           name="complemento_comunidade"
                           value="${fn:escapeXml(cliente.complemento_comunidade)}"
                           maxlength="255">
                </div>

                <div class="form-group">
                    <label for="endereco">Endereço</label>
                    <input type="text" id="endereco" name="endereco"
                           value="${fn:escapeXml(cliente.endereco)}"
                           maxlength="255">
                </div>

                <div class="form-group">
                    <label for="bairro">Bairro</label>
                    <input type="text" id="bairro" name="bairro"
                           value="${fn:escapeXml(cliente.bairro)}"
                           maxlength="100">
                </div>

                <div class="form-group">
                    <label for="cidade">Cidade</label>
                    <input type="text" id="cidade" name="cidade"
                           value="${fn:escapeXml(cliente.cidade)}"
                           maxlength="100">
                </div>

                <div class="form-group">
                    <label for="estado">Estado</label>
                    <input type="text" id="estado" name="estado"
                           value="${fn:escapeXml(cliente.estado)}"
                           maxlength="100">
                </div>

                <div class="form-group">
                    <label for="pais">País</label>
                    <input type="text" id="pais" name="pais"
                           value="${fn:escapeXml(cliente.pais)}"
                           maxlength="100">
                </div>

                <div class="form-group">
                    <label for="cep">CEP</label>
                    <input type="text" id="cep" name="cep"
                           value="${fn:escapeXml(cliente.cep)}"
                           maxlength="20">
                </div>

                <div class="actions-bar">
                    <button type="submit" class="btn btn-primary">
                        Salvar Alterações
                    </button>

                    <a href="${pageContext.request.contextPath}/ListClientesServlet"
                       class="btn btn-secondary"
                       style="text-decoration: none;">
                        Cancelar
                    </a>
                </div>

            </form>
        </div>
    </div>
</main>

<jsp:include page="page-base-bottom.jsp" />
