package br.ufrn.imd.acesso.dto;

import java.util.Date;

public class UsuarioDto {
	private String nome;
	private String login;
	private String cpf;
	private String urlFotoAPI;
	private String email;
	private Date dataNascimento;
	private String senha;
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public String getLogin() {
		return login;
	}
	public void setLogin(String login) {
		this.login = login;
	}
	public String getCpf() {
		return cpf;
	}
	public void setCpf(String cpf) {
		this.cpf = cpf;
	}
	public String getUrlFotoAPI() {
		return urlFotoAPI;
	}
	public void setUrlFotoAPI(String urlFotoAPI) {
		this.urlFotoAPI = urlFotoAPI;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public Date getDataNascimento() {
		return dataNascimento;
	}
	public void setDataNascimento(Date dataNascimento) {
		this.dataNascimento = dataNascimento;
	}
	public String getSenha() {
		return senha;
	}
	public void setSenha(String senha) {
		this.senha = senha;
	}
	
	public static class Builder {
		private String nome;
		private String login;
		private String cpf;
		private String urlFotoAPI;
		private String email;
		private Date dataNascimento;
		private String senha;

		public Builder nome(String nome) {
			this.nome = nome;
			return this;
		}

		public Builder login(String login) {
			this.login = login;
			return this;
		}

		public Builder cpf(String cpf) {
			this.cpf = cpf;
			return this;
		}

		public Builder urlFotoAPI(String urlFotoAPI) {
			this.urlFotoAPI = urlFotoAPI;
			return this;
		}

		public Builder email(String email) {
			this.email = email;
			return this;
		}

		public Builder dataNascimento(Date dataNascimento) {
			this.dataNascimento = dataNascimento;
			return this;
		}

		public Builder senha(String senha) {
			this.senha = senha;
			return this;
		}

		public UsuarioDto build() {
			UsuarioDto usuarioDto = new UsuarioDto();
			usuarioDto.setNome(nome);
			usuarioDto.setLogin(login);
			usuarioDto.setCpf(cpf);
			usuarioDto.setUrlFotoAPI(urlFotoAPI);
			usuarioDto.setEmail(email);
			usuarioDto.setDataNascimento(dataNascimento);
			usuarioDto.setSenha(senha);
			return usuarioDto;
		}
	}
}
