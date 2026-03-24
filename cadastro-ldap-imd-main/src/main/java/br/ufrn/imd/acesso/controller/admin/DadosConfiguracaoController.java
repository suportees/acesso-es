package br.ufrn.imd.acesso.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.converter.DadosConfiguracaoConverter;
import br.ufrn.imd.acesso.dto.DadosConfiguracaoDto;
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.services.DadosConfiguracaoService;
import br.ufrn.imd.imdevframe.controller.AbstractController;
import br.ufrn.imd.imdevframe.exception.NegocioException;

@Controller
@RequestMapping("/admin/dados_configuracao")

public class DadosConfiguracaoController extends AbstractController<DadosConfiguracao> {

	@Autowired
	protected LdapAPIClient ldapApiClient;
	
	@Autowired
	protected DadosConfiguracaoConverter dadosConfiguracaoConverter;
		
	public DadosConfiguracaoController() {
		this.setModuloName("admin");
	}
	
	/**Redireciona para o formulário de modificação da data do fim do semestre, usado para indexar a data de expiração da senha dos novos usuarioADs cadastrados*/
	@Override
	public ModelAndView form(Model modelo) {
		ModelAndView modelAndView = new ModelAndView(getURLFormPadrao());
		DadosConfiguracao dados = ((DadosConfiguracaoService)service).getDados();
		if(dados == null)
			dados = new DadosConfiguracao();
		modelAndView.addObject("dadosConfiguracao", dados);

		return modelAndView;
	}
	
	/**Procede com a atualização da data do fim de semestre*/
	@PostMapping("/processar-form-configuracao")
	public ModelAndView processarFormDadosConfiguracao(DadosConfiguracaoDto dadosConfiguracao, BindingResult br, RedirectAttributes ra, Model model) {
		DadosConfiguracao dadosConfiguracaoModel = dadosConfiguracaoConverter.toModel(dadosConfiguracao);
		ModelAndView modelAndView;
		modelAndView = new ModelAndView(new RedirectView("/"+getURLFormPadrao(), true));
		try {
			ldapApiClient.validarCaminho(dadosConfiguracaoModel.getCaminho());
			((DadosConfiguracaoService)service).salvarOuAtualizar(dadosConfiguracaoModel);
			mensagemHelper.sucesso(ra, CodigoMensagem.DADOS_CONFIGURACAO_ATUALIZADOS);
		} catch (NegocioException e) {
			mensagemHelper.erro(ra, e.getMessage());
		}
		return modelAndView;
	}
	
	@Override
	protected String getPath() {
		return "dados_configuracao";
	}
	
}
