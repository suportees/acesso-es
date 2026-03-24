package br.ufrn.imd.acesso.dto;

import java.util.List;

import br.ufrn.imd.imdevframe.model.Papel;

public class UsuarioPermissaoDto {
	private Integer id;
	private List<Papel> permissoes;
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public List<Papel> getPermissoes() {
		return permissoes;
	}
	public void setPermissoes(List<Papel> permissoes) {
		this.permissoes = permissoes;
	}
}
