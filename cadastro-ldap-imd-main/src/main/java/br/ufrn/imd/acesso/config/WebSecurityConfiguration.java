package br.ufrn.imd.acesso.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import br.ufrn.imd.acesso.enums.EnumPapel;
import br.ufrn.imd.imdevframe.config.WebSecurityConfigurationAbstract;
import br.ufrn.imd.imdevframe.service.AuthProviderService;

/**
 * @author Augusto
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfiguration extends WebSecurityConfigurationAbstract {

    @Autowired
    private AuthProviderService authProviderService;

	@Override
	protected AuthProviderService getAuthProvider() {
		return authProviderService;
	}

    @Override
    @Bean    
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth

                     // static resources
                    .requestMatchers("/img/**").permitAll().requestMatchers("/v2/**", "/js/**", "/css/**", "/assets/**", "/vendor/**").permitAll()

                    // metrics
                    .requestMatchers("/actuator/**").permitAll()

                    // secured paths
                    .requestMatchers("/admin/processar-form-configuracao").hasAnyAuthority(EnumPapel.ADMIN.getCodigo())
                    .requestMatchers("/admin/dados_configuracao/**").hasAnyAuthority(EnumPapel.ADMIN.getCodigo())
                    .requestMatchers("/admin/curso/**").hasAnyAuthority(EnumPapel.ADMIN.getCodigo())
                    .requestMatchers("/admin/tipoVinculo/**").hasAnyAuthority(EnumPapel.ADMIN.getCodigo())
                    .requestMatchers("/admin/setor/**").hasAnyAuthority(EnumPapel.ADMIN.getCodigo())
                    .requestMatchers("/admin/unidade/**").hasAnyAuthority(EnumPapel.ADMIN.getCodigo())
                    .requestMatchers("/admin/usuarioAD/**").hasAnyAuthority(EnumPapel.ADMIN.getCodigo(), EnumPapel.GESTOR_PARQUE.getCodigo())
                    .requestMatchers("/admin/solicitacoes/**").hasAnyAuthority(EnumPapel.ADMIN.getCodigo(), EnumPapel.GESTOR_PARQUE.getCodigo())
                    .requestMatchers("/admin/solicitacoesAdmin/listar-admin").hasAnyAuthority(EnumPapel.ADMIN.getCodigo(), EnumPapel.GESTOR_PARQUE.getCodigo())
                    .requestMatchers("/admin/solicitacoesAdmin/editar/**").hasAuthority(EnumPapel.ADMIN.getCodigo())
                    .requestMatchers("/admin/solicitacoesAdmin/**").hasAnyAuthority(EnumPapel.ADMIN.getCodigo(), EnumPapel.GESTOR_PARQUE.getCodigo())

                    .anyRequest().permitAll()

                );
        
		http.formLogin(formLogin -> formLogin.loginPage("/")
				.successForwardUrl(pageLoginSucess())
					.defaultSuccessUrl(pageLoginSucess(), true).permitAll()
						.failureHandler(new SimpleUrlAuthenticationFailureHandler("/")));

        return http.build();
    }


	@Override
	protected String pageLoginSucess() {
		return "/admin/index";
	}

	@Override
	protected String pageLogoutSucess() {
		return "/";
	}


}