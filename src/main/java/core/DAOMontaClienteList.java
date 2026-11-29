package core;

import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DAOMontaClienteList {

	public DAOMontaClienteList() {
		// TODO Auto-generated constructor stub
	}

	public List<Cliente> obtemListaClientes() {
			
		List<Cliente> lstCliente = new ArrayList<>();
		
        String sql = "select * from tb_clientes";
        
		
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
        		ResultSet rs = pstmt.executeQuery()) {					       
	            // Executando executando a consulta		           
	           
	           while (rs.next()) {
	        	   
	        	   Cliente cli = new Cliente();
	        	   
	        	   cli.setIdCliente(rs.getInt("id_cliente"));
	        	   
	        	   cli.setNome(rs.getString("nome"));
	        	   cli.setEmail(rs.getString("email"));
	        	   cli.setCelular(rs.getString("celular"));
	        	   cli.setWhatssapp(rs.getString("whatssapp"));
	               cli.setComunidade(rs.getString("comunidade"));
	               cli.setComplemento_comunidade(rs.getString("complemento_comunidade"));
	               cli.setEndereco(rs.getString("endereco"));
	               cli.setBairro(rs.getString("bairro"));
	               cli.setCidade(rs.getString("cidade"));
	               cli.setEstado(rs.getString("estado"));
	               cli.setPais(rs.getString("pais"));
	               cli.setCep(rs.getString("cep"));
	               lstCliente.add(cli);
	           }
        	  
		
        } catch(SQLException e) {
        	System.out.println("Algo errado aconteceu ao acesso ao banco. Bean List Clientes não efetuado.");
        } catch (RuntimeException e) {
        
        }
        
		return lstCliente;
	
		
	}
	

}
