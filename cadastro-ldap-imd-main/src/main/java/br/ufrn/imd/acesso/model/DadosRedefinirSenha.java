package br.ufrn.imd.acesso.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import br.ufrn.imd.imdevframe.model.AbstractEntity;

/**
 * Entidade que armazena os dados necessários ao processo de redefinição de senha
 * @author USER
 */
@Entity
@Table(name="dados_redefinir_senha")
public class DadosRedefinirSenha extends AbstractEntity{
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_DADOS_REDEFINICAO_SENHA")
	@SequenceGenerator(name="SEQ_DADOS_REDEFINICAO_SENHA", sequenceName="id_seq_dados_redefinicao_senha", allocationSize=1)
	@Column(name="id_dados_redefinicao_senha")
	private Integer id;
	
	@Column
	private String login;
	
	@Column
	private String email;

	/**Distinguished Name: Identificação usado no AD para distinguir todos os usuários de forma única*/
	@Column
	private String dn;

	/**Código para redefinição de senha*/
	@Column
	private String codigo;
	
	//Booleano que determina se a senha já foi redefinida, o que indica que o código já foi usado
	@Column
	private boolean redefiniuSenha = false;
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	public boolean isRedefiniuSenha() {
		return redefiniuSenha;
	}

	public void setRedefiniuSenha(boolean redefiniuSenha) {
		this.redefiniuSenha = redefiniuSenha;
	}
	
	public String getDn() {
		return dn;
	}

	public void setDn(String dn) {
		this.dn = dn;
	}
	
	public boolean expirou() {
		LocalDate localNow = LocalDate.now();
		LocalDate criacao = LocalDate.ofInstant(getDataCriacao().toInstant(), ZoneId.systemDefault());
		long days = ChronoUnit.DAYS.between(criacao, localNow);
		return days >= 1;
	}
}
