package br.ufrn.imd.acesso.controller.admin;

import org.hamcrest.Matchers;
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
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.enums.EnumPapel;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastroUsuario;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.services.AcessoEmailService;
import br.ufrn.imd.imdevframe.model.Mensagem;
import br.ufrn.imd.imdevframe.model.Papel;
import br.ufrn.imd.imdevframe.model.Usuario;
import org.springframework.web.servlet.ModelAndView;

@ExtendWith(SpringExtension.class)
@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
@TestPropertySource(properties = {"classpath:application.properties", "classpath:global.properties"})
class SolicitacaoCadastroAdminTest extends GenericControllerTest{

	@InjectMocks
	private SolicitacaoCadastroAdminController solicitacaoCadastroAdminController;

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

	@Override
	protected void resetData() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_curso RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro_usuario RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_dados_configuracao RESTART WITH 1").executeUpdate();
	}

	//=========================================================================
	//Testes em solicitacoesAdmin(/solicitacoesAdmin/listar-admin)
	//=========================================================================

	@Test
	@DisplayName("Ao listar as solicitações de cadastro de admin, espera-se que esses sejam listadas")
	void listarSolicitacoesAdminTest() throws Exception{
		Usuario usuario = criarUsuario();
		testEntityManager.persist(usuario);
		testEntityManager.persist(criarSolicitacaoCadastroUsuario(usuario));

		//Usuário ativo e solicitação finalizada não devem ser mostradas
		Usuario usuarioInativo = criarUsuario();
		usuarioInativo.setAtivo(false);
		usuarioInativo.setLogin("login");
		usuarioInativo.getPessoa().setCpf("59841050048");
		usuario.getPermissoes().add(testEntityManager.find(Papel.class, 1));
		testEntityManager.persist(usuarioInativo);

		SolicitacaoCadastroUsuario scFinalizada = criarSolicitacaoCadastroUsuario(usuario);
		scFinalizada.setStatus(EnumStatusSolicitacao.FINALIZADO);
		testEntityManager.persist(scFinalizada);
		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getAdminUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/listar-admin")
		.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
		.andExpect(MockMvcResultMatchers.view().name("/admin/solicitacoesAdmin/listar-admin"))
		.andExpect(MockMvcResultMatchers.model().attribute("solicitacaoLista", Matchers.hasSize(1)))
		.andExpect(MockMvcResultMatchers.model().attribute("usuarioLista", Matchers.hasSize(1)))
		.andReturn();
	}
	//=========================================================================
	//Testes em aceitarSolicitacaoCadastroAdminTest(/solicitacoesAdmin/aceitar)
	//=========================================================================

	private static final String UUID_PATTERN = "^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$";

	@Test
	@DisplayName("Dado que uma solicitação esteja sendo aceitada como ADMIN, espera-se que o usuário seja ativado com a permissão de ADMIN e a solicitação seja finalizada")
	void aceitarSolicitacaoCadastroAdminTest() throws Exception {
		testEntityManager.persistAndFlush(criarDadosConfiguracao());
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		testEntityManager.persistAndFlush(usuario);
		SolicitacaoCadastroUsuario sc = criarSolicitacaoCadastroUsuario(usuario);
		testEntityManager.persistAndFlush(sc);
		testEntityManager.clear();
		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getAdminUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/aceitar")
			.param("id", "1")
			.param("papel", "ADMIN")
			.with(SecurityMockMvcRequestPostProcessors.csrf())
			.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
			.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem", Matchers.hasProperty("tipo", Matchers.equalTo("success"))))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoesAdmin/listar-admin"))
			.andReturn();
		SolicitacaoCadastroUsuario response = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, response.getStatus());
		Assertions.assertTrue(response.getUsuario().isAtivo());
		Assertions.assertEquals(EnumPapel.ADMIN.getCodigo(), response.getUsuario().getPermissoes().get(0).getCodigo());
		Assertions.assertTrue(response.getCodigo().matches(UUID_PATTERN));
		Assertions.assertNotNull(response.getCodigo());
		Mockito.verify(emailService, Mockito.only()).enviarEmailFinalizarCadastroUsuario(sc);
	}

	@Test
	@DisplayName("Dado que uma solicitação esteja sendo aceitada como GESTOR_PARQUE, espera-se que o usuário seja ativado com a permissão de GESTOR_PARQUE e a solicitação seja finalizada")
	void aceitarSolicitacaoCadastroGestorParqueTest() throws Exception {
		testEntityManager.persistAndFlush(criarDadosConfiguracao());
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		testEntityManager.persistAndFlush(usuario);
		SolicitacaoCadastroUsuario sc = criarSolicitacaoCadastroUsuario(usuario);
		testEntityManager.persistAndFlush(sc);
		testEntityManager.clear();
		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getAdminUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/aceitar")
			.param("id", "1")
			.param("papel", "GESTOR_PARQUE")
			.with(SecurityMockMvcRequestPostProcessors.csrf())
			.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
			.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem", Matchers.hasProperty("tipo", Matchers.equalTo("success"))))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoesAdmin/listar-admin"))
			.andReturn();
		SolicitacaoCadastroUsuario response = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, response.getStatus());
		Assertions.assertEquals(EnumPapel.GESTOR_PARQUE.getCodigo(), response.getUsuario().getPermissoes().get(0).getCodigo());
		Assertions.assertTrue(response.getUsuario().isAtivo());
		Assertions.assertTrue(response.getCodigo().matches(UUID_PATTERN));
		Assertions.assertNotNull(response.getCodigo());
		Mockito.verify(emailService, Mockito.only()).enviarEmailFinalizarCadastroUsuario(sc);
	}

	@Test
	@DisplayName("Dado que a solicitação já esteja finalizado, não deve ser possível se aceite novamente o cadastro")
	void aceitarSolicitacaoCadastroAdminJaFinalizadoTest() throws Exception {
		testEntityManager.persistAndFlush(criarDadosConfiguracao());
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		testEntityManager.persistAndFlush(usuario);
		SolicitacaoCadastroUsuario sc = criarSolicitacaoCadastroUsuario(usuario);
		sc.setStatus(EnumStatusSolicitacao.FINALIZADO);
		testEntityManager.persistAndFlush(sc);
		testEntityManager.clear();
		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getAdminUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/aceitar")
			.param("id", "1")
			.param("papel", "ADMIN")
			.with(SecurityMockMvcRequestPostProcessors.csrf())
			.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
			.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem", Matchers.hasProperty("tipo", Matchers.equalTo("danger"))))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoesAdmin/listar-admin"))
			.andReturn();
		SolicitacaoCadastroUsuario response = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, response.getStatus());
		Assertions.assertFalse(usuario.isAtivo());
		Mockito.verify(emailService, Mockito.never()).enviarEmailFinalizarCadastroUsuario(sc);
	}

	@Test
	@DisplayName("Ao tentar aceitar uma solicitação como ADMIN, um Gestor de Parque não deve ter permissão para aceitar o papel do usuário")
	void gestorParqueNaoDeveAceitarComoAdminTest() throws Exception{
		testEntityManager.persistAndFlush(criarDadosConfiguracao());

		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		usuario = testEntityManager.persistAndFlush(usuario);
		SolicitacaoCadastroUsuario sc = criarSolicitacaoCadastroUsuario(usuario);

		testEntityManager.persistAndFlush(sc);
		testEntityManager.clear();
		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getGestorParqueUser());

		ModelAndView mav = mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/aceitar")
						.param("id", "1")
						.param("papel", "ADMIN")
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andReturn().getModelAndView();

		Assertions.assertEquals("/error/403", mav.getViewName());

		SolicitacaoCadastroUsuario response = testEntityManager.find(sc.getClass(),1);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO,response.getStatus());
		Assertions.assertFalse(response.getUsuario().isAtivo());
		Assertions.assertFalse(response.getUsuario().hasPapel(EnumPapel.ADMIN.getCodigo()));
	}


	//=========================================================================
	//Testes em rejeitarSolicitacaoCadastroAdminTest(/solicitacoesAdmin/rejeitar)
	//=========================================================================

	@Test
	void rejeitarSolicitacaoCadastroAdminTest() throws Exception {
		testEntityManager.persistAndFlush(criarDadosConfiguracao());
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		testEntityManager.persistAndFlush(usuario);
		SolicitacaoCadastroUsuario sc = criarSolicitacaoCadastroUsuario(usuario);
		testEntityManager.persistAndFlush(sc);
		testEntityManager.clear();
		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getAdminUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/rejeitar")
			.param("id", "1")
			.with(SecurityMockMvcRequestPostProcessors.csrf())
			.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
			.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem", Matchers.hasProperty("tipo", Matchers.equalTo("success"))))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoesAdmin/listar-admin"))
			.andReturn();
		SolicitacaoCadastroUsuario response = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.REJEITADO, response.getStatus());
		Assertions.assertFalse(response.getUsuario().isAtivo());
		Assertions.assertNull(response.getCodigo());
		Mockito.verify(emailService, Mockito.only()).enviarEmailRejeitarSolicitacaoCadastroUsuario(sc);
	}

	@Test
	@DisplayName("Dado que a solicitação já esteja finalizado, não deve ser possível se aceite novamente o cadastro")
	void rejeitarSolicitacaoCadastroAdminJaFinalizadoTest() throws Exception {
		testEntityManager.persistAndFlush(criarDadosConfiguracao());
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		testEntityManager.persistAndFlush(usuario);
		SolicitacaoCadastroUsuario sc = criarSolicitacaoCadastroUsuario(usuario);
		sc.setStatus(EnumStatusSolicitacao.FINALIZADO);
		testEntityManager.persistAndFlush(sc);
		testEntityManager.clear();
		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getAdminUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/rejeitar")
			.param("id", "1")
			.with(SecurityMockMvcRequestPostProcessors.csrf())
			.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
			.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem", Matchers.hasProperty("tipo", Matchers.equalTo("danger"))))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoesAdmin/listar-admin"))
			.andReturn();
		SolicitacaoCadastroUsuario response = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, response.getStatus());
		Assertions.assertFalse(usuario.isAtivo());
		Mockito.verify(emailService, Mockito.never()).enviarEmailRejeitarSolicitacaoCadastroUsuario(sc);
	}

	@Test
	@DisplayName("Rejeitar solicitação como gestor do parque não deve ser possível")
	void gestorParqueNaoDeveRejeitarSolicitacaoTest() throws Exception {
		testEntityManager.persistAndFlush(criarDadosConfiguracao());
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		testEntityManager.persistAndFlush(usuario);

		SolicitacaoCadastroUsuario sc = criarSolicitacaoCadastroUsuario(usuario);
		testEntityManager.persistAndFlush(sc);
		testEntityManager.clear();

		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getGestorParqueUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/rejeitar")
						.param("id", "1")
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andReturn().getModelAndView();

		SolicitacaoCadastroUsuario response = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, response.getStatus());
		Assertions.assertFalse(response.getUsuario().isAtivo());
	}


	//=========================================================================
	//Testes em desativarUsuarioSolicitacaoCadastroAdminTest(/solicitacoesAdmin/desativar-usuario/{id})
	//=========================================================================

	@Test
	@DisplayName("Desativa um usuário cadastrado no acesso e retorna a listagem de usuários")
	void desativarUsuario() throws Exception {
		Usuario usuario = criarUsuario();
		testEntityManager.persist(usuario);

		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getAdminUser());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/desativar-usuario/" + usuario.getId())
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
		.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoesAdmin/listar-admin"))
		.andReturn();

		testEntityManager.refresh(usuario);

		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Usuario u = testEntityManager.find(Usuario.class, usuario.getId());
		Assertions.assertEquals("success", msg.getTipo());
		Assertions.assertFalse(u.getAtivo());
	}

	@Test
	@DisplayName("Desativação de um Gestor por um Gestor do Parque cadastrado no sistema, retornando a lista de usuários")
	void desativarUsuarioOutroGestorTest() throws Exception {
		testEntityManager.persistAndFlush(criarDadosConfiguracao());

		Usuario usuarioGestor = criarUsuario();

		testEntityManager.persistAndFlush(usuarioGestor);

		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getGestorParqueUser());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/desativar-usuario/" + usuarioGestor.getId())
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoesAdmin/listar-admin"))
				.andReturn();
		testEntityManager.refresh(usuarioGestor);
		Assertions.assertEquals("success", ((Mensagem)mvcResult.getFlashMap().get("layoutMensagem")).getTipo());
		Assertions.assertFalse(testEntityManager.find(Usuario.class, usuarioGestor.getId()).getAtivo());
	}

    @Test
    @DisplayName("Ao tentar desativar um usuário com o papel diferente de Gestor, a operação não deverá ser possível")
	void desativarUsuarioComoGestorTest() throws Exception{
		testEntityManager.persistAndFlush(criarDadosConfiguracao());

		Usuario usuario = criarUsuario();
		usuario.getPermissoes().add(testEntityManager.find(Papel.class, 1));
		testEntityManager.persistAndFlush(usuario);

		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getGestorParqueUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/desativar-usuario/" + usuario.getId())
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andReturn();

		testEntityManager.refresh(usuario);
		Assertions.assertTrue(testEntityManager.find(Usuario.class, usuario.getId()).isAtivo());
	}


	//=========================================================================
	//Testes em editarSolicitacaoCadastroAdminTest(/solicitacoesAdmin/editar/{id})
	//=========================================================================

	@Test
	@DisplayName("Retorna o form para editar usuário")
	void editarUsuario() throws Exception {
		Usuario usuario = criarUsuario();
		testEntityManager.persist(usuario);

		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/editar/" + usuario.getId())
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
		.andExpect(MockMvcResultMatchers.model().attributeExists("usuario"))
		.andExpect(MockMvcResultMatchers.model().attributeExists("papeis"))
		.andExpect(MockMvcResultMatchers.view().name("/admin/solicitacoesAdmin/form"))
		.andDo(MockMvcResultHandlers.print());
	}

	@Test
	@DisplayName("Gestor não deve acessar o form para editar usuário")
	void gestorNaoDeveEditarUsuario() throws Exception{
		Usuario usuario = criarUsuario();
		testEntityManager.persistAndFlush(usuario);

		usuarioHelper.setUsuarioLogado(AuthenticationTestConfig.getGestorParqueUser());
		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoesAdmin/editar/"+usuario.getId())
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.status().isForbidden());
	}

	//=========================================================================
	//Testes em salvarSolicitacaoCadastroAdminTest(/solicitacoesAdmin/salvar)
	//=========================================================================

	@Test
	@DisplayName("Salva um usuário e retorna a listagem de usuários")
	void salvarUsuario() throws Exception {
		Usuario usuario = criarUsuario();
		testEntityManager.persist(usuario);

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoesAdmin/salvar")
				.param("login", usuario.getLogin())
				.param("123456", usuario.getSenha())
				.param("pessoa.nome", usuario.getPessoa().getNome())
				.param("pessoa.cpf", usuario.getPessoa().getCpf())
				.param("pessoa.dataNascimento", usuario.getPessoa().getDataNascimento().toString())
				.param("id", usuario.getId().toString())
				.param("permissoes[0].id", "1")
				.param("permissoes[0].codigo", "ADMIN")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
		.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoesAdmin/listar-admin"))
		.andReturn();

		Usuario u = testEntityManager.find(Usuario.class, usuario.getId());
		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Assertions.assertEquals("success", msg.getTipo());
		Assertions.assertEquals(u.getPermissoes(), usuario.getPermissoes());
	}
}
