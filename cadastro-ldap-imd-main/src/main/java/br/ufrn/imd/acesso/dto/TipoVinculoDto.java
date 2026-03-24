package br.ufrn.imd.acesso.dto;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import br.ufrn.imd.acesso.enums.EnumTipoUsuario;

public class TipoVinculoDto {
	private Integer id;
	
	@Column(name="nome")
	private String nome;
	
	@Column(name="caminho")
	private String caminho;

	@Enumerated(EnumType.STRING)
	private EnumTipoUsuario tipoUsuario;
	
	private String grupo;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCaminho() {
		return caminho;
	}

	public void setCaminho(String caminho) {
		this.caminho = caminho;
	}

	public EnumTipoUsuario getTipoUsuario() {
		return tipoUsuario;
	}

	public void setTipoUsuario(EnumTipoUsuario tipoUsuario) {
		this.tipoUsuario = tipoUsuario;
	}

	public String getGrupo() {
		return grupo;
	}

	public void setGrupo(String grupo) {
		this.grupo = grupo;
	}
}
