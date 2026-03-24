package br.ufrn.imd.acesso.repository;

import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.imdevframe.model.Usuario;
import br.ufrn.imd.imdevframe.repository.UsuarioRepository;

/**
 * Repositório da classe Usuario
 * @author Augusto
 *
 */
@Repository
@Primary
public interface UsuarioAdmRepository extends UsuarioRepository {

	@Query(value = "select * from usuario where login = ?1", nativeQuery = true)
	public Usuario findUsuarioByLogin(String login);
	
	@Query(value = "select u from Usuario u where u.login = ?1 and u.ativo = true")
	public Usuario findByLogin(String login);
	
}
