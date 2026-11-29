package core;

import java.util.List;
import java.util.ArrayList;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/ListClientesServlet")

public class ListClientesServlet extends HttpServlet {

	
	   protected void doGet(HttpServletRequest request, HttpServletResponse response) 
	            throws ServletException, IOException {
	        
		   System.out.println("ListClientesServlet metodo GET");
		   
	        // 1. Instancia as classes de negócio/banco
	        ClienteListService service = new ClienteListService(); // ou direto o DAO se não tiver Service
	        
	        // 2. Busca a lista de objetos
	        List<Cliente> lista = service.getClientList();
	        
	        // 3. Coloca a lista na requisição com um nome (ID)
	        request.setAttribute("ListaDeClientes", lista);
	      
	        // 4. Encaminha para o JSP (o recheio do seu sanduíche)
	        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/pages/clienteList.jsp");
	        dispatcher.forward(request, response);
	    }

	   
	   protected void doPost(HttpServletRequest request, HttpServletResponse response) 
	            throws ServletException, IOException {
	        
	       System.out.println("ListClientesServlet metodo POST");
		  
		   
	        // 1. Instancia as classes de negócio/banco
	        ClienteListService service = new ClienteListService(); // ou direto o DAO se não tiver Service
	        
	        // 2. Busca a lista de objetos
	        List<Cliente> lista = service.getClientList();
	        
	        // 3. Coloca a lista na requisição com um nome (ID)
	        request.setAttribute("ListaDeClientes", lista);
	      
	        // 4. Encaminha para o JSP (o recheio do seu sanduíche)
	        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/pages/clienteList.jsp");
	        dispatcher.forward(request, response);
		    
	    }
}
