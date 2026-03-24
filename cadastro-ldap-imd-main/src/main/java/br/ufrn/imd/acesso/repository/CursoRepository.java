package br.ufrn.imd.acesso.repository;

import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

/**
 * Repositório da classe Curso
 * @author Augusto
 *
 */
@Repository
public interface CursoRepository extends GenericRepository<Curso> {
	@Transactional
	@Modifying
	@Query(value = "UPDATE #{#entityName} SET ativo=false where id = ?1")
	void deleteById(Integer id);
	
	public Curso findByIdSinfoAndAtivoTrue(Integer idSinfo);
	
	@Transactional
	@Modifying
	@Query(value = "delete from Curso c where c.idSinfo = ?1")
	void deleteFisico(@Param("idSinfo") Integer idSinfo);
	
	@Query(value = "select c.idSinfo from Curso c")
	List<Integer> findAllIds();
}
