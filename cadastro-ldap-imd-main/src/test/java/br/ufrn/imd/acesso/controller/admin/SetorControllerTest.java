package br.ufrn.imd.acesso.controller.admin;

import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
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
import org.springframework.test.context.TestPropertySource;

import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.model.Setor;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.imdevframe.model.Mensagem;

@ExtendWith(SpringExtension.class)
@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
@TestPropertySource(properties = {"classpath:application.properties", "classpath:global.properties"})
class SetorControllerTest extends GenericControllerTest{

	@InjectMocks
	private SetorController setorController;
	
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
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_curso RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro_usuario RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_dados_configuracao RESTART WITH 1").executeUpdate();
		
	}


	//=========================================================================
	//Testes em form (/admin/setor/form)
	//=========================================================================
	
	@Test
	@DisplayName("Retorna um form para criar ou editar um setor")
    void formTeste() throws Exception {
		
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/setor/form")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/setor/form"))
				.andExpect(model().attributeExists("setor"))
				.andDo(MockMvcResultHandlers.print());
	}
	
	//=========================================================================
	//Testes em salvar (/admin/setor)
	//=========================================================================
		
	@Test
	@DisplayName("Salva um novo setor e retorna a listagem de setores")
    void salvarSetorTeste() throws Exception {
		Setor setor = new Setor();
		setor.setCaminho("/cn/ldapUserAdmin");
		setor.setNome("imd");
		setor.setAtivo(true);
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/admin/setor/salvar")
				.param("id", "null")
				.param("Caminho", "/cn/ldapUserAdmin")
				.param("nome", "imd")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/setor/listar"))
				.andReturn();
		
		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Assertions.assertEquals("success", msg.getTipo());
		
		Query query = testEntityManager.getEntityManager().createQuery("SELECT setor FROM Setor setor");
		Setor setorTeste = (Setor) query.getSingleResult();
		Assertions.assertNotNull(setorTeste);
	}

	@Test
	@DisplayName("Salva a edição de um setor e retorna a listagem de setores")
	@Disabled
    void salvarEdicaoSetorTeste() throws Exception {
		Setor setor = new Setor();
		setor.setCaminho("/cn/ldapUserAdmin");
		setor.setNome("imd");
		setor.setAtivo(true);
		
		testEntityManager.persist(setor);
		
		MvcResult mvcResult =   mockMvc.perform(MockMvcRequestBuilders.post("/admin/setor")
				.param("id", "1")
				.param("Caminho", "/cn/ldapUserAdmin")
				.param("nome", "Teste")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/setor/listar"))
				.andReturn();

		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Assertions.assertEquals("success", msg.getTipo());
		
		Setor setorTeste = testEntityManager.find(Setor.class, setor.getId());
		Assertions.assertEquals("Teste", setorTeste.getNome());
	}
}
