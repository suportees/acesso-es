package br.ufrn.imd.acesso.repository;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

/**
 * Repositório da classe UsuarioAD
 * @author Augusto
 *
 */
@Repository
public interface UsuarioADRepository extends GenericRepository<UsuarioAD> {
	@Transactional
	@Modifying
	@Query(value = "delete from UsuarioAD uad where uad.id = ?1")
	void deleteFisico(@Param("id") Integer id);

	public UsuarioAD findByLogin(String login);
	
	public UsuarioAD findByIdApi(Integer idApi);

	public UsuarioAD findByEmail(String email);
	
	@Query(value = "select u from UsuarioAD u "
			+ "left join fetch u.tipoVinculo as tipo "
			+ "where u.ativo = true "
			+ "and u.finalizouCadastro = true "
			+ "and (:apenasEmpresas = false or tipo.tipoUsuario = 'EMPRESA') " 
			+ "order by u.dataCriacao desc",
			countQuery = "select count(u) from UsuarioAD u left join u.tipoVinculo as tipo where u.ativo = true and u.finalizouCadastro = true and (:apenasEmpresas = false or tipo.tipoUsuario = 'EMPRESA')")
	public Page<UsuarioAD> findAllByIsEmpresaAndAtivoTrueAndFinalizouCadastroTrueOrderByDataCriacaoDesc(boolean apenasEmpresas, Pageable pageable);
	
	@Query("select u from UsuarioAD u "
			+"left join u.tipoVinculo as tipo "
			+ "where (upper(u.nome) like concat('%',upper(:query),'%') or upper(u.login) like concat('%',upper(:query),'%')) "
			+ "and u.finalizouCadastro = true "
			+ "and (:apenasEmpresas = false or tipo.tipoUsuario = 'EMPRESA') " 
			+ "and u.ativo = true")
	public Page<UsuarioAD> buscaPaginada(String query, boolean apenasEmpresas, Pageable pageable);	
	
	@Query(value = "from UsuarioAD uad where ativo = true and uad.cpf = ?1")
	public UsuarioAD findByCPF(String cpf);

	public boolean existsByEmailAndFinalizouCadastroTrue(String email);

	public boolean existsByCpfAndFinalizouCadastroTrue(String cpf);
}

