package br.ufrn.imd.acesso.repository;

import java.util.List;

import jakarta.transaction.Transactional;

import br.ufrn.imd.imdevframe.model.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastroUsuario;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

@Repository
public interface SolicitacaoCadastroUsuarioRepository extends GenericRepository<SolicitacaoCadastroUsuario>{ 
	@Transactional
	@Modifying
	@Query(value = "delete from SolicitacaoCadastroUsuario s where s.id = ?1")
	void deleteFisico(Integer id);

	SolicitacaoCadastroUsuario findByCodigoAndAtivoTrue(String codigo);
    
	@Query(value = "from SolicitacaoCadastroUsuario s where ativo = true and s.usuario.login = ?1 and (s.status = 'AGUARDANDO' or s.status = 'SOLICITADO' or s.status = 'FINALIZADO')")
	SolicitacaoCadastroUsuario findSolicitacaoAtualByUsuarioLogin(String login);
  
	List<SolicitacaoCadastroUsuario> findAllByAtivoTrueOrderByDataCriacaoDesc();

	@EntityGraph(value = "SolicitacaoCadastroUsuario.withUsuario", type = EntityGraph.EntityGraphType.FETCH)
	List<SolicitacaoCadastroUsuario> findAllByStatusAndAtivoTrueOrderByDataCriacaoDesc(EnumStatusSolicitacao status);


	@Query(value = "SELECT u FROM Usuario u WHERE u.ativo = true")
	List<Usuario> findAllUsuarios();
}
