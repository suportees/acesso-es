package br.ufrn.imd.acesso.controller.admin;

import java.time.LocalDate;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import br.ufrn.imd.acesso.services.DadosConfiguracaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.enums.EnumPapel;
import br.ufrn.imd.acesso.exceptions.RecursoNaoEncontradoException;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.services.PermissaoService;
import br.ufrn.imd.acesso.services.SolicitacaoCadastroService;
import br.ufrn.imd.acesso.services.UsuarioADService;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.helper.MensagemHelper;

@Controller
@RequestMapping("/admin/usuarioAD")
@PropertySource("classpath:global.properties")
public class UsuarioADController{
	
	private static final String COUNT_NOTIFICACOES = "countNotificacoes";

	@Autowired
	protected LdapAPIClient ldapApiClient;

	@Autowired
	protected MensagemHelper mensagemHelper;

	@Autowired
	protected DadosConfiguracaoService dadosConfiguracaoService;

	@Autowired
	protected UsuarioADService usuarioADService;
	
	@Autowired
	protected SolicitacaoCadastroService solicitacaoCadastroService;

	@Autowired 
	protected PermissaoService permissaoService;
	
	@GetMapping("/validar-ou")
	public ResponseEntity<Map<String, String>> validarCaminhoOU(@RequestParam String caminho, RedirectAttributes ra) {
		return ResponseEntity.ok(ldapApiClient.statusValidarCaminhoOU(caminho));
	}
	
	@GetMapping("/listar")
	public ModelAndView buscaPaginadaUsuarioAD(HttpServletRequest request, @RequestParam(name="q", required=false) String query, @PageableDefault(value = 10) Pageable pageable,Model model) {
		if(request.getSession().getAttribute(COUNT_NOTIFICACOES) == null) {
			Integer countNotificacoes = solicitacaoCadastroService.countNotificacoesAtivas();
			request.getSession().setAttribute(COUNT_NOTIFICACOES, countNotificacoes);

			LocalDate dataExpiracao = dadosConfiguracaoService.getDataExpiracaoFromService();
			if(permissaoService.temPermissao(EnumPapel.ADMIN.getCodigo()) && dataExpiracao != null && dataExpiracao.isBefore(LocalDate.now().plusDays(30))){
				mensagemHelper.informacao(model, CodigoMensagem.AVISO_ALTERAR_DATA);
			}
		}
		boolean apenasEmpresas = !permissaoService.temPermissao(EnumPapel.ADMIN.getCodigo());
		Page<UsuarioAD> usuarioADPage = usuarioADService.buscaPaginada(query, apenasEmpresas, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
		ModelAndView modelAndView = new ModelAndView("admin/usuarioAD/listar");
		modelAndView.addObject("usuarioADPage", usuarioADPage);
		return modelAndView;
	}

	/**Edita o email do usuário*/
	@PostMapping("/email/editar")
	public ModelAndView editarEmail(@RequestParam Integer id, @RequestParam String email, @RequestParam(value = "dn") String dn, RedirectAttributes ra) {
		ModelAndView modelAndView = new ModelAndView(new RedirectView("/admin/usuarioAD/listar", true));
		UsuarioAD usuarioAD = usuarioADService.findById(id).orElseThrow(RecursoNaoEncontradoException::new);
		permissaoService.verificarPermissaoAcessarUsuarioAD(usuarioAD);
		UsuarioAD usuarioADComMesmoEmail = usuarioADService.findByEmail(email);
		if(usuarioADComMesmoEmail == null) {
			usuarioAD.setEmail(email);
			try {
				ldapApiClient.alterarEmailUsuarioAD(dn, email);
				usuarioADService.salvar(usuarioAD);
				mensagemHelper.sucesso(ra,  CodigoMensagem.EMAIL_ALTERADO);
			} catch (NegocioException e) {
				mensagemHelper.erro(ra, e.getMessage());
			}
		}
		else {
			mensagemHelper.erro(ra, CodigoMensagem.EMAIL_REPETIDO);
		}
		return modelAndView;
	}
}
