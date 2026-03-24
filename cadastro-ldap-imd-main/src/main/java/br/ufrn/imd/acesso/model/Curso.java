package br.ufrn.imd.acesso.model;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import br.ufrn.imd.imdevframe.model.AbstractEntity;

/**
 * Entidade que representa um Curso da UFRN
 * @author Augusto
 *
 */
@Entity
@Table(name="curso")
public class Curso extends AbstractEntity {

	/**ID da entidade*/
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_CURSO")
	@SequenceGenerator(name="SEQ_CURSO", sequenceName="id_seq_curso", allocationSize=1)
	@Column(name="id_curso")
	private Integer id;
	
	/**Nome do curso*/
	@Column
	private String nome;
	
	/**id do curso na API da sinfo*/
	@Column
	private Integer idSinfo;

	/**Nível do curso(L, G, T...)*/
	@Column 
	private String nivel;
	
	/**Caminho para cadastro no diretório do AD*/
	@Column 
	private String caminho;
	
	/**Flag para separar os cursos que são ou não são elegíveis para cadastro no AD; Usado em cursos/listar*/
	@Transient
	private boolean selecionado;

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

	public Integer getIdSinfo() {
		return idSinfo;
	}

	public void setIdSinfo(Integer idSinfo) {
		this.idSinfo = idSinfo;
	}
	
	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}
	
	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public String getCaminho() {
		return caminho;
	}

	public void setCaminho(String caminho) {
		this.caminho = caminho;
	}

	public String getNivelDescricao() {
		Map<String, String> mapa = new HashMap<>();
		mapa.put("I", "Infantil");
		mapa.put("M", "Médio");
		mapa.put("T", "Técnico");
		mapa.put("B", "Básico");
		mapa.put("S", "Stricto Sensu");
		mapa.put("D", "Doutourado");
		mapa.put("E", "Mestrado");
		mapa.put("R", "Residência");
		mapa.put("U", "Fundamental");
		mapa.put("N", "Técnico Integraod");
		mapa.put("G", "Graduação");
		mapa.put("L", "Lato Sensu");
		mapa.put("F", "Formação Complementar");
		return mapa.get(nivel);
	}
}
