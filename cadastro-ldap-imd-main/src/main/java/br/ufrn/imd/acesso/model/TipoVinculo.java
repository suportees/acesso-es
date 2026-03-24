package br.ufrn.imd.acesso.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.imdevframe.model.AbstractEntity;

/**
 * Representa um tipo de vínculo que pode ser escolhido por usuários que não sejam cadastrados pelo sigaa
 * @author Augusto
 *
 */
@Entity
@Table(name="tipo_vinculo")
public class TipoVinculo extends AbstractEntity{
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_TIPO_VINCULO")
	@SequenceGenerator(name="SEQ_TIPO_VINCULO", sequenceName="id_seq_tipo_vinculo", allocationSize=1)
	@Column(name="id_tipo_vinculo")
	private Integer id;
	
	@Column(name="nome")
	private String nome;
	
	@Column(name="caminho")
	private String caminho;

	@Enumerated(EnumType.STRING)
	@Column(name="tipo_usuario")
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
	
	public boolean isEmpresa() {
		return (this.tipoUsuario.equals(EnumTipoUsuario.EMPRESA));
	}
	public boolean isVinculoExterno() {
		return (!this.tipoUsuario.equals(EnumTipoUsuario.DISCENTE) && !this.tipoUsuario.equals(EnumTipoUsuario.SERVIDOR));
	}
}
