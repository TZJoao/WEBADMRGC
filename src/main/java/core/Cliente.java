package core;

import java.sql.Timestamp;

public class Cliente {

	protected int id_cliente;
	protected String nome;
	protected String email;
	protected String celular;
	protected String whatssapp;
	protected String comunidade;
	protected String complemento_comunidade;
	protected String endereco;
	protected String bairro;
	protected String cidade;
	protected String estado;
	protected String pais;
	protected String cep;
	protected Timestamp data_cadastro;
	

	
	public Cliente() {
		// TODO Auto-generated constructor stub
		
	}
		
	public int getIdCliente() {
		return id_cliente;
	}
	
	public String getNome() {
		return nome;
	}	
		
	public String getEmail() {
		return email;
	}
	
	public String getCelular() {
		return celular;
	}		
	
	public String getWhatssapp() {
		return whatssapp;
	}	
	
	public String getComunidade() {
		return comunidade;
	}	
	
	public String getComplemento_comunidade() {
		return complemento_comunidade;
	}	
	
	public String getEndereco() {
		return endereco;
	}	
	public String getBairro() {
		return bairro;
	}	
	
	public String getCidade() {
		return cidade;
	}		

	public String getEstado() {
		return estado;
	}	
	
	public String getPais() {
		return pais;
	}
	
	public String getCep() {
		return cep;
	}

	public Timestamp getDataCadastro() {
		return data_cadastro;
	}	
	
	public void setIdCliente(int id) {
		this.id_cliente = id;
	}
	
	public void setNome(String nome) {
		this.nome = nome;
	}	
		
	public void setEmail(String email) {
		this.email = email;
	}	
	
	public void setCelular(String celular) {
		this.celular = celular;
	}
	
	public void setWhatssapp(String whatssapp) {
		this.whatssapp = whatssapp;
	}	
	
	public void setComunidade(String comunidade) {
		this.comunidade = comunidade;
	}	
	
	public void setComplemento_comunidade(String complemento_comunidade) {
		this.complemento_comunidade = complemento_comunidade;
	}	
	
	public void setEndereco(String endereco) {
		this.endereco = endereco;
	}	
	public void setBairro(String bairro) {
		this.bairro = bairro;
	}	
	
	public void setCidade(String cidade) {
		this.cidade = cidade;;
	}		

	public void setEstado(String estado) {
		this.estado = estado;
	}	
	
	public void setPais(String pais) {
		this.pais = pais;
	}
	
	public void setCep(String cep) {
		this.cep = cep;
	}

//	public Timestamp getDataCadastro() {
//		return data_cadastro;
//	}	
}

