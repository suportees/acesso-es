package br.ufrn.imd.acesso.controller.admin;

import jakarta.validation.Valid;

import br.ufrn.imd.acesso.converter.SetorConverter;
import br.ufrn.imd.acesso.dto.SetorDto;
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
import br.ufrn.imd.acesso.model.Setor;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.services.SetorService;
import br.ufrn.imd.imdevframe.controller.AbstractController;
import br.ufrn.imd.imdevframe.exception.NegocioException;

/**
 * Controller que gerencia os views de Setor
 * @author Augusto
 *
 */
@Controller
@RequestMapping("/admin/setor")
public class SetorController extends AbstractController<Setor> {

	@Autowired
	public SetorService setorService;
	
	@Autowired
	private LdapAPIClient ldapAPIClient;

	@Autowired
	private SetorConverter converter;

	public SetorController() {
		this.setModuloName("admin");
	}

	@Override
	public ModelAndView form(Model modelo) throws InstantiationException, IllegalAccessException {
		ModelAndView modelAndView = new ModelAndView(getURLFormPadrao());
		Setor setor = new Setor();
		modelAndView.addObject("setor", setor);
		return modelAndView;
	}

	@PostMapping("/salvar")
	public ModelAndView salvar(@Valid SetorDto setor, BindingResult br, RedirectAttributes ra) {
		ModelAndView modelAndView = new ModelAndView(new RedirectView("/admin/" + getPath() + URL_LISTAR_PADRAO, true));
		try {
			Integer id = setor.getId() == null ? 0 : setor.getId();

			ldapAPIClient.criarUO(setor.getCaminho());
			setorService.salvar(converter.fromDto(setor));
			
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
