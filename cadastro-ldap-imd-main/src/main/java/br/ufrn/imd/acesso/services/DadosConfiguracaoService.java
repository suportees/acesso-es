package br.ufrn.imd.acesso.services;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.repository.DadosConfiguracaoRepository;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.service.GenericService;
/**
 * Serviço da entidade DadosConfiguracao
 * @author Augusto
 *
 */
@Service
public class DadosConfiguracaoService extends GenericService<DadosConfiguracao> {
	@Autowired
	private DadosConfiguracaoRepository dadosConfiguracaoRepository;
	
	/**Retorna um valor único do dado que representa a dada do fim do semestre*/
	public DadosConfiguracao getDados() {
		return dadosConfiguracaoRepository.getDados();
	}

	public LocalDate getDataExpiracaoFromService() {
		DadosConfiguracao conf = getDados();
		if(conf != null){
			java.sql.Date dataExpiracaoDate = (java.sql.Date) conf.getDataExpiracao();
			if (dataExpiracaoDate != null) {
				java.util.Date utilDate = new java.util.Date(dataExpiracaoDate.getTime());
				return utilDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
			}
		}
		return null;
	}
	
	public DadosConfiguracao salvarOuAtualizar(DadosConfiguracao obj) throws NegocioException{
		if(obj.getId() != null && obj.getId() > 1) {
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
		if(new Date().after(obj.getDataExpiracao())) {
			throw new NegocioException(CodigoMensagem.DATA_EXPIRACAO_INVALIDA);
		}
		return super.salvar(obj);
	}
}
