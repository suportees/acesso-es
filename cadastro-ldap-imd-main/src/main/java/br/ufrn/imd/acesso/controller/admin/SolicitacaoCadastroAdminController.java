package br.ufrn.imd.acesso.controller.admin;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.dto.UsuarioPermissaoDto;
import br.ufrn.imd.acesso.exceptions.RecursoNaoEncontradoException;
import br.ufrn.imd.acesso.model.SolicitacaoCadastroUsuario;
import br.ufrn.imd.acesso.services.PermissaoService;
import br.ufrn.imd.acesso.services.SolicitacaoCadastroUsuarioService;
import br.ufrn.imd.imdevframe.controller.AbstractController;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.model.Usuario;
import br.ufrn.imd.imdevframe.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/admin/solicitacoesAdmin")
public class SolicitacaoCadastroAdminController  extends AbstractController<SolicitacaoCadastroUsuario>{
	
	private static final String URL_LISTAR_SOLICITACOES_ADMIN = "/admin/solicitacoesAdmin/listar-admin";
	
	@Autowired
	protected SolicitacaoCadastroUsuarioService solicitacaoCadastroUsuarioService;

	@Autowired
	protected UsuarioService usuarioService;

	@Autowired
	protected PermissaoService permissaoService;
	
	public SolicitacaoCadastroAdminController() {
		this.setModuloName("admin");
	}
	
	/**Lista as solicitações de cadastro de usuario admin*/
	@GetMapping("/listar-admin")
	public ModelAndView listarSolicitacoesAdmin(HttpServletRequest http, RedirectAttributes ra) {
		ModelAndView modelAndView = new ModelAndView(URL_LISTAR_SOLICITACOES_ADMIN);
		modelAndView.addObject("solicitacaoLista", solicitacaoCadastroUsuarioService.findAllSolicitado());
		modelAndView.addObject("usuarioLista", solicitacaoCadastroUsuarioService.findAllUsuarios());
		return modelAndView;
	} 
	
	/**Aceita uma solicitação de cadastro de usuario admin*/
	@GetMapping("/aceitar")
	public ModelAndView aceitarSolicitacaoAdmin(@RequestParam Integer id, @RequestParam String papel, RedirectAttributes ra) {
        try {
			permissaoService.verificarPermissaoGestorParque(usuarioHelper.getUsuarioLogado(),papel);
			solicitacaoCadastroUsuarioService.aceitarSolicitacaoAdmin(id, papel);
			mensagemHelper.sucesso(ra, CodigoMensagem.ACEITOU_SOLICITACAO_ADMIN);
		}catch (NegocioException e){
			mensagemHelper.erro(ra,e.getMessage());
		}

		return new ModelAndView(new RedirectView(URL_LISTAR_SOLICITACOES_ADMIN, true));
	}

	/**Rejeita uma solicitação de cadastro de usuario admin*/
	
	@GetMapping("/rejeitar")
	@Modifying
	public ModelAndView rejeitarSolicitacaoAdmin(@RequestParam Integer id, RedirectAttributes ra) {
        try {
			permissaoService.verificarPermissaoRejeitarSolicitacaoAdmin(usuarioHelper.getUsuarioLogado());
			solicitacaoCadastroUsuarioService.rejeitarSolicitacaoAdmin(id);
			mensagemHelper.sucesso(ra, CodigoMensagem.REJEITOU_SOLICITACAO_ADMIN);
		} catch (NegocioException e) {
			mensagemHelper.erro(ra, e.getMessage());
		}
        return new ModelAndView(new RedirectView(URL_LISTAR_SOLICITACOES_ADMIN, true));
	}
	
	@GetMapping("/desativar-usuario/{id}")
	@Transactional
	public ModelAndView desativarUsuario(@PathVariable Integer id, RedirectAttributes ra) {
		try {
			Usuario usuario = usuarioService.findById(id).orElseThrow(RecursoNaoEncontradoException::new);
			permissaoService.verificarPermissaoGestorParque(usuarioHelper.getUsuarioLogado(),usuario);

			usuarioService.remover(id);
			mensagemHelper.sucesso(ra, CodigoMensagem.USUARIO_REMOVIDO);
		} catch (RecursoNaoEncontradoException e) {
			mensagemHelper.erro(ra,e.getMessage());
		}

		return new ModelAndView(new RedirectView(URL_LISTAR_SOLICITACOES_ADMIN, true));
	}
	
	@GetMapping("/editar/{id}")
	public ModelAndView editarUsuario(@PathVariable Integer id) {
		ModelAndView modelAndView = new ModelAndView("/admin/solicitacoesAdmin/form");
		Usuario usuario = usuarioService.findById(id).orElseThrow(RecursoNaoEncontradoException::new);
		
		modelAndView.addObject("usuario", usuario);
		modelAndView.addObject("papeis", usuario.getPermissoes());
		return modelAndView;
	}
	
	@PostMapping("/salvar")
	public ModelAndView salvar(UsuarioPermissaoDto usuario, BindingResult br, RedirectAttributes ra) {
		Usuario usuarioBuscado = usuarioService.findById(usuario.getId()).orElseThrow();
		usuarioBuscado.setPermissoes(usuario.getPermissoes());
		
		usuarioService.salvar(usuarioBuscado);
		mensagemHelper.sucesso(ra, "msg.salvar.sucesso");

		return new ModelAndView(new RedirectView(URL_LISTAR_SOLICITACOES_ADMIN, true));
	}
}
