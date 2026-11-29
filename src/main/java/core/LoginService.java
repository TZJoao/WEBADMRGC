package core;

public class LoginService {

	public LoginService() {
		// TODO Auto-generated constructor stub
	}
	
	public int getPerfilLogin(String nome, String senha) {
		
		int perfil = -1;
				
		LoginDAO  loginDAO = new LoginDAO();
		perfil = loginDAO.getPerfilLogin(nome, senha);
		
		return perfil;
		
	}

}
