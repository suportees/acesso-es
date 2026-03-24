package br.ufrn.imd.acesso.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**Entidade que representa um problema a ser reportado*/
public class Problema {
	
	@NotBlank
	private String nome;
	
	@NotBlank
	@Size(min = 6, max = 15)
	@Pattern(regexp = "\\d+")
	private String matricula;
	
	private String curso;
	
	@NotBlank
	@Email
	private String email;
	
	@NotBlank
	private String titulo;
	
	@NotBlank
	private String descricao;
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getTitulo() {
		return titulo;
	}
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}
	public String getDescricao() {
		return descricao;
	}
	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	public String getMatricula() {
		return matricula;
	}
	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}
	public String getCurso() {
		return curso;
	}
	public void setCurso(String curso) {
		this.curso = curso;
	}
}
