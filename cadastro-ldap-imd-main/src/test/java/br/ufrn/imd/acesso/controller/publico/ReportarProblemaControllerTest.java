package br.ufrn.imd.acesso.controller.publico;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;

import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.model.Problema;
import br.ufrn.imd.acesso.repository.RecaptchaService;
import br.ufrn.imd.acesso.services.AcessoEmailService;

@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
class ReportarProblemaControllerTest extends GenericControllerTest{
	
	@InjectMocks
	private ReportarProblemaController reportarProblemaController;

	@MockBean
	private AcessoEmailService emailService;
	
	@MockBean
	private RecaptchaService recaptchaService;
	
	@BeforeEach
	void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
		initData();
	}
	
	@Override
	protected void resetData() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_usuario_ad RESTART WITH 1").executeUpdate();
	}
	
	//=========================================================================
	//Testes em formReportarProblema (/form-reportar-problema)
	//=========================================================================
	
	private LinkedMultiValueMap<String, String> criarParametrosReportarProblema(Problema problema) throws Exception {
		LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
		requestParams.add("descricao", problema.getDescricao());
		requestParams.add("titulo", problema.getTitulo());
		requestParams.add("nome", problema.getNome());
		requestParams.add("curso", problema.getCurso());
		requestParams.add("matricula", problema.getMatricula());
		requestParams.add("email", problema.getEmail());
		return requestParams;
	}
	
	@Test
	void formReportarProblemaTest() throws Exception {	
		mockMvc.perform(MockMvcRequestBuilders.get("/form-reportar-problema")
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.model().attributeExists("problema"))
			.andExpect(MockMvcResultMatchers.view().name("public/problema/form-reportar-problema"))
			.andReturn();
	}
	
	@Test
	void submitReportarProblemaTest() throws Exception {	
		Problema problema = new Problema();
		problema.setCurso("Eng soft");
		problema.setEmail("desenv@si.ufrn.br");
		problema.setNome("Nome teste");
		problema.setMatricula("2002201020");
		problema.setTitulo("Problema no cadastro");
		problema.setDescricao("Texto do problema");
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		mockMvc.perform(MockMvcRequestBuilders.post("/form-reportar-problema")
			.params(criarParametrosReportarProblema(problema))
			.param("g-recaptcha-response", "captcha")
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/"))
			.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem", Matchers.hasProperty("tipo", Matchers.anyOf(Matchers.equalTo("success")))))
			.andReturn();
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailReportarProblema(Mockito.any(Problema.class));
	}
	
	@Test
	void submitReportarProblemaCaptchaIncorretoTest() throws Exception {	
		Problema problema = new Problema();
		problema.setCurso("Eng soft");
		problema.setNome("Nome teste");
		problema.setEmail("desenv@si.ufrn.br");
		problema.setMatricula("132654");
		problema.setTitulo("Problema no cadastro");
		problema.setDescricao("Texto do problema");
		Mockito.when(recaptchaService.verifyCaptcha("captchaerrado")).thenReturn(false);
		mockMvc.perform(MockMvcRequestBuilders.post("/form-reportar-problema")
			.params(criarParametrosReportarProblema(problema))
			.param("g-recaptcha-response", "captchaerrado")
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/problema/form-reportar-problema"))
			.andReturn();
		Mockito.verify(emailService, Mockito.never()).enviarEmailReportarProblema(Mockito.any(Problema.class));
	}
	
	@Test
	void submitReportarProblemaValidacaoIncorretaTest() throws Exception {	
		Problema problema = new Problema();
		problema.setCurso("");
		problema.setEmail("");
		problema.setMatricula("abc123");
		problema.setTitulo("Problema no cadastro");
		problema.setDescricao("");
		problema.setNome("");
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		mockMvc.perform(MockMvcRequestBuilders.post("/form-reportar-problema")
			.params(criarParametrosReportarProblema(problema))
			.param("g-recaptcha-response", "captcha")
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("problema", "matricula", "email", "nome", "descricao"))
			.andExpect(MockMvcResultMatchers.view().name("public/problema/form-reportar-problema"))
			.andReturn();
		Mockito.verify(emailService, Mockito.never()).enviarEmailReportarProblema(Mockito.any(Problema.class));
	}
}
