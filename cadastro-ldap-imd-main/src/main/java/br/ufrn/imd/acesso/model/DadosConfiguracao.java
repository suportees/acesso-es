package br.ufrn.imd.acesso.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import org.springframework.format.annotation.DateTimeFormat;

import br.ufrn.imd.imdevframe.model.AbstractEntity;

/**
 * Entidade que estabelece a data em que a senha dos alunos será expirada
 * @author Augusto
 *
 */
@Entity
@Table(name="dados_configuracao")
public class DadosConfiguracao extends AbstractEntity {
	/**ID da entidade*/
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_DADOS_CONFIGURACAO")
	@SequenceGenerator(name="SEQ_DADOS_CONFIGURACAO", sequenceName="id_seq_dados_configuracao", allocationSize=1)
	@Column(name="id_dados_configuracao")
	private Integer id;
	
	/**Data de expiração das contas*/
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "data_expiracao", columnDefinition="DATE", nullable=true) 
	@Temporal(TemporalType.DATE)
	private Date dataExpiracao;
	
	/**Caminho padrão para cadastro no AD*/
	private String caminho;
	
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}
	
	public Date getDataExpiracao() {
		return dataExpiracao;
	}

	public void setDataExpiracao(Date dataExpiracao) {
		this.dataExpiracao = dataExpiracao;
	}

	public String getCaminho() {
		return caminho;
	}

	public void setCaminho(String caminho) {
		this.caminho = caminho;
	}
}
