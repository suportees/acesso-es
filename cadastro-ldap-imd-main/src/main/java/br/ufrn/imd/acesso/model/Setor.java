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
 * Representa um setor dentro de uma unidade da instituição
 * @author Augusto
 *
 */
@Entity
@Table(name="setor")
public class Setor extends AbstractEntity{
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_SETOR")
	@SequenceGenerator(name="SEQ_SETOR", sequenceName="id_seq_setor", allocationSize=1)
	@Column(name="id_setor")
	private Integer id;
	
	@Column(name="nome")
	private String nome;
	
	@Column(name="caminho")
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
