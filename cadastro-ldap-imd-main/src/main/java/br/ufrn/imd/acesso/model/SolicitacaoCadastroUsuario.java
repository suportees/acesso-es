package br.ufrn.imd.acesso.model;


import jakarta.persistence.*;

import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.imdevframe.model.AbstractEntity;
import br.ufrn.imd.imdevframe.model.Usuario;

/**
 * Entidade que representa uma solicitação de cadastro de discente, em que a solicitação precisa ser aprovada
 * @author Raquel
 *
 */
@Entity
@NamedEntityGraph(
		name = "SolicitacaoCadastroUsuario.withUsuario",
		attributeNodes = {
			@NamedAttributeNode(value = "usuario", subgraph = "usuario"),
		},
		subgraphs = {
				@NamedSubgraph(name = "usuario", attributeNodes = @NamedAttributeNode(value = "pessoa")),
				@NamedSubgraph(name = "usuario", attributeNodes = @NamedAttributeNode(value = "permissoes"))
				/* @NamedSubgraph(name = "usuario", attributeNodes = @NamedAttributeNode(value = "avatar")) */
		}
)
@Table(name="solicitacao_cadastro_usuario")
public class SolicitacaoCadastroUsuario extends AbstractEntity{
	/**ID da entidade*/
	@Id
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="SEQ_SOLICITACAO_CADASTRO_USUARIO")
	@SequenceGenerator(name="SEQ_SOLICITACAO_CADASTRO_USUARIO", sequenceName="id_seq_solicitacao_cadastro_usuario", allocationSize=1)
	@Column(name="id_solicitacao_cadastro_usuario")
	private Integer id;
	
	/**Status da solicitação*/
	@Enumerated(EnumType.STRING)
    @Column
	private EnumStatusSolicitacao status;
	    
	@JoinColumn(name="id_usuario")
	@ManyToOne(fetch=FetchType.LAZY)
	private Usuario usuario;
		
	/**Código que será incorporado ao link para a finalização do cadastro. Terá valor vazio caso a administração ainda não tenha verificado o status*/
	private String codigo;
	
	/**Caminho em que será cadastrado o discente*/
	private String caminho;
	
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public EnumStatusSolicitacao getStatus() {
		return status;
	}

	public void setStatus(EnumStatusSolicitacao status) {
		this.status = status;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
	
	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	
	public String getCaminho() {
		return caminho;
	}

	public void setCaminho(String caminho) {
		this.caminho = caminho;
	}

	
	
	
}
