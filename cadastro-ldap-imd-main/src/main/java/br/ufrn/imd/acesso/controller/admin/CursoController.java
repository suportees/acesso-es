package br.ufrn.imd.acesso.controller.admin;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.services.CursoService;
import br.ufrn.imd.acesso.services.SolicitacaoCadastroService;
import br.ufrn.imd.imdevframe.controller.AbstractController;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/admin/curso")
@PropertySource("classpath:global.properties")
public class CursoController extends AbstractController<Curso>{
	
	private static final String URL_LISTAR_CURSO = "/admin/curso/listar";

	@Autowired
	protected CursoService cursoService;

	@Autowired
	protected SolicitacaoCadastroService solicitacaoCadastroService;

	@Autowired
	protected SinfoAPIClient sinfoAPIClient;
	
	public CursoController() {
		this.setModuloName("admin");
	}
	
	/**Ativa um curso, o que significa que ele estará elegível para cadastro de alunos no AD*/
	@PostMapping("/ativar")
	public ModelAndView ativarCurso(@RequestParam Integer id, @RequestParam String nome, @RequestParam String nivel, @RequestParam String caminho, RedirectAttributes ra) {
		try {
			solicitacaoCadastroService.ativar(id, nome, nivel, caminho);
			mensagemHelper.sucesso(ra, CodigoMensagem.CURSO_LIBERADO_SUCESSO);
		} catch (NegocioException e) {
			mensagemHelper.erro(ra, e.getMessage());
		}
		return new ModelAndView(new RedirectView(URL_LISTAR_CURSO, true));
	}

	/**Lista us cursos disponíveis na unidade do IMD*/
	@Override
	public ModelAndView listar() {
		ModelAndView modelAndView = new ModelAndView(URL_LISTAR_CURSO);
		modelAndView.addObject("cursoLista", sinfoAPIClient.listarSincronizado());
		return modelAndView;
	}

	/**Desativa um curso, o que significa que ele não estará mais elegível para cadastro de alunos no AD*/
	@GetMapping("/desativar")
	@Modifying
	public ModelAndView desativarCurso(@RequestParam Integer id, RedirectAttributes ra) {
		cursoService.deleteByIdSinfo(id);
		mensagemHelper.sucesso(ra, CodigoMensagem.CURSO_BLOQUEADO_SUCESSO);
		return new ModelAndView(new RedirectView(URL_LISTAR_CURSO, true));
	}
}
