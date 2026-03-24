package br.ufrn.imd.acesso.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import br.ufrn.imd.imdevframe.model.AbstractEntity;

/**
 * Representa uma unidade da instituição
 * @author Augusto
 *
 */
@Entity
@Table(name="unidade")
public class Unidade extends AbstractEntity{
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_UNIDADE")
	@SequenceGenerator(name="SEQ_UNIDADE", sequenceName="id_seq_unidade", allocationSize=1)
	@Column(name="id_unidade")
	private Integer id;
	
	@Column
	private String nome;
	
	@Column
	private String caminho;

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

}
