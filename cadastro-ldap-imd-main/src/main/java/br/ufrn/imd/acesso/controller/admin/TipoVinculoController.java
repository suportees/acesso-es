package br.ufrn.imd.acesso.controller.admin;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.converter.TipoVinculoConverter;
import br.ufrn.imd.acesso.dto.TipoVinculoDto;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.services.TipoVinculoService;
import br.ufrn.imd.imdevframe.controller.AbstractController;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import jakarta.validation.Valid;

/**
 * Controller que gerencia os views de tipoVinculo
 */
@Controller
@RequestMapping("/admin/tipoVinculo")
public class TipoVinculoController extends AbstractController<TipoVinculo> {
	
	@Autowired
	public LdapAPIClient ldapAPIClient;
	
	@Autowired
	public TipoVinculoConverter converter;

	public TipoVinculoController() {
		this.setModuloName("admin");
	}

	@Override
	public ModelAndView form(Model modelo) throws InstantiationException, IllegalAccessException {
		ModelAndView modelAndView = new ModelAndView(getURLFormPadrao());
		TipoVinculo tipoVinculo = new TipoVinculo();
		modelAndView.addObject("tipoVinculo", tipoVinculo);
		return modelAndView;
	}

	@PostMapping("/salvar")
	public ModelAndView salvar(@Valid TipoVinculoDto tipoVinculo, BindingResult br, RedirectAttributes ra) {
		ModelAndView modelAndView = new ModelAndView(new RedirectView("/admin/" + getPath() + URL_LISTAR_PADRAO, true));
		try {
			Integer id = tipoVinculo.getId() == null ? 0 : tipoVinculo.getId();
			if(!tipoVinculo.getTipoUsuario().equals(EnumTipoUsuario.DISCENTE) && !tipoVinculo.getTipoUsuario().equals(EnumTipoUsuario.SERVIDOR)) {
				ldapAPIClient.criarUO(tipoVinculo.getCaminho());
			}
			((TipoVinculoService)service).salvar(converter.fromDto(tipoVinculo));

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
