package br.ufrn.imd.acesso.controller.admin;

import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.model.Unidade;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.imdevframe.model.Mensagem;

@ExtendWith(SpringExtension.class)
@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
class UnidadeControllerTest extends GenericControllerTest {

	@InjectMocks
	private UnidadeController unidadeController;

	@MockBean
	private LdapAPIClient ldapAPIClient;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
				.apply(SecurityMockMvcConfigurers.springSecurity()).build();
		initData();
	}

	@AfterEach
	void tearDown() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_curso RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro_usuario RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_dados_configuracao RESTART WITH 1").executeUpdate();
	}

	//=========================================================================
	//Testes em form (/admin/unidade/form)
	//=========================================================================

	@Test
	@DisplayName("Retorna um form para criar ou editar uma unidade")
	void formTeste() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/unidade/form")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/unidade/form"))
				.andExpect(model().attributeExists("unidade"))
				.andReturn();
	}
	
	//=========================================================================
	//Testes em salvar (/admin/unidade)
	//=========================================================================

	@Test
	@DisplayName("Salva uma nova unidade e retorna a listagem de unidades")
	void salvarUnidadeTeste() throws Exception {
		Unidade unidade = criarUnidade();
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/admin/unidade/salvar")
				.param("id", "null")
				.param("caminho", unidade.getCaminho())
				.param("nome", unidade.getNome())
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.adminUser)))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/unidade/listar"))
				.andReturn();
		
		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Assertions.assertEquals("success", msg.getTipo());
		
		Query query = testEntityManager.getEntityManager().createQuery("SELECT unidade FROM Unidade unidade");
		Unidade unidadeTeste = (Unidade) query.getSingleResult();
		Assertions.assertNotNull(unidadeTeste);		 
	}
	
	@Test
	@DisplayName("Salva a edição de uma unidade e retorna a listagem de unidades")
	void salvarEdicaoUnidadeTeste() throws Exception {
		Unidade unidade = criarUnidade();
		testEntityManager.persist(unidade);
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/admin/unidade")
				.param("id", "1")
				.param("caminho", unidade.getCaminho())
				.param("nome", "Teste")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.adminUser)))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/unidade/listar"))
				.andReturn();
		
		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Assertions.assertEquals("success", msg.getTipo());
		
		Unidade unidadeTeste = testEntityManager.find(Unidade.class, unidade.getId());
		Assertions.assertEquals(unidadeTeste.getNome(), unidade.getNome());
	}
}
