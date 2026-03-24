package br.ufrn.imd.acesso.services;

import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.repository.CursoRepository;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.service.GenericService;
import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Serviço da entidade Curso
 *
 * @author Augusto
 */
@Service
public class CursoService extends GenericService<Curso> {

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    protected LdapAPIClient ldapApiClient;


    public void deleteByIdSinfo(Integer idCursoSinfo) {
        cursoRepository.deleteFisico(idCursoSinfo);
    }

    public List<Integer> findAllIds() {
        return cursoRepository.findAllIds();
    }

    public Curso findByIdSinfo(Integer idApi) {
        return cursoRepository.findByIdSinfoAndAtivoTrue(idApi);
    }
}
