package br.ufrn.imd.acesso.controller.admin;

import java.time.LocalDate;

import java.util.HashMap;

import br.ufrn.imd.acesso.model.DadosConfiguracao;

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
import org.springframework.data.domain.Page;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.services.AcessoEmailService;
import br.ufrn.imd.imdevframe.model.Mensagem;

@ExtendWith(SpringExtension.class)
@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
@TestPropertySource(properties = {"classpath:application.properties", "classpath:global.properties"})
class UsuarioADControllerTest extends GenericControllerTest{
	
	@InjectMocks
	private UsuarioADController usuarioADController;
	
	@MockBean
	private SinfoAPIClient apiClient;

	@MockBean
	private LdapAPIClient ldapApiClient;
	
	@MockBean
	private AcessoEmailService emailService;
	
	final String COUNT_NOTIFICACOES = "countNotificacoes";
	
	@BeforeEach
	void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
		initData();
	}
	
	@AfterEach
	void tearDown() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_curso RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_dados_configuracao RESTART WITH 1").executeUpdate();
	}
	
	@Test
	@DisplayName("Ao listar os usuários cadastrados, dado que existem 11 usuários e apenas 10 são finalizados, espera-se que apenas eles sejam listados")
	void buscaPaginadaUmaPaginaTest() throws Exception{
		testEntityManager.persist(criarUnidade());
		for(int i = 0; i < 11; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin()+(i * 3));
			usuario.setMatricula(usuario.getMatricula()+(i * 3));
			usuario.setFinalizouCadastro(true);
			if(i == 9)
				usuario.setFinalizouCadastro(false);
			if(i == 10)
				usuario.setTipoVinculo(getTipoVinculoServidor());
			testEntityManager.persist(usuario);
		}
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar")
		.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))	
		.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
		.andReturn();	
		testEntityManager.getEntityManager().createQuery("from UsuarioAD").getResultList();
		Page<UsuarioAD> usuarioADs = (Page<UsuarioAD>) mvcResult.getModelAndView().getModelMap().getAttribute("usuarioADPage");
		Assertions.assertEquals(1, usuarioADs.getTotalPages());
		Assertions.assertEquals(10, usuarioADs.getTotalElements());
	}
	
	@Test
	@DisplayName("Ao listar os usuários cadastrados e buscar por login, espera-se que esse usuário seja buscado")
	void buscaPaginadaComFiltroLoginTest() throws Exception{
		for(int i = 0; i < 60; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setFinalizouCadastro(true);
			if(i == 0) {
				usuario.setLogin("login.teste.ad");
			}
			if(i == 1) { //Esse login vai dar match com a busca mas não 
				usuario.setLogin("login.teste.ad2");
				usuario.setFinalizouCadastro(false);
			}
			usuario.setMatricula(usuario.getMatricula()+(i));
			
			testEntityManager.persist(usuario);
		}
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar?q=login.teste")
		.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))	
		.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
		.andReturn();	
		Page<UsuarioAD> usuarioADs = (Page<UsuarioAD>) mvcResult.getModelAndView().getModelMap().getAttribute("usuarioADPage");
		Assertions.assertEquals(1, usuarioADs.getTotalElements());
		Assertions.assertEquals(1, usuarioADs.getTotalPages());
	}
	
	@Test
	@DisplayName("Ao listar os usuários cadastrados e buscar por nome, espera-se que tenham 11 usuários no total, com 2 páginas, e a segunda página tenha 1 usuário")
	void buscaSegundaPaginaComFiltroNomeTest() throws Exception{
		for(int i = 0; i < 60; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setFinalizouCadastro(true);
			if(i < 12) {
				if(i == 0) {
					usuario.setFinalizouCadastro(false);
				}
				usuario.setNome("Pessoa de Teste "+i);
			}
			usuario.setMatricula(usuario.getMatricula()+(i));
			
			testEntityManager.persist(usuario);
		}
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar?q=Pessoa de Teste&page=1")
		.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))	
		.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
		.andReturn();	
		Page<UsuarioAD> usuarioADs = (Page<UsuarioAD>) mvcResult.getModelAndView().getModelMap().getAttribute("usuarioADPage");
		Assertions.assertEquals(11, usuarioADs.getTotalElements());
		Assertions.assertEquals(2, usuarioADs.getTotalPages());
	}
	
	@Test
	@DisplayName("Ao listar os usuários cadastrados, dado que o usuário logado seja Gestor Parque, espera-se que apenas os usuários externos do tipo Empresa sejam listados")
	void buscaPaginadaAsGestorParqueTest() throws Exception{
		//Cria os 12 usuários cadastrados como Empresa. Apenas esses devem ser listados
		for(int i = 0; i < 12; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setTipoVinculo(getTipoVinculoEmpresa());
			usuario.setLogin(usuario.getLogin()+(i * 3));
			usuario.setMatricula(usuario.getMatricula()+(i * 3));
			usuario.setFinalizouCadastro(true);
			testEntityManager.persist(usuario);
		}
		//Cria usuários externos que não são empresa, ou seja, não devem ser listados
		for(int i = 12; i < 22; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setTipoVinculo(getTipoVinculoUsuarioExterno());
			usuario.setLogin(usuario.getLogin()+(i * 3));
			usuario.setMatricula(usuario.getMatricula()+(i * 3));
			usuario.setFinalizouCadastro(true);
			testEntityManager.persist(usuario);
		}
		
		//Cria usuários to tipo discente, ou seja, não devem ser listados
		for(int i = 22; i < 32; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin()+(i * 3));
			usuario.setMatricula(usuario.getMatricula()+(i * 3));
			usuario.setFinalizouCadastro(true);
			testEntityManager.persist(usuario);
		}
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar")
		.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))	
		.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
		.andReturn();	
		Page<UsuarioAD> usuarioADs = (Page<UsuarioAD>) mvcResult.getModelAndView().getModelMap().getAttribute("usuarioADPage");
		Integer numpaginas = (Integer) mvcResult.getModelAndView().getModelMap().getAttribute("numPaginas");
		Assertions.assertEquals(2, usuarioADs.getTotalPages());
		Assertions.assertEquals(10, usuarioADs.getNumberOfElements());
	}
	
	@Test
	@DisplayName("Ao listar os usuários cadastrados, dado que o usuário logado seja Gestor Parque, e faça uma busca por nome, espera-se que apenas os 3 usuários externos do tipo Empresa que deem match no nome, (Pessoa de Teste 1, Pessoa de Teste 10 e Pessoa de Teste 11), sejam listados")
	void buscaPaginadaComFiltroNomeAsGestorParqueTest() throws Exception{
		//Cria os 12 usuários cadastrados como Empresa. Apenas os que começam com Pessoa de Teste 1 devem ser listados
		for(int i = 0; i < 12; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setTipoVinculo(getTipoVinculoEmpresa());
			usuario.setLogin(usuario.getLogin()+(i * 3));
			usuario.setMatricula(usuario.getMatricula()+(i * 3));
			usuario.setFinalizouCadastro(true);
			usuario.setNome("Pessoa de Teste "+i);
			testEntityManager.persist(usuario);
		}
		//Cria usuários externos que não são empresa, ou seja, não devem ser listados
		for(int i = 12; i < 22; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setTipoVinculo(getTipoVinculoUsuarioExterno());
			usuario.setLogin(usuario.getLogin()+(i * 3));
			usuario.setMatricula(usuario.getMatricula()+(i * 3));
			usuario.setFinalizouCadastro(true);
			usuario.setNome("Pessoa de Teste "+i);
			testEntityManager.persist(usuario);
		}

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar?q=Pessoa de Teste 1&page=0")
		.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))	
		.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
		.andReturn();	
		Page<UsuarioAD> usuarioADs = (Page<UsuarioAD>) mvcResult.getModelAndView().getModelMap().getAttribute("usuarioADPage");
		Assertions.assertEquals(1, usuarioADs.getTotalPages());
		Assertions.assertEquals(3, usuarioADs.getTotalElements());
	}
	
	//=========================================================================
	//Testes em listar usuários AD(/usuarioAD/listar)
	//=========================================================================

	@Test
	@DisplayName("Ao listar os usuários cadastrados, espera-se que esses sejam listados")
	void buscaPaginadaDuasPaginasTest() throws Exception{
		for(int i = 0; i < 12; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin()+(i * 3));
			usuario.setMatricula(usuario.getMatricula()+(i * 3));
			usuario.setFinalizouCadastro(true);
			testEntityManager.persist(usuario);
		}
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar")
		.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))	
		.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
		.andReturn();	
		Page<UsuarioAD> usuarioADs = (Page<UsuarioAD>) mvcResult.getModelAndView().getModelMap().getAttribute("usuarioADPage");
		Assertions.assertEquals(2, usuarioADs.getTotalPages());
		Assertions.assertEquals(10, usuarioADs.getNumberOfElements());
	}

	@Test
	@DisplayName("Verifica se a mensagem de aviso é exibida corretamente")
	void buscaPaginadaComAvisoAlterarDataTest() throws Exception{
		DadosConfiguracao dados = new DadosConfiguracao();
		dados.setDataExpiracao(java.sql.Date.valueOf(LocalDate.now().minusDays(1)));
		testEntityManager.persist(dados);

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar")
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
				.andExpect(status().isOk()).andReturn();

		Mensagem msg = (Mensagem) mvcResult.getModelAndView().getModelMap().get("layoutMensagem");
		Assertions.assertEquals("info",msg.getTipo());
	}

	@Test
	@DisplayName("Verifica se a mensagem de aviso não é exibida quando a data de expiração é mais de 30 dias no futuro")
	void buscaPaginadaSemAvisoAlterarDataTest() throws Exception{
		DadosConfiguracao dados = new DadosConfiguracao();
		dados.setDataExpiracao(java.sql.Date.valueOf(LocalDate.now().plusDays(31)));
		testEntityManager.persist(dados);

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar")
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
				.andExpect(status().isOk()).andReturn();

		Mensagem msg = (Mensagem) mvcResult.getModelAndView().getModelMap().get("layoutMensagem");
		Assertions.assertNull(msg);
	}

	@Test
	@DisplayName("Verifica se a mensagem de aviso não é exibida para o usuário gestor_parque")
	void buscaPaginadaSemAvisoAlterarDataTestGestor() throws Exception{
		DadosConfiguracao dados = new DadosConfiguracao();
		dados.setDataExpiracao(java.sql.Date.valueOf(LocalDate.now().minusDays(1)));
		testEntityManager.persist(dados);

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/listar")
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/usuarioAD/listar"))
				.andExpect(status().isOk()).andReturn();

		Mensagem msg = (Mensagem) mvcResult.getModelAndView().getModelMap().get("layoutMensagem");
		Assertions.assertNull(msg,"A mensagem de aviso não deve ser exibida para o usuário gestor_parque");
	}
	
	//=========================================================================
	//Testes em editarEmail(/admin/usuarioAD/email/editar)
	//=========================================================================	
	
	@Test
	@DisplayName("Ao editar um email de usuarioAD, espera-se que o email seja editado mas os outros campos permaneçam inalterados")
	void editarEmailTest() throws Exception{
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD.setEmail("teste@email.com");
		testEntityManager.persist(usuarioAD);
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/admin/usuarioAD/email/editar")
				.param("id", usuarioAD.getId().toString())
				.param("email", "novoemail@email.com")
				.param("dn", "dn")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/usuarioAD/listar"))
				.andReturn();
		
		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Assertions.assertEquals("success", msg.getTipo());
		
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertEquals("pessoa.teste", usuarioAD.getLogin());
		Assertions.assertEquals("teste/imd", usuarioAD.getCaminho());
		Assertions.assertEquals("novoemail@email.com", usuarioAD.getEmail());
	}

    @Test
    @DisplayName("Ao editar um email de usuarioAD com vínculo externo, espera-se que o email seja editado mas os outros campos permaneçam inalterados")
    void editarEmailUsuarioExternoTest() throws Exception{
        UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD = transformarEmUsuarioExterno(usuarioAD);
        usuarioAD.setEmail("teste@email.com");
        testEntityManager.persist(usuarioAD);

        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/admin/usuarioAD/email/editar")
                        .param("id", usuarioAD.getId().toString())
                        .param("email", "novoemail@email.com")
                        .param("dn", "dn")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
                .andExpect(MockMvcResultMatchers.redirectedUrl("/admin/usuarioAD/listar"))
                .andReturn();

        Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
        usuarioAD = testEntityManager.find(UsuarioAD.class, usuarioAD.getId());
        Assertions.assertEquals("success", msg.getTipo());
        Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
        Assertions.assertEquals(EnumTipoUsuario.USUARIO_EXTERNO, usuarioAD.getTipoVinculo().getTipoUsuario());
		//Assertions.assertEquals("dn/outros", usuarioAD.getTipoVinculoExterno().getCaminho());
        Assertions.assertEquals("novoemail@email.com", usuarioAD.getEmail());
    }
	
	@Test
	@DisplayName("Ao editar um email de usuarioAD, espera-se que o email seja editado mas os outros campos permaneçam inalterados")
	void editarEmailAsGestorParqueTest() throws Exception{
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD.setEmail("teste@email.com");
		usuarioAD.setTipoVinculo(getTipoVinculoEmpresa());
		testEntityManager.persist(usuarioAD);

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/admin/usuarioAD/email/editar")
						.param("id", usuarioAD.getId().toString())
						.param("email", "novoemail@email.com")
						.param("dn", "dn")
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/usuarioAD/listar"))
				.andReturn();

		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		
		Assertions.assertEquals("success", msg.getTipo());
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertEquals("pessoa.teste", usuarioAD.getLogin());
		Assertions.assertEquals("teste/imd", usuarioAD.getCaminho());
		Assertions.assertEquals("novoemail@email.com", usuarioAD.getEmail());
	}
	
	@Test
	@DisplayName("Ao editar um email de usuarioAD, dado que o usuário logado seja gestor parque e o usuário a ser editado seja um discente, espera-se que não tenha permissão")
	void editarEmailAsGestorParqueSemPermissaoTest() throws Exception{
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD.setEmail("teste@email.com");
		usuarioAD.setIdApi(1);
		usuarioAD = testEntityManager.persist(usuarioAD);

		mockMvc.perform(MockMvcRequestBuilders.post("/admin/usuarioAD/email/editar")
				.param("id", String.valueOf(usuarioAD.getId()))
				.param("email", "novoemail@email.com")
				.param("dn", "dn")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
		.andExpect(status().isForbidden())
		.andReturn();
	}

	//=========================================================================
	//Testes em validarCaminhoUO(/admin/validar-uo)
	//=========================================================================	
		
	@Test
	@DisplayName("Ao validar o caminho espera-se que seja retornando o status success")
	void validarCaminhoUO() throws Exception {
		HashMap<String, String> map = new HashMap<>();
		map.put("status", "success");
		when(ldapApiClient.statusValidarCaminhoOU("IMD/BOLSISTAS/TESTE")).thenReturn(map);
		
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/usuarioAD/validar-ou")
				.param("caminho", "IMD/BOLSISTAS/TESTE")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
		.andExpect(jsonPath("$.status").value("success"))
		.andExpect(status().isOk())
		.andReturn();
	}
	
}
