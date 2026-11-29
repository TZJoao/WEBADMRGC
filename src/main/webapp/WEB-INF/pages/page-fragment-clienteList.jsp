
    <%-- 1. PRIMEIRA COISA: Ativa as tags do Jakarta e desativa o bloqueio do ${} --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>

<body>

    <!-- Menu Lateral Fixo -->
    <aside>
        <div class="menu-header">Menu</div>
        <nav>
            <ul id="menu-list">
                <!-- O traço mágico deslizante que injetamos via código -->
                <div class="menu-indicator" id="indicator"></div>
                
                <li><a href="${pageContext.request.contextPath}/index.jsp" class="active">Login</a></li>
                <li><a href="${pageContext.request.contextPath}/ListClientesServlet" class="active">Clientes</a></li>
                
				<li>
				    <a href="${pageContext.request.contextPath}/OrdemServicoServlet">
				        Ordem Serviços
				    </a>
				</li>

                
				<li>
				    <a href="${pageContext.request.contextPath}/ServicosServlet">
				        Tabela Serviços
				    </a>
				</li>

                <li><a href="#" class="active">Usuários</a></li>
                <!-- Exemplo de opção desativada dinamicamente por perfil -->
                <li><a href="#" class="disabled-option">Configurações (Bloqueado)</a></li>
                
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

    <!-- Área Principal -->
    <main>
        <!-- Título do Sistema -->
        <header>
            <h1>RegisChaves Luthier - Administração</h1>
        </header>
 
 
             <div class="table-responsive">
                <table class="table table-hover table-striped" style="table-layout: fixed; width: 1200px;">
                    <thead>
                        <tr class="table-dark">
                            <!-- Os 2 campos que o servidor vai preencher -->
                            <th scope="col" style=" width: 400px;">Nome do cliente</th>
                        <!-- <th scope="col">email</th>  -->
                            <th scope="col">Telefone</th>
                            <th scope="col">whatssapp</th>
							<th scope="col">Comunidade</th>
							<th scope="col">Complemento Comunidade</th>
						<!--<th scope="col">Endreço</th>   
							<th scope="col">Bairro</th>
							<th scope="col">Cidade</th>
							<th scope="col">Estado</th>
							<th scope="col">País</th>
							<th scope="col">CEP</th>  -->
							
                           
                            <!-- Últimas células reservadas para as ações -->
                            <th scope="col" class="text-center" style="width: 30px;">Alt</th>
                            <th scope="col" class="text-center" style="width: 30px;">Exc</th>
                        </tr>
                    </thead>
                    <tbody>
                        <!-- Epara cada linha da tabela -->
                        <c:forEach var="cliente" items="${ListaDeClientes}">
	                        <tr>
	                            <td style=" width: 200px;">${cliente.nome}</td>
	                    <!--    <td>${cliente.email}</td> -->
								<td>${cliente.celular}</td>								
								<td>${cliente.whatssapp}</td>
								<td>${cliente.comunidade}</td>
								<td>${cliente.complemento_comunidade}</td>
						<!--	<td>${cliente.endereco}</td>
								<td>${cliente.bairro}</td>
								<td>${cliente.cidade}</td>
								<td>${cliente.estado}</td>
								<td>${cliente.pais}</td>
								<td>${cliente.cep}</td>  -->
	                            <td class="text-center">
	                                <!-- Altere o href para a sua Servlet de edição passando o ID -->
	                                
								<td colspan="2" style="min-width: 110px;">

    <div style="display: flex;
                align-items: center;
                justify-content: center;
                gap: 18px;
                white-space: nowrap;">

        <!-- Editar Cliente -->
        <a href="${pageContext.request.contextPath}/EditarClienteServlet?id=${cliente.idCliente}"
           style="color: #c084fc;
                  text-decoration: underline;">
            Alt
        </a>

        <!-- Excluir Cliente -->
        <form action="${pageContext.request.contextPath}/ExcluirClienteServlet"
              method="POST"
              onsubmit="return confirm('Tem certeza que deseja excluir este cliente?');"
              style="margin: 0; padding: 0; display: inline;">

            <input type="hidden"
                   name="id"
                   value="${cliente.idCliente}">

            <button type="submit"
                    style="background: none !important;
                           border: none !important;
                           color: #c084fc;
                           text-decoration: underline;
                           cursor: pointer;
                           padding: 0 !important;
                           margin: 0 !important;
                           width: auto !important;
                           min-width: 0 !important;
                           height: auto !important;
                           font: inherit;">
                Del
            </button>

        </form>

    </div>

</td>
	                        </tr>
                        </c:forEach>
                        
                    </tbody>
                     
                </table>
            </div>

         
        
<!-- Mensagem de sucesso -->
<c:if test="${param.incluido eq '1'}">
    <p style="color: #4ade80; margin: 20px;">
        Cliente cadastrado com sucesso!
    </p>
</c:if>


<c:if test="${param.excluido eq '1'}">
    <p style="color: #4ade80; margin: 20px;">
        Cliente excluido com sucesso!
    </p>
</c:if>


<!-- Botao para abrir o formulario -->
<div class="actions-bar" style="margin: 24px;">
    <details style="width: 100%; max-width: 850px;">

        <summary class="btn btn-primary"
                 style="display: inline-block; cursor: pointer;">
            Incluir Cliente
        </summary>

        <div style="background: #18181b;
                    color: white;
                    padding: 24px;
                    margin-top: 20px;
                    border-radius: 8px;">

            <h2 style="margin-bottom: 20px;">
                Cadastrar Novo Cliente
            </h2>

            <form action="${pageContext.request.contextPath}/IncluirClienteServlet"
                  method="POST"
                  accept-charset="UTF-8">

                <div class="form-group">
                    <label for="nome">Nome do cliente *</label>
                    <input type="text" id="nome" name="nome"
                           maxlength="150" required>
                </div>

                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email"
                           maxlength="150">
                </div>

                <div class="form-group">
                    <label for="celular">Telefone</label>
                    <input type="tel" id="celular" name="celular"
                           maxlength="30">
                </div>

                <div class="form-group">
                    <label for="whatssapp">WhatsApp</label>
                    <input type="tel" id="whatssapp"
                           name="whatssapp" maxlength="30">
                </div>

                <div class="form-group">
                    <label for="comunidade">Comunidade</label>
                    <input type="text" id="comunidade"
                           name="comunidade" maxlength="150">
                </div>

                <div class="form-group">
                    <label for="complemento_comunidade">
                        Complemento Comunidade
                    </label>
                    <input type="text"
                           id="complemento_comunidade"
                           name="complemento_comunidade"
                           maxlength="255">
                </div>

                <div class="form-group">
                    <label for="endereco">Endereco</label>
                    <input type="text" id="endereco"
                           name="endereco" maxlength="255">
                </div>

                <div class="form-group">
                    <label for="bairro">Bairro</label>
                    <input type="text" id="bairro"
                           name="bairro" maxlength="100">
                </div>

                <div class="form-group">
                    <label for="cidade">Cidade</label>
                    <input type="text" id="cidade"
                           name="cidade" maxlength="100">
                </div>

                <div class="form-group">
                    <label for="estado">Estado</label>
                    <input type="text" id="estado"
                           name="estado" maxlength="100">
                </div>

                <div class="form-group">
                    <label for="pais">Pais</label>
                    <input type="text" id="pais"
                           name="pais" maxlength="100">
                </div>

                <div class="form-group">
                    <label for="cep">CEP</label>
                    <input type="text" id="cep"
                           name="cep" maxlength="20">
                </div>

                <button type="submit" class="btn btn-primary">
                    Salvar Cliente
                </button>

            </form>
        </div>
    </details>
</div>

        
     </main>

