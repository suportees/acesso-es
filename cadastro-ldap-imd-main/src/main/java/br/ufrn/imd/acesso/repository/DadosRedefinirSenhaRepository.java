package br.ufrn.imd.acesso.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.model.DadosRedefinirSenha;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

/**
 * 
 * @author Augusto
 *
 */
@Repository
public interface DadosRedefinirSenhaRepository extends GenericRepository<DadosRedefinirSenha> {
	
	public DadosRedefinirSenha findByEmailAndRedefiniuSenhaFalseAndAtivoTrue(String email);
	
	public DadosRedefinirSenha findByCodigoAndRedefiniuSenhaFalseAndAtivoTrue(String codigo);
	
	public Optional<DadosRedefinirSenha> findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse(String dn);
}
