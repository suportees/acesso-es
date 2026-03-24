package br.ufrn.imd.acesso.model;

import jakarta.persistence.*;

import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.utils.UsuarioADUtils;
import br.ufrn.imd.imdevframe.file.dtos.ArquivoDto;
import br.ufrn.imd.imdevframe.model.AbstractEntity;

/**
 * Entidade que representa uma solicitação de cadastro de discente, em que a solicitação precisa ser aprovada
 * @author Augusto
 *
 */
@Entity
@Table(name="solicitacao_cadastro")
public class SolicitacaoCadastro extends AbstractEntity{
	/**ID da entidade*/
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_SOLICITACAO_CADASTRO")
	@SequenceGenerator(name="SEQ_SOLICITACAO_CADASTRO", sequenceName="id_seq_solicitacao_cadastro", allocationSize=1)
	@Column(name="id_solicitacao_cadastro")
	private Integer id;
	
	@JoinColumn(name="id_usuario_ad")
	@OneToOne(fetch=FetchType.LAZY)
	private UsuarioAD usuarioAD;
	
	/**Campo para colocar alguma informação adicional na hora de solicitar o cadastro*/
	private String observacao;

	/**Em caso de o cadastro ser recusado, explica o motivo da rejeição*/
	@Column(length = 500)
	private String motivoRejeicao;

	@Column(name = "uuid_arquivo_identidade")
	private String uuidArquivoIdentidade;

	@Transient
	private ArquivoDto identidadeArquivo;

	@Column(name = "uuid_arquivo_comprovante")
	private String uuidArquivoComprovante;

	@Transient
	private ArquivoDto comprovanteArquivo;
	
	/**Status da solicitação*/
	@Enumerated(EnumType.STRING)
    @Column
	private EnumStatusSolicitacao status;
	
	/**Código que será incorporado ao link para a finalização do cadastro. Terá valor vazio caso a administração ainda não tenha verificado o status*/
	private String codigo;

	/**
	 * Os dados abaixo são os dados variáveis do usuário para serem preservados no histórico caso o usuário faça uma nova solicitação de cadastro e mude de vínculo
	 */

	@Column
	private String matricula;

	@Column
	private String curso;

	@Column
	private String nivel;

	@Column
	private String cargo;

	@Column
	private String dn;

	@Column
	private String nomeEmpresa;

	@JoinColumn(name="id_tipo_vinculo")
	@ManyToOne(fetch=FetchType.LAZY)
	private TipoVinculo tipoVinculo;
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public UsuarioAD getUsuarioAD() {
		return usuarioAD;
	}

	public void setUsuarioAD(UsuarioAD usuarioAD) {
		this.usuarioAD = usuarioAD;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}
	
	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getMotivoRejeicao() {
		return motivoRejeicao;
	}

	public void setMotivoRejeicao(String motivoRejeicao) {
		this.motivoRejeicao = motivoRejeicao;
	}
	
	public EnumStatusSolicitacao getStatus() {
		return status;
	}

	public void setStatus(EnumStatusSolicitacao status) {
		this.status = status;
	}

	public String getMatricula() {
		return matricula;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public String getCurso() {
		return curso;
	}

	public void setCurso(String curso) {
		this.curso = curso;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String cargo) {
		this.cargo = cargo;
	}

	public String getDn() {
		return dn;
	}

	public void setDn(String dn) {
		this.dn = dn;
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

	public String getNivelDescricao() {
		return UsuarioADUtils.getNivelDescricao(nivel);
	}

	public boolean isEmpresa() {
		return UsuarioADUtils.isEmpresa(tipoVinculo);
	}

	public String getCaminhoDn() {
		return UsuarioADUtils.getCaminhoDn(dn);
	}

	public String getUuidArquivoIdentidade() {
		return uuidArquivoIdentidade;
	}

	public void setUuidArquivoIdentidade(String uuidArquivoIdentidade) {
		this.uuidArquivoIdentidade = uuidArquivoIdentidade;
	}

	public ArquivoDto getIdentidadeArquivo() {
		return identidadeArquivo;
	}

	public void setIdentidadeArquivo(ArquivoDto identidadeArquivo) {
		this.identidadeArquivo = identidadeArquivo;
	}

	public String getUuidArquivoComprovante() {
		return uuidArquivoComprovante;
	}

	public void setUuidArquivoComprovante(String uuidArquivoComprovante) {
		this.uuidArquivoComprovante = uuidArquivoComprovante;
	}

	public ArquivoDto getComprovanteArquivo() {
		return comprovanteArquivo;
	}

	public void setComprovanteArquivo(ArquivoDto comprovanteArquivo) {
		this.comprovanteArquivo = comprovanteArquivo;
	}
}
