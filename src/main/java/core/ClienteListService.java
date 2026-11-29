package core;

import java.util.List;

public class ClienteListService {

	public ClienteListService() {
		// TODO Auto-generated constructor stub
		
		
	}

		public List<Cliente> getClientList() {
		
			DAOMontaClienteList daoclilst = new DAOMontaClienteList();
			List<Cliente> lstCliente = daoclilst.obtemListaClientes();
			return lstCliente;
	
		}
		
}
