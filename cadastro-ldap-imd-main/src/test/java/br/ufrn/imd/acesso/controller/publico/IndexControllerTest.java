package br.ufrn.imd.acesso.controller.publico;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.imdevframe.model.Mensagem;

@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
class IndexControllerTest extends GenericControllerTest{
	
	@InjectMocks
	private IndexController indexController;
	
	private static final String PROCESSAR_LOGOUT = "/processar-logout";

	@BeforeEach
	void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
		initData();
	}
	
	//=========================================================================
	//Testes em index (/index)
	//=========================================================================
	
	@Test
	void indexTest() throws Exception {	
		MockHttpSession sessionMock = new MockHttpSession();
		mockMvc.perform(MockMvcRequestBuilders.get("/")
			.session(sessionMock)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("index"))
			.andReturn();
	}
	
	//=========================================================================
	//Testes em processarLogout (/processar-logout)
	//=========================================================================
	@Test
	@DisplayName("Ao chamar /processar-logout, espera-se que o logout seja executado e seja redirecionado para a página designada")
	void processarLogoutTest() throws Exception {
		String expectedRedirect = "https://autenticacao.info.ufrn.br/authz-server/j_spring_cas_security_logout?service=http://localhost:8080/acesso/redirect-login";
		mockMvc.perform(MockMvcRequestBuilders.get(PROCESSAR_LOGOUT)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(expectedRedirect));
	}
	
	@Test
	@DisplayName("Ao chamar /processar-logout, dado que todos os flashattr são presentes, espera-se que a redirectUrl seja montada de acordo")
	void processarLogoutComTodosParametrosTest() throws Exception {
		String expectedRedirect = "https://autenticacao.info.ufrn.br/authz-server/j_spring_cas_security_logout?service=http://localhost:8080/acesso/redirect-login?mensagem=campo_invalido;erro;email";
		mockMvc.perform(MockMvcRequestBuilders.get(PROCESSAR_LOGOUT)
			.flashAttr("tipoMensagem", "erro")
			.flashAttr("codigoMensagem", CodigoMensagem.CAMPO_INVALIDO)
			.flashAttr("args", "email")
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(expectedRedirect))
			.andReturn();
	}
	
	@Test
	@DisplayName("Ao chamar /processar-logout, dado que apenas alguns dos flashattr estejam presentes, espera-se que a redirectUrl seja montada de acordo")
	void processarLogoutComAlgunsParametrosTest() throws Exception {
		String expectedRedirect = "https://autenticacao.info.ufrn.br/authz-server/j_spring_cas_security_logout?service=http://localhost:8080/acesso/redirect-login?mensagem=campo_invalido;erro";
		mockMvc.perform(MockMvcRequestBuilders.get(PROCESSAR_LOGOUT)
			.flashAttr("codigoMensagem", CodigoMensagem.CAMPO_INVALIDO)
			.flashAttr("tipoMensagem", "erro")
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(expectedRedirect))
			.andReturn();
	}
	
	//=========================================================================
	//Testes em redirectLogin (/redirect-login)
	//=========================================================================
	@Test
	@DisplayName("Ao chamar redirectLogin passando o codigo SOLICITACAO_JA_EXISTE, espera-se que a mensagem seja repassada para a tela inicial")
	void redirectLoginTest() throws Exception {
		MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/redirect-login")
			.param("mensagem", CodigoMensagem.SOLICITACAO_JA_EXISTE)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/"))
			.andReturn();
		Assertions.assertEquals("warning", ((Mensagem)result.getFlashMap().get("layoutMensagem")).getTipo());
		Assertions.assertTrue(((Mensagem)result.getFlashMap().get("layoutMensagem")).getConteudo().contains("Já existe uma solicitação de cadastro pendente"));
	}
	
	@Test
	@DisplayName("Ao chamar redirectLogin passando o código da mensagem, o tipo e o args, espera-se que esses parâmetros sejam repassados e a mensagem final consiga ser montada com os args na tela inicial")
	void redirectLoginCodigoTipoArgsTest() throws Exception {
		MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/redirect-login")
			.param("mensagem", CodigoMensagem.CAMPO_INVALIDO+";erro;email")
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			//.andExpect(MockMvcResultMatchers.redirectedUrl("/"))
			.andReturn();
		Assertions.assertEquals("danger", ((Mensagem)result.getFlashMap().get("layoutMensagem")).getTipo());
		Assertions.assertTrue(((Mensagem)result.getFlashMap().get("layoutMensagem")).getConteudo().contains("email: valor informado é inválido"));
	}
}
