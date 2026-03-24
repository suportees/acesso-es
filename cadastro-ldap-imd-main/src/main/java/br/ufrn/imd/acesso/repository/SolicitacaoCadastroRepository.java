package br.ufrn.imd.acesso.repository;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

import java.util.List;

/**
 * Repositório da classe SolicitacaoCadastro
 * @author Augusto
 *
 */
@Repository
public interface SolicitacaoCadastroRepository extends GenericRepository<SolicitacaoCadastro> {

	@Transactional
	@Modifying
	@Query(value = "delete from SolicitacaoCadastro s where s.id = ?1")
	public void deleteFisico(Integer id);

	public SolicitacaoCadastro findByCodigoAndAtivoTrue(String codigo);

	@Query(value = "from SolicitacaoCadastro s where ativo = true and s.usuarioAD.login = ?1 and (s.status = 'AGUARDANDO' or s.status = 'SOLICITADO')")
	public SolicitacaoCadastro findSolicitacaoAtualByUsuarioADLogin(String login);
	
	@Query(value = "from SolicitacaoCadastro s where ativo = true and s.usuarioAD.cpf = ?1 and (s.status = 'AGUARDANDO' or s.status = 'SOLICITADO')")
	public SolicitacaoCadastro findSolicitacaoAtualByCpf(String cpf);
	
	@Query(value = "from SolicitacaoCadastro s where ativo = true and (s.usuarioAD.cpf = ?1 or s.usuarioAD.email = ?2) and (s.status = 'AGUARDANDO' or s.status = 'SOLICITADO')")
	public SolicitacaoCadastro findSolicitacaoAtualByCpfOuEmail(String cpf, String email);
	
	@Query(value = "select count(s) from SolicitacaoCadastro s where s.ativo = true and s.status = 'SOLICITADO'")
	public Integer countNotificacoesAtivas();

	@Query(value = "from SolicitacaoCadastro s where ativo = true and s.usuarioAD.idCurso = ?1 and (s.status = 'AGUARDANDO' or s.status = 'SOLICITADO')")
	public List<SolicitacaoCadastro> findPendentesByCursoIdApi(Integer idApi);

	@EntityGraph(type = EntityGraphType.FETCH, attributePaths = {"usuarioAD"})
	@Query(value = "select sc from SolicitacaoCadastro sc "
			+ "left join fetch sc.usuarioAD as usuario "
			+ "left join fetch usuario.tipoVinculo as tipo "
			+ "where (:status is null or sc.status = :status) "
			+ "and (:apenasEmpresas = false or tipo.tipoUsuario = 'EMPRESA') "
			+ "and (:query is null or :query = '' or (upper(usuario.nome) like concat('%',upper(:query),'%') or upper(usuario.login) like concat('%',upper(:query),'%'))) "
			+ "and sc.ativo = true "
			+ "order by sc.dataCriacao desc",
		countQuery = "select count(sc) from SolicitacaoCadastro sc left join sc.usuarioAD.tipoVinculo as tipo " +
			"where (:status is null or sc.status = :status) and (:apenasEmpresas = false or tipo.tipoUsuario = 'EMPRESA') and (:query is null or :query = '' " +
			"or (upper(sc.usuarioAD.nome) like concat('%',upper(:query),'%') or upper(sc.usuarioAD.login) like concat('%',upper(:query),'%'))) and sc.ativo = true ")
	public Page<SolicitacaoCadastro> buscaPaginada(@Param("query") String query, @Param("status") EnumStatusSolicitacao status, @Param("apenasEmpresas") boolean apenasEmpresas, Pageable pageable);
}
