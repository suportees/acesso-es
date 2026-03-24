package br.ufrn.imd.acesso.controller.admin;

import jakarta.validation.Valid;

import br.ufrn.imd.acesso.converter.UnidadeConverter;
import br.ufrn.imd.acesso.dto.UnidadeDto;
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
import br.ufrn.imd.acesso.model.Unidade;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.services.UnidadeService;
import br.ufrn.imd.imdevframe.controller.AbstractController;
import br.ufrn.imd.imdevframe.exception.NegocioException;

/**
 * Controller que gerencia os views de Unidade
 * @author Augusto
 *
 */
@Controller
@RequestMapping("/admin/unidade")
public class UnidadeController extends AbstractController<Unidade> {
	
	@Autowired
	public UnidadeService unidadeService;
	
	@Autowired
	public LdapAPIClient ldapAPIClient;

	@Autowired
	public UnidadeConverter converter;

	public UnidadeController() {
		this.setModuloName("admin");
	}
	
	@Override
	public ModelAndView form(Model modelo) throws InstantiationException, IllegalAccessException {
		ModelAndView modelAndView = new ModelAndView(getURLFormPadrao());
		Unidade unidade = new Unidade();
		modelAndView.addObject("unidade", unidade);
		return modelAndView;
	}
	@PostMapping("/salvar")
	public ModelAndView salvar(@Valid UnidadeDto unidade, BindingResult br, RedirectAttributes ra) {
		ModelAndView modelAndView = new ModelAndView(new RedirectView("/admin/" + getPath() + URL_LISTAR_PADRAO, true));
		try {
			Integer id = unidade.getId() == null ? 0 : unidade.getId();
			
			ldapAPIClient.criarUO(unidade.getCaminho());
			unidadeService.salvar(converter.fromDto(unidade));
			
			if (id != null && id > 0)
				mensagemHelper.sucesso(ra, "msg.editar.sucesso");
			else {
				mensagemHelper.sucesso(ra, "msg.salvar.sucesso");
			}
		} catch (NegocioException e) {
			mensagemHelper.erro(ra, CodigoMensagem.OU_INEXISTENTE);
		}
		return modelAndView;
	}
}
