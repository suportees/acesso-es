package br.ufrn.imd.acesso.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.model.Unidade;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

/**
 * 
 * @author Augusto
 *
 */
@Repository
public interface UnidadeRepository  extends GenericRepository<Unidade>{
	
	public List<Unidade> findAllByAtivoTrueOrderByNomeAsc();
	
	@Query(value = "from Unidade u where ativo = true and u.caminho = ?1 and u.nome = ?2")
    Unidade findByCaminho(String caminho, String nome);
}
