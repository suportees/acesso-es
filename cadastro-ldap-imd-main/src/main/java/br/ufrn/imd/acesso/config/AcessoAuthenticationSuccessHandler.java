/**
 * 
 */
package br.ufrn.imd.acesso.config;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import br.ufrn.imd.imdevframe.model.Usuario;
import br.ufrn.imd.imdevframe.service.LogAcessoService;
import br.ufrn.imd.imdevframe.service.UsuarioService;

/**
 * @author André Santiago
 *
 */
@Component
public class AcessoAuthenticationSuccessHandler implements AuthenticationSuccessHandler{
	
	private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();
	
	@Autowired
	private UsuarioService usuarioRepository;
	
	@Autowired
	private LogAcessoService logAcessoService;
	
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {	
    	String login = authentication.getName();
        Usuario usuario = usuarioRepository.findByLogin(login);
        request.getSession().setAttribute("usuarioLogado", usuario);
        logAcessoService.criarLog(usuario);
		redirectStrategy.sendRedirect(request, response, "/admin/usuarioAD/listar");
	}
}
