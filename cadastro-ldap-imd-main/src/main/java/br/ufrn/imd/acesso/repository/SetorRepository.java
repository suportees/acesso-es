package br.ufrn.imd.acesso.repository;

import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.model.Setor;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

/**
 * 
 * @author Augusto
 *
 */
@Repository
public interface SetorRepository extends GenericRepository<Setor> {
	@Transactional
	@Modifying
	@Query(value = "UPDATE #{#entityName} SET ativo=false where id = ?1")
	void deleteById(Integer id);

	public Optional<Setor> findById(Integer id);

	@Transactional
	@Modifying
	@Query(value = "delete from Setor s where s.id = ?1")
	void deleteFisico(@Param("id") Integer id);

	@Query(value = "select s.id from Setor s")
	List<Integer> findAllIds();
	
	public List<Setor> findAllByAtivoTrueOrderByNomeAsc();
	
	@Query(value = "from Setor s where ativo = true and s.caminho = ?1 and s.nome = ?2")
    Setor findByCaminho(String caminho, String nome);
}
