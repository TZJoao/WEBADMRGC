<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<nav class="navbar navbar-expand-lg navbar-dark bg-silver mb-1">
  <div class="container-fluid">
    <a class="navbar-brand" href="dashboard.jsp">Luthieria Sistema</a>
    <div class="collapse navbar-collapse">
      <ul class="navbar-nav me-auto mb-2 mb-lg-0">
        <li class="nav-item">
          <a class="nav-link" href="listarClientes.jsp">Clientes</a>
        </li>
        <li class="nav-item">
          <a class="nav-link" href="ordensServico.jsp">Ordens de Serviço</a>
        </li>
        <li class="nav-item">
          <a class="nav-link" href="tabelaServicos.jsp">Tabela de Serviços/Preços</a>
        </li>      
      	<li class="nav-item">
          <a class="nav-link" href="tabelaServicos.jsp">Tabela de Serviços/Preços</a>
        </li>
       </ul>
      <span class="navbar-text me-3">
        Olá, <strong>${sessionScope.usuarioLogado.nome}</strong>
      </span>
      <a href="logout" class="btn btn-outline-light btn-sm">Sair</a>
    </div>
  </div>
</nav>