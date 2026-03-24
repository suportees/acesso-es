package br.ufrn.imd.acesso.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

/**
 * Repositório da classe DadosConfiguracao
 * @author Augusto
 *
 */
@Repository
public interface DadosConfiguracaoRepository extends GenericRepository<DadosConfiguracao> {

	@Query("select d from DadosConfiguracao d where d.ativo = true")
	public DadosConfiguracao getDados();
}
