package br.ufrn.imd.acesso.config;

import java.io.IOException;
import java.util.Base64;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ActuatorMetricSecurityFilter implements Filter{
	@Value("${basic.authentication.user.name}")
	String basicUser;

	@Value("${basic.authentication.user.password}")
	String basicPassword;
	
	@Override
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest) servletRequest;
		String requestURI = request.getRequestURI();
		
		if(requestURI.startsWith(request.getContextPath()+"/actuator") && ! isBasicAuthValida(request) ){
			return; 
		}
		chain.doFilter(servletRequest, servletResponse);
	}

    private boolean isBasicAuthValida(HttpServletRequest request) {
        try {
            String headerAuth = request.getHeader("Authorization");
            String basicHeader = "";
            if (headerAuth != null && headerAuth.startsWith("Basic ")) {
                basicHeader = headerAuth.substring(6);

                String[] decodedCredentials = new String(Base64.getDecoder().decode(basicHeader)).split(":");

                if (decodedCredentials[0].equals(basicUser) && decodedCredentials[1].equals(basicPassword))
                    return true;
            }

            return false;
        }catch (Exception ex){
            return false;
        }
    }
}
