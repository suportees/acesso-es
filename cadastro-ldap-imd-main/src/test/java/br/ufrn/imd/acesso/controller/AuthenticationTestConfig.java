package br.ufrn.imd.acesso.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import br.ufrn.imd.acesso.enums.EnumPapel;
import br.ufrn.imd.imdevframe.model.Papel;
import br.ufrn.imd.imdevframe.model.Usuario;

@TestConfiguration
public class AuthenticationTestConfig {

	public static Usuario gestorParqueUser;

	public static Usuario adminUser;

	@Bean
	@Primary
	public UserDetailsService userDetailsService() {
		adminUser = new Usuario();
		adminUser.setLogin("adminTest");
		adminUser.setSenha("1233456");
		adminUser.setAtivo(true);
		adminUser.getPessoa().setNome("Usuario Admin");
		adminUser.setPermissoes(List.of(new Papel(1, EnumPapel.ADMIN.getCodigo())));

		gestorParqueUser = new Usuario();
		gestorParqueUser.setLogin("gestorParqueTest");
		gestorParqueUser.setSenha("1233456");
		gestorParqueUser.setAtivo(true);
		gestorParqueUser.getPessoa().setNome("Usuario Gestor Parque");
		gestorParqueUser.setPermissoes(List.of(new Papel(2, EnumPapel.GESTOR_PARQUE.getCodigo())));
		return new InMemoryUserDetailsManager(Arrays.asList(gestorParqueUser));
	}

	public static Usuario getAdminUser() {
		return adminUser;
	}

	public static Usuario getGestorParqueUser() {
		return gestorParqueUser;
	}
}
