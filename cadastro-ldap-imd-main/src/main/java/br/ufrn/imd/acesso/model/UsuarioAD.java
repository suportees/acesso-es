package br.ufrn.imd.acesso.model;

import br.ufrn.imd.acesso.utils.UsuarioADUtils;
import br.ufrn.imd.imdevframe.model.AbstractEntity;
import br.ufrn.imd.imdevframe.model.Usuario;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import java.util.ArrayList;
import java.util.Date;

/**
 * Entidade que armazena os dados do usuário do AD(discente ou servidor)
 * @author Augusto
 *
 */
@Entity
@Table(name="usuario_ad")
public class UsuarioAD extends AbstractEntity{

	/**ID da entidade*/
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_USUARIO_AD")
	@SequenceGenerator(name="SEQ_USUARIO_AD", sequenceName="id_seq_usuario_ad", allocationSize=1)
	@Column(name="id_usuario_ad")
	private Integer id;
	
	/**Representa o login do usuário no LDAP, que pode ser diferente do sigaa quando existe duplicação*/
	@Column
	private String login;
	
	@Transient
	private String senha;
	
	@Column
	private String curso;
	
	@Column
	private String nome;
	
	@Column
	private String nomeEmpresa;
	
	@Column
	@Email(message = "Formato de email inválido")
	private String email;
	
	@Column
	private String matricula;
	
	@Column
	private String cpf;
	
	@Column
	private String nivel;
	
	@Column
	private Integer idCurso;
	
	@Column
	private String urlFotoApi;
	
	/**Data em que o cadastro no AD vai expirar*/
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "data_expira_cadastro", columnDefinition="DATE") 
	@Temporal(TemporalType.DATE)
	private Date dataExpiraCadastro;

	/**Distinguished Name: Identificação usado no AD para distinguir todos os usuários de forma única*/
	@Column
	private String dn;
	
	/**Indica se o usuario foi cadastrado pelo fluxo normal(possui vinculo IMD) ou por fora, mediante autorização da DTI*/
	@Column(name="possui_vinculo_imd")
	private boolean possuiVinculoIMD;	
	
	/**Indica se a situação de matrícula do atual usuario é válida precisa ser ATIVO, CADASTRADO ou FORMANDO para cadastrar*/
	@Transient
	private boolean situacaoMatriculaValida = true;
	
	/**Indica se durante o cadastro, o usuario está criando uma nova conta ou se o cadastro está sendo atualizado*/
	@Transient
	private boolean atualizarCadastro = false;
	
	/**Id da entidade na API da sinfo*/
	private Integer idApi;
	
	/**Indica se o usuario já finalizou o cadastro. Caso contrário indica que a solicitação ainda está em andamento ou foi rejeitada*/
	private boolean finalizouCadastro = false;
	
	/**Caminho em que será cadastrado o usuario*/
	private String caminho;
	
	/**Indica se o usuario em questão existe na base de dados do AD. É apenas uma variável temporária e usada de forma transitória no sistema*/
	@Transient
	private boolean existeAD;
	
	/**DADOS ESPECÍFICOS DE USUÁRIO EXTERNO*/	
	//Esse campo só será utilizado em caso de um cadastro que não está presente no sigaa
	@JoinColumn(name="id_tipo_vinculo")
	@ManyToOne(fetch=FetchType.LAZY)
	private TipoVinculo tipoVinculo;
	
	/**DADOS ESPECÍFICOS DE SERVIDOR*/	
	@Column
	private String sala; //escritório
	
	@Column
	private String ramal; //telefone

	@Column
	private String cargo; //cargo

	@JoinColumn(name="id_setor")
	@ManyToOne(fetch=FetchType.LAZY)
	private Setor setor;	
	
	@Column(name="setor")
	private String setorNome;
	
	@JoinColumn(name="id_unidade")
	@ManyToOne(fetch=FetchType.LAZY)
	private Unidade unidade;
	
	@Transient
	private String descricaoVinculo;
	
	public boolean expirouCadastro() {
		return getDataExpiraCadastro() != null && getDataExpiraCadastro().compareTo(new Date()) < 0;
	}
		
	public String getLogin() {
		return login;
	}
	public void setLogin(String login) {
		this.login = login;
	}
	public String getSenha() {
		return senha;
	}
	public void setSenha(String senha) {
		this.senha = senha;
	}
	public String getCurso() {
		return curso;
	}
	public void setCurso(String curso) {
		this.curso = curso;
	}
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
	public String getMatricula() {
		return matricula;
	}
	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}
	public String getNivel() {
		return nivel;
	}
	public void setNivel(String nivel) {
		this.nivel = nivel;
	}
	public Integer getIdCurso() {
		return idCurso;
	}
	public void setIdCurso(Integer idCurso) {
		this.idCurso = idCurso;
	}
	public String getCpf() {
		return cpf;
	}
	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	@Override
	public Integer getId() {
		return id;
	}
	@Override
	public void setId(Integer id) {
		this.id = id;
	}
	
	public String getDn() {
		return dn;
	}
	public void setDn(String dn) {
		this.dn = dn;
	}
	
	public String getUrlFotoApi() {
		return urlFotoApi;
	}

	public void setUrlFotoApi(String urlFotoApi) {
		this.urlFotoApi = urlFotoApi;
	}

	public boolean isPossuiVinculoIMD() {
		return possuiVinculoIMD;
	}
	public void setPossuiVinculoIMD(boolean possuiVinculoIMD) {
		this.possuiVinculoIMD = possuiVinculoIMD;
	}
	
	public boolean isSituacaoMatriculaValida() {
		return situacaoMatriculaValida;
	}
	public void setSituacaoMatriculaValida(boolean situacaoMatriculaValida) {
		this.situacaoMatriculaValida = situacaoMatriculaValida;
	}
	
	public Date getDataExpiraCadastro() {
		return dataExpiraCadastro;
	}
	public void setDataExpiraCadastro(Date dataExpiraCadastro) {
		this.dataExpiraCadastro = dataExpiraCadastro;
	}
	
	public boolean isAtualizarCadastro() {
		return atualizarCadastro;
	}
	public void setAtualizarCadastro(boolean atualizarCadastro) {
		this.atualizarCadastro = atualizarCadastro;
	}
	
	public Integer getIdApi() {
		return idApi;
	}
	public void setIdApi(Integer idApi) {
		this.idApi = idApi;
	}
	
	public boolean isFinalizouCadastro() {
		return finalizouCadastro;
	}
	
	public void setFinalizouCadastro(boolean finalizouCadastro) {
		this.finalizouCadastro = finalizouCadastro;
	}
	
	public String getCaminho() {
		return caminho;
	}
	
	public void setCaminho(String caminho) {
		this.caminho = caminho;
	}
	
	public boolean isExisteAD() {
		return existeAD;
	}

	public void setExisteAD(boolean existeAD) {
		this.existeAD = existeAD;
	}

	public String getSala() {
		return sala;
	}

	public void setSala(String sala) {
		this.sala = sala;
	}

	public String getRamal() {
		return ramal;
	}

	public void setRamal(String ramal) {
		this.ramal = ramal;
	}

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String cargo) {
		this.cargo = cargo;
	}

	public Setor getSetor() {
		return setor;
	}

	public void setSetor(Setor setor) {
		this.setor = setor;
	}

	public Unidade getUnidade() {
		return unidade;
	}

	public void setUnidade(Unidade unidade) {
		this.unidade = unidade;
	}

	public String getSetorNome() {
		return setorNome;
	}

	public void setSetorNome(String setorNome) {
		this.setorNome = setorNome;
	}

	public String getDescricaoVinculo() {
		return descricaoVinculo;
	}

	public void setDescricaoVinculo(String descricaoVinculo) {
		this.descricaoVinculo = descricaoVinculo;
	}
	
	public Usuario toUsuario() {
		Usuario usuario = new Usuario();
		usuario.setLogin(this.getLogin());
		usuario.setSenha(this.getSenha());
		usuario.setListaPermissoes(new ArrayList<>());
		usuario.setPessoa(null);
		return usuario;
	}
	
	public String getCaminhoDn() {
		return UsuarioADUtils.getCaminhoDn(dn);
	}
	
	public String getNivelDescricao() {
		return UsuarioADUtils.getNivelDescricao(nivel);
	}
	
	public boolean isEmpresa() {
		return UsuarioADUtils.isEmpresa(tipoVinculo);
	}

	public String getNomeEmpresa() {
		return nomeEmpresa;
	}

	public void setNomeEmpresa(String nomeEmpresa) {
		this.nomeEmpresa = nomeEmpresa;
	}
	
	public TipoVinculo getTipoVinculo() {
		return tipoVinculo;
	}

	public void setTipoVinculo(TipoVinculo tipoVinculo) {
		this.tipoVinculo = tipoVinculo;
	}
	
	public boolean isDiscente() {
		return UsuarioADUtils.isDiscente(tipoVinculo);
	}
	
	public boolean isServidor() {
		return UsuarioADUtils.isServidor(tipoVinculo);
	}
	
	public boolean hasVinculoSigaa() {
		return UsuarioADUtils.hasVinculoSigaa(tipoVinculo);
	}
	
	public boolean hasNotVinculoSigaa() {
		return UsuarioADUtils.hasNotVinculoSigaa(tipoVinculo);
	}
}
