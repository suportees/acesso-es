package br.ufrn.imd.acesso.repository;

import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

@Repository
public interface TipoVinculoRepository extends GenericRepository<TipoVinculo>{

    @Transactional
    @Modifying
    @Query(value = "UPDATE #{#entityName} SET ativo=false where id = ?1")
    void deleteById(Integer id);

    public Optional<TipoVinculo> findById(Integer id);

    @Override
    @Query(value = "from TipoVinculo t where t.ativo = true order by case WHEN tipoUsuario = 'DISCENTE' THEN 0 WHEN tipoUsuario = 'SERVIDOR' THEN 0 else 1 END")
    public List<TipoVinculo> findAll();
    
    @Transactional
    @Modifying
    @Query(value = "delete from TipoVinculo t where t.id = ?1")
    void deleteFisico(@Param("id") Integer id);

    @Query(value = "select t.id from TipoVinculo t")
    List<Integer> findAllIds();

    public List<TipoVinculo> findAllByAtivoTrueOrderByNomeAsc();
    
    @Query(value = "from TipoVinculo t where ativo = true and t.caminho = ?1 and t.nome = ?2")
    public TipoVinculo findByCaminho(String caminho, String nome);
    
    @Query(value = "from TipoVinculo t where t.tipoUsuario = 'SERVIDOR'")
    public TipoVinculo getTipoServidor();
    
    @Query(value = "from TipoVinculo t where t.tipoUsuario = 'DISCENTE'")
    public TipoVinculo getTipoDiscente();

    @Query(value="from TipoVinculo t where t.tipoUsuario != 'SERVIDOR' and t.tipoUsuario != 'DISCENTE'")
	public List<TipoVinculo> findAllExternos();
}
