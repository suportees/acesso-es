package br.ufrn.imd.acesso.controller.publico;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.commom.JsonConverter;
import br.ufrn.imd.acesso.dto.UsuarioDto;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastroUsuario;
import br.ufrn.imd.acesso.repository.UsuarioAdmRepository;
import br.ufrn.imd.acesso.services.SolicitacaoCadastroUsuarioService;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.model.Usuario;

@Controller
@RequestMapping("/")
@PropertySource("classpath:global.properties")
public class CadastroAdminController extends AbstractPublicController{
	
	@Autowired
	protected UsuarioAdmRepository usuarioAdmRepository;
	
	@Autowired
	protected SolicitacaoCadastroUsuarioService solicitacaoCadastroUsuarioService;

	/**
	 * Injeta o usuário para ser autenticado direto no framework
	 * @param usuario Usuário que acabou de fazer login pela API
	 */
    private void logarUsuario(Usuario usuario, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities());

		// 1. Obtain the SecurityContext
		SecurityContext sc = SecurityContextHolder.getContext();

		// 2. Set authentication in SecurityContextHolder for the current thread
		sc.setAuthentication(authToken);

		// 3. Get the HttpSession
		HttpSession session = request.getSession(true); // Get the session (create if not exists)

		// 4. Save the SecurityContext into the session
		// This is how Spring Security propagates the context across requests
		session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, sc);

		// System.out.println("User '" + usuario.getLogin() + "' logged in programmatically and context saved to session.");
    }
	
	@GetMapping("/cadastro-admin-api")
	public ModelAndView cadastroAdminApi(HttpServletRequest request, @RequestParam(value = "code", required=false) String code, Model modelo, RedirectAttributes ra)  {
	    HttpSession session = request.getSession(true);

	    Usuario usuario = apiClient.carregarUsuarioAPI(code);
	    Usuario usuarioBanco = usuarioAdmRepository.findUsuarioByLogin(usuario.getLogin());
	    ModelAndView modelAndView = new ModelAndView(getPath() + "/cadastro-admin-api");
	    
	    String urlRedirect = "/admin/usuarioAD/listar";
	    String json = JsonConverter.usuarioToJson(usuario);
	    session.setAttribute(USUARIO_LOGADO, json);
	    if (usuarioBanco != null && usuarioBanco.isAtivo()) {
	        logarUsuario(usuarioBanco, request);
	        modelAndView.setView(new RedirectView(urlRedirect, true));
	    } else {
	        SolicitacaoCadastroUsuario sc = solicitacaoCadastroUsuarioService.findSolicitacaoAtualByUsuarioLogin(usuario.getLogin());
	        modelAndView.setView(new RedirectView(PROCESSAR_LOGOUT, true));
	        
	        if (sc != null && sc.getStatus() == EnumStatusSolicitacao.SOLICITADO) {
	        	addMensagemLogout(ra, CodigoMensagem.SOLICITACAO_JA_EXISTE);
	        } else if (apiClient.verificarPossuiVinculoServidor(usuario)) {
	            modelAndView.setViewName(getPath() + "/cadastro-admin-api");
	            modelAndView.addObject(USUARIO, usuario);
        	}
        	else {
        		addMensagemLogout(ra, CodigoMensagem.NAO_POSSUI_VINCULO_SERVIDOR);
        		modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
    		}
        }
		modelo.addAttribute("code", code);
		return modelAndView;
	}
	
	/**Envia uma solicitação de cadastro ADMIN, decidir pela aceitação ou não do cadastro*/
	@PostMapping("/enviar-solicitacao-cadastro-admin")
	public ModelAndView enviarSolicitacaoCadastroAdmin(HttpServletRequest request, UsuarioDto usuario, BindingResult br, RedirectAttributes ra, Model model) {
		ModelAndView modelAndView;
		try {
			Usuario usuarioObj = usuarioConverter.fromDto(usuario);
			solicitacaoCadastroUsuarioService.criarSolicitacao(usuarioObj);
			modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
			addMensagemLogout(ra, CodigoMensagem.SOLICITACAO_ADMIN_ENVIADA, "info");
		} catch (NegocioException e) {
    		addMensagemLogout(ra, e.getMessage());
    		modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
		} 
		return modelAndView;
	}
	
	public String getPath(){
		return "public/cadastro-admin";
	}
}
