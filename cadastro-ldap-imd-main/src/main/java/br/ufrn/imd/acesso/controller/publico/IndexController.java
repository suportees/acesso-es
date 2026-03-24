package br.ufrn.imd.acesso.controller.publico;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import br.ufrn.imd.imdevframe.helper.UsuarioHelper;

@Controller
@RequestMapping("/")
@PropertySource("classpath:global.properties")
public class IndexController extends AbstractPublicController{
	
	@Autowired
	private UsuarioHelper usuarioHelper;
	
	/** Tela inicial do sistema */
	@GetMapping("/")
	public ModelAndView index(HttpServletRequest request) {
		HttpSession session = request.getSession(true);
		ModelAndView modelAndView = new ModelAndView("index");
		if(session.getAttribute(USUARIO_LOGADO) != null) {
			modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
		}
		return modelAndView;
	}
	
	@GetMapping(PROCESSAR_LOGOUT)
	public String processarLogout (HttpServletRequest request, Model model, HttpServletResponse response) {
		StringBuilder urlBuilder = new StringBuilder(urlSistema + "/redirect-login");
		if (model.getAttribute("codigoMensagem") != null) {
			urlBuilder.append("?mensagem=" + model.getAttribute("codigoMensagem"));
			if (model.getAttribute("tipoMensagem") != null) {
				urlBuilder.append(";" + model.getAttribute("tipoMensagem"));
				if (model.getAttribute("args") != null) {
				    urlBuilder.append(";" + model.getAttribute("args"));
				}
			}
		}

	    SecurityContextHolder.clearContext();
	    usuarioHelper.setUsuarioLogado(null);
	    HttpSession session = request.getSession(false);
	    if (session != null) {
	        session.invalidate();
	    }
	    String urlRedirectLogin = urlAutenticacao+"authz-server/j_spring_cas_security_logout?service="+urlBuilder.toString();
	   
	    return "redirect:"+urlRedirectLogin;
	}
	
	// Após ser executado o logout, redireciona para a tela de login passando a mensagem correta
	@GetMapping("/redirect-login")
	public String redirectLogin(HttpServletRequest req, Model model, RedirectAttributes ra, @RequestParam(name = "mensagem", required=false) String mensagem) {
		if(mensagem != null && !mensagem.isEmpty()) {
			String[] params = mensagem.split(";");
			String codigoMensagem = params[0];
			String tipoMensagem = params.length >= 2 ? params[1] : "";
			String args = params.length >= 3 ? params[2] : null;
			if(!codigoMensagem.isEmpty()) {
				switch(tipoMensagem) {
					case "cuidado": mensagemHelper.cuidado(ra, codigoMensagem, args);
						break;
					case "erro": mensagemHelper.erro(ra, codigoMensagem, args);
						break;
					case "info": mensagemHelper.informacao(ra, codigoMensagem, args);
						break;
					default: mensagemHelper.cuidado(ra, codigoMensagem, args);
				}
			}
		}
		return "redirect:/";
	}
}
