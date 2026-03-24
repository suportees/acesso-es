package br.ufrn.imd.acesso.dto;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.constraints.br.CPF;
import org.springframework.format.annotation.DateTimeFormat;

import br.ufrn.imd.acesso.enums.EnumTipoUsuario;

public class UsuarioADDto {

	private Integer id;
	
	private Boolean ativo = true;
	
	private String login;

	private String senha;

	private String curso;
	
	@Size(max = 255)
	@Pattern(regexp = "^[A-Za-zÀ-ÖØ-öø-ÿ'-]+( [A-Za-zÀ-ÖØ-öø-ÿ'-]+)+$", 
	message="É necessário colocar o nome completo e não pode conter caracteres especiais")
	private String nome;
	
	@Email(message = "Formato de email inválido")
	@NotBlank
	private String email;
	
	private String matricula;
	
	@CPF
	@NotBlank
	private String cpf;
	
	private String nivel;
	
	private Integer idCurso;
	
	private String urlFotoApi;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date dataExpiraCadastro;

	/**Distinguished Name: Identificação usado no AD para distinguir todos os usuários de forma única*/
	private String dn;
	
	/**Indica se o usuario foi cadastrado pelo fluxo normal(possui vinculo IMD) ou por fora, mediante autorização da DTI*/
	private boolean possuiVinculoIMD;	
	
	/**Indica se a situação de matrícula do atual usuario é válida precisa ser ATIVO, CADASTRADO ou FORMANDO para cadastrar*/
	private boolean situacaoMatriculaValida = true;
	
	/**Indica se durante o cadastro, o usuario está criando uma nova conta ou se o cadastro está sendo atualizado*/
	private boolean atualizarCadastro = false;
	
	/**Id da entidade na API da sinfo*/
	private Integer idApi;
	
	/**Indica se o usuario já finalizou o cadastro. Caso contrário indica que a solicitação ainda está em andamento ou foi rejeitada*/
	private boolean finalizouCadastro = false;
	
	/**Caminho em que será cadastrado o usuario*/
	private String caminho;
	
	private EnumTipoUsuario tipoUsuario;
	
	/**Indica se o usuario em questão existe na base de dados do AD. É apenas uma variável temporária e usada de forma transitória no sistema*/
	private boolean existeAD;
	
	private String sala; //escritório
	
	private String ramal; //telefone

	private String cargo; //cargo

	private Integer setorId;	
	
	@NotNull
	private Integer tipoVinculoId;	
	
	private String setorNome;
	
	private Integer unidadeId;
	
	private String descricaoVinculo;

	private String nomeEmpresa;
	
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

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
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

	public String getUrlFotoApi() {
		return urlFotoApi;
	}

	public void setUrlFotoApi(String urlFotoApi) {
		this.urlFotoApi = urlFotoApi;
	}

	public Date getDataExpiraCadastro() {
		return dataExpiraCadastro;
	}

	public void setDataExpiraCadastro(Date dataExpiraCadastro) {
		this.dataExpiraCadastro = dataExpiraCadastro;
	}

	public String getDn() {
		return dn;
	}

	public void setDn(String dn) {
		this.dn = dn;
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

	public void setTipoUsuario(EnumTipoUsuario tipoUsuario) {
		this.tipoUsuario = tipoUsuario;
	}
	
	public EnumTipoUsuario getTipoUsuario() {
		return tipoUsuario;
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

	public Integer getSetorId() {
		return setorId;
	}

	public void setSetorId(Integer setorId) {
		this.setorId = setorId;
	}

	public String getSetorNome() {
		return setorNome;
	}

	public void setSetorNome(String setorNome) {
		this.setorNome = setorNome;
	}

	public Integer getUnidadeId() {
		return unidadeId;
	}

	public void setUnidadeId(Integer unidadeId) {
		this.unidadeId = unidadeId;
	}

	public String getDescricaoVinculo() {
		return descricaoVinculo;
	}

	public void setDescricaoVinculo(String descricaoVinculo) {
		this.descricaoVinculo = descricaoVinculo;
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

	public Boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(Boolean ativo) {
		this.ativo = ativo;
	}

	public Integer getTipoVinculoId() {
		return tipoVinculoId;
	}

	public void setTipoVinculoId(Integer tipoVinculoId) {
		this.tipoVinculoId = tipoVinculoId;
	}

	public String getNomeEmpresa() {
		return nomeEmpresa;
	}

	public void setNomeEmpresa(String nomeEmpresa) {
		this.nomeEmpresa = nomeEmpresa;
	}
	
	public boolean isDiscente() {
		return tipoUsuario.equals(EnumTipoUsuario.DISCENTE);
	}
	
	public boolean isServidor() {
		return tipoUsuario.equals(EnumTipoUsuario.SERVIDOR);
	}
	
	public boolean hasVinculoSigaa() {
		return tipoUsuario != null && (tipoUsuario.equals(EnumTipoUsuario.DISCENTE) || tipoUsuario.equals(EnumTipoUsuario.SERVIDOR));
	}
	
	public boolean hasNotVinculoSigaa() {
		return tipoUsuario != null && (tipoUsuario.equals(EnumTipoUsuario.EMPRESA) || tipoUsuario.equals(EnumTipoUsuario.USUARIO_EXTERNO));
	}
}
