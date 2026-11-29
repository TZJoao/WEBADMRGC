 
 
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
 
 
 <body>

    <!-- Menu Lateral Fixo -->
    <aside>
        <div class="menu-header">Menu</div>
        <nav>
            <ul id="menu-list">
                <!-- O traÃ§o mÃ¡gico deslizante que injetamos via cÃ³digo -->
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
				<li><a href="#" class="disabled-option">Configurações (Bloqueado)</a></li>

            </ul>
        </nav>
    </aside>

    <!-- Ãrea Principal -->
    <main>
        <!-- TÃ­tulo do Sistema -->
        <header>
            <h1>RegisChaves Luthier - Administração</h1>
        </header>
 
 
        <!-- ConteÃºdo DinÃ¢mico (Tela Ãnica) -->
        <div class="content-container">
            <div class="card">
                <h2>Login - Coleta de chave</h2>
                
<div style="${param.logout eq '1' ? 'display:block' : 'display:none'};
            color: #4ade80;
            padding: 12px;
            margin: 12px 0;">
    Sessão encerrada com sucesso!
</div>
                
                
<div style="${param.erro eq '1' ? 'display:block' : 'display:none'}; color: #ff7777; padding: 12px; margin: 12px 0; border: 1px solid #ff7777; border-radius: 5px;" role="alert">
    Usuário ou senha incorretos. Tente novamente.
</div>
                
                
                <form action="${pageContext.request.contextPath}/LoginServlet" method="POST">
                    <div class="form-group">
                        <label for="usuario">Usuario</label>
                        <input type="text" name="nomeUsuario" id="nomeUsuario" placeholder="Usuario">
                    </div>

                    <div class="form-group">
                        <label for="senha">Senha</label>
                        <input type="password" name="senhaUsuario" id="senhaUsuario" placeholder="senha">
                    </div>

                    <!-- BotÃµes de AÃ§Ã£o -->
                    <div class="actions-bar">
                        <button type="submit" class="btn btn-primary">OK</button>
                        <button type="button" class="btn btn-secondary">Voltar</button>
                    </div>
                </form>
            </div>
        </div>
        
     </main>
 