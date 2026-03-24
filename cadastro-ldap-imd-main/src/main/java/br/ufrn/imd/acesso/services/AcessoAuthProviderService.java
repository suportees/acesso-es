package br.ufrn.imd.acesso.services;

import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import br.ufrn.imd.imdevframe.model.Usuario;
import br.ufrn.imd.imdevframe.repository.UsuarioRepository;
import br.ufrn.imd.imdevframe.service.AuthProviderService;

@Component
public class AcessoAuthProviderService extends AuthProviderService{
	
	@Autowired
	UsuarioRepository usuarioRepository;
	
	/** Método de autenticação para usuario*/
    public Authentication authenticateUsuario(Authentication auth) throws AuthenticationException {    
    	String login = auth.getName();        
        Usuario usuario = usuarioRepository.findByLogin(login);
    	if (usuario != null) {
    		Collection<? extends GrantedAuthority> authorities = usuario.getPermissoes();
            return new UsernamePasswordAuthenticationToken(auth.getPrincipal(), null, authorities);
    	}
        throw new UsernameNotFoundException("Login e/ou Senha inválidos.");   
    }
	

}