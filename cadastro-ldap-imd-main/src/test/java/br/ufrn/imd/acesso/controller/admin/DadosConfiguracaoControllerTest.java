package br.ufrn.imd.acesso.controller.admin;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import jakarta.transaction.Transactional;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.imdevframe.exception.NegocioException;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = { AuthenticationTestConfig.class })
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
@TestPropertySource(properties = { "classpath:application.properties", "classpath:global.properties" })
class DadosConfiguracaoControllerTest extends GenericControllerTest {

	@InjectMocks
	private DadosConfiguracaoController dadosConfiguracaoController;

	@MockBean
	private LdapAPIClient ldapApiClient;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
				.apply(SecurityMockMvcConfigurers.springSecurity()).build();
		initData();
	}

	@AfterEach
	void tearDown() {
		testEntityManager.getEntityManager()
				.createNativeQuery("ALTER SEQUENCE public.id_seq_dados_configuracao RESTART WITH 1").executeUpdate();
	}
	
	@Override
	protected void resetData() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_dados_configuracao RESTART WITH 1").executeUpdate();
    	
	}

	// =========================================================================
	// Testes em dadosConfiguracao(/dados_configuracao/form)
	// =========================================================================

	@Test
	@DisplayName("Ao entrar na página de dados de configuração, espera-se que sejam listados os dados para o admin poder editar")
	void listarDadosConfiguracaoTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/dados_configuracao/form")
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/dados_configuracao/form"))
				.andExpect(MockMvcResultMatchers.model().attribute("dadosConfiguracao",
						Matchers.hasProperty("caminho", Matchers.equalTo("dn/dados"))))
				.andExpect(MockMvcResultMatchers.model().attribute("dadosConfiguracao",
						Matchers.hasProperty("id", Matchers.equalTo(1))))
				.andReturn();

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date dataExpiracao = ((DadosConfiguracao) mvcResult.getModelAndView().getModelMap()
				.getAttribute("dadosConfiguracao")).getDataExpiracao();
		Assertions.assertEquals(sdf.format(new Date()), sdf.format(dataExpiracao));
	}

	@Test
	@DisplayName("Ao entrar na página de dados de configuração, caso ele não exista, espera-se que venha o formulário vazio para criar")
	void listarDadosConfiguracaoNewDadosConfiguracaoTest() throws Exception {
		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/dados_configuracao/form")
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/dados_configuracao/form")).andReturn();
		DadosConfiguracao dc = ((DadosConfiguracao) mvcResult.getModelAndView().getModelMap()
				.getAttribute("dadosConfiguracao"));
		Assertions.assertNull(dc.getCaminho());
		Assertions.assertNull(dc.getId());
		Assertions.assertNull(dc.getDataModificacao());
	}

	// =========================================================================
	// Testes em processarFormDadosConfiguracao(/processar-form-configuracao)
	// =========================================================================

	@Test
	@DisplayName("Ao atualizar os dados de configuração, esperam-se que seja atualizado")
	void processarFormDadosConfiguracaoTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());

		mockMvc.perform(MockMvcRequestBuilders.post("/admin/dados_configuracao/processar-form-configuracao").param("id", "1")
				.param("caminho", "dn/novo")
				.param("dataExpiracao",
						LocalDate.now().withMonth(1).withDayOfMonth(1).plusYears(1)
								.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/dados_configuracao/form"))
				.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem",
						Matchers.hasProperty("tipo", Matchers.equalTo("success"))))
				.andReturn();
		DadosConfiguracao response = testEntityManager.find(DadosConfiguracao.class, 1);
		Assertions.assertEquals("dn/novo", response.getCaminho());
		Assertions.assertEquals((LocalDate.now().getYear() + 1) + "-01-01",
				new SimpleDateFormat("yyyy-MM-dd").format(response.getDataExpiracao()));

		// Garante que não existe mais de 1 DadosConfiguracao no banco
		DadosConfiguracao dc2 = testEntityManager.find(DadosConfiguracao.class, 2);
		Assertions.assertNull(dc2);
	}

	@Test
	@DisplayName("Ao salvar os dados de configuração, dado que não exista nada, espera que seja criado do zero")
	void processarFormDadosConfiguracaoNovaConfigTest() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/dados_configuracao/processar-form-configuracao").param("caminho", "dn/novo")
				.param("dataExpiracao",
						LocalDate.now().withMonth(1).withDayOfMonth(1).plusYears(1)
								.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/dados_configuracao/form"))
				.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem",
						Matchers.hasProperty("tipo", Matchers.equalTo("success"))))
				.andReturn();
		DadosConfiguracao response = testEntityManager.find(DadosConfiguracao.class, 1);
		Assertions.assertEquals("dn/novo", response.getCaminho());
		Assertions.assertEquals((LocalDate.now().getYear() + 1) + "-01-01",
				new SimpleDateFormat("yyyy-MM-dd").format(response.getDataExpiracao()));
	}

	@Test
	@DisplayName("Ao atualizar os dados de configuração para um caminho inexistente, espera-se que as alterações não sejam feitas")
	void processarFormDadosConfiguracaoCaminhoInvalidoTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		Mockito.when(ldapApiClient.validarCaminho(Mockito.anyString()))
				.thenThrow(new NegocioException(CodigoMensagem.OU_INEXISTENTE));

		mockMvc.perform(MockMvcRequestBuilders.post("/admin/dados_configuracao/processar-form-configuracao").param("id", "1")
				.param("caminho", "dn/caminho-invalido")
				.param("dataExpiracao",
						LocalDate.now().withMonth(1).withDayOfMonth(1).plusYears(1)
								.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/dados_configuracao/form"))
				.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem",
						Matchers.hasProperty("tipo", Matchers.equalTo("danger"))))
				.andReturn();

		DadosConfiguracao response = testEntityManager.find(DadosConfiguracao.class, 1);
		Assertions.assertEquals("dn/dados", response.getCaminho());
	}

	@Test
	@DisplayName("Ao atualizar os dados de configuração para uma data já passada, espera-se que as alterações não sejam feitas")
	void processarFormDadosConfiguracaoDataInvalidaTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());

		mockMvc.perform(MockMvcRequestBuilders.post("/admin/dados_configuracao/processar-form-configuracao").param("id", "1")
				.param("caminho", "dn/novo")
				.param("dataExpiracao", LocalDate.now().minusYears(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/dados_configuracao/form"))
				.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem",
						Matchers.hasProperty("tipo", Matchers.equalTo("danger"))))
				.andReturn();

		DadosConfiguracao response = testEntityManager.find(DadosConfiguracao.class, 1);
		Assertions.assertEquals("dn/dados", response.getCaminho());
	}

}
