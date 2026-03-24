package br.ufrn.imd.acesso.controller.admin;

import jakarta.servlet.ServletException;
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
import org.springframework.data.domain.Page;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;

import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.services.AcessoEmailService;
import br.ufrn.imd.imdevframe.exception.NegocioException;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = { AuthenticationTestConfig.class })
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
@TestPropertySource(properties = { "classpath:application.properties", "classpath:global.properties" })
class SolicitacaoCadastroControllerTest extends GenericControllerTest {

	@InjectMocks
	private SolicitacaoCadastroController solicitacaoCadastroController;

	@MockBean
	private LdapAPIClient ldapApiClient;

	@MockBean
	private AcessoEmailService emailService;

	final String COUNT_NOTIFICACOES = "countNotificacoes";

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
				.apply(SecurityMockMvcConfigurers.springSecurity()).build();
		initData();
	}

	@AfterEach
	void tearDown() {
		testEntityManager.getEntityManager()
				.createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager()
				.createNativeQuery("ALTER SEQUENCE public.id_seq_dados_configuracao RESTART WITH 1").executeUpdate();
	}

	// =========================================================================
	// Testes em listar solicitações (/solicitacoes/listar-solicitacoes)
	// =========================================================================

	@Test
	@DisplayName("Ao listar as solicitações de cadastro, espera-se que esses sejam listadas")
	void listarSolicitacoesPrimeiraPaginaTest() throws Exception {
		for (int i = 0; i < 12; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin() + (i));
			usuario.setMatricula(usuario.getMatricula() + (i));
			testEntityManager.persist(usuario);
			testEntityManager.persist(criarSolicitacaoCadastro(usuario));
		}

		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/listar-solicitacoes")
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/solicitacoes/listar-solicitacoes")).andReturn();
		Page<SolicitacaoCadastro> lista = (Page<SolicitacaoCadastro>) mvcResult.getModelAndView().getModelMap()
				.getAttribute("solicitacaoCadastroPage");
		EnumStatusSolicitacao status = (EnumStatusSolicitacao) mvcResult.getModelAndView().getModelMap()
				.getAttribute("status");
		Assertions.assertEquals(2, lista.getTotalPages());
		Assertions.assertEquals(10, lista.getNumberOfElements());
		Assertions.assertNull(status);
	}

	@Test
	@DisplayName("Ao listar as solicitações de cadastro, espera-se que esses sejam listadas, dado que se esteja na segunda página, espera-se que apenas as duas solicitações da segunda página sejam listadas")
	void listarSolicitacoesSegundaPaginaTest() throws Exception {
		for (int i = 0; i < 12; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin() + (i));
			usuario.setMatricula(usuario.getMatricula() + (i));
			testEntityManager.persist(usuario);
			testEntityManager.persist(criarSolicitacaoCadastro(usuario));
		}

		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/listar-solicitacoes?page=1")
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/solicitacoes/listar-solicitacoes")).andReturn();
		Page<SolicitacaoCadastro> lista = (Page<SolicitacaoCadastro>) mvcResult.getModelAndView().getModelMap()
				.getAttribute("solicitacaoCadastroPage");
		EnumStatusSolicitacao status = (EnumStatusSolicitacao) mvcResult.getModelAndView().getModelMap()
				.getAttribute("status");
		Assertions.assertEquals(2, lista.getTotalPages());
		Assertions.assertEquals(2, lista.getNumberOfElements());
		Assertions.assertTrue(lista.stream().anyMatch(p -> p.getUsuarioAD().getLogin().equals("pessoa.teste0")));
		Assertions.assertNull(status);
	}

	@Test
	@DisplayName("Ao listar as solicitações de cadastro FINALIZADAS, espera-se que apenas essas sejam listadas")
	void listarSolicitacoesFiltroPorStatusTest() throws Exception {
		for (int i = 0; i < 12; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin() + (i));
			usuario.setMatricula(usuario.getMatricula() + (i));
			testEntityManager.persist(usuario);
			SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuario);
			EnumStatusSolicitacao status = switch (i % 2) { // Cadastra 6 como finalizadas e 6 como aguardando
			case 0 -> EnumStatusSolicitacao.AGUARDANDO;
			default -> EnumStatusSolicitacao.FINALIZADO;
			};
			sc.setStatus(status);
			testEntityManager.persist(sc);
		}

		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/listar-solicitacoes?status=FINALIZADO")
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/solicitacoes/listar-solicitacoes")).andReturn();
		Page<SolicitacaoCadastro> lista = (Page<SolicitacaoCadastro>) mvcResult.getModelAndView().getModelMap()
				.getAttribute("solicitacaoCadastroPage");
		EnumStatusSolicitacao status = (EnumStatusSolicitacao) mvcResult.getModelAndView().getModelMap()
				.getAttribute("status");
		Assertions.assertEquals(1, lista.getTotalPages());
		Assertions.assertEquals(6, lista.getTotalElements());
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, status);
		Assertions.assertTrue(lista.stream()
				.allMatch(el -> el.getStatus().getCodigo().equals(EnumStatusSolicitacao.FINALIZADO.getCodigo())));
	}

	@Test
	@DisplayName("Ao listar as solicitações de cadastro AGUARDANDO e com o nome de usuário Pessoa de Teste, dado que de 2 usuários que dão match no nome, espera-se que apenas o que tem status AGUARDANDO seja listado")
	void listarSolicitacoesFiltroPorStatusETextoTest() throws Exception {
		for (int i = 0; i < 12; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin() + (i));
			usuario.setMatricula(usuario.getMatricula() + (i));
			if (i < 2)
				usuario.setNome("Pessoa de Teste " + i);
			testEntityManager.persist(usuario);
			SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuario);
			EnumStatusSolicitacao status = switch (i % 2) { // Cadastra 6 como finalizadas e 6 como aguardando
			case 0 -> EnumStatusSolicitacao.AGUARDANDO;
			default -> EnumStatusSolicitacao.FINALIZADO;
			};
			sc.setStatus(status);
			testEntityManager.persist(sc);
		}

		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/listar-solicitacoes?status=AGUARDANDO&q=Pessoa de Teste")
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/solicitacoes/listar-solicitacoes")).andReturn();
		Page<SolicitacaoCadastro> lista = (Page<SolicitacaoCadastro>) mvcResult.getModelAndView().getModelMap()
				.getAttribute("solicitacaoCadastroPage");
		EnumStatusSolicitacao status = (EnumStatusSolicitacao) mvcResult.getModelAndView().getModelMap()
				.getAttribute("status");
		Assertions.assertEquals(1, lista.getTotalPages());
		Assertions.assertEquals(1, lista.getTotalElements());
		Assertions.assertEquals(EnumStatusSolicitacao.AGUARDANDO, status);
	}

	@Test
	@DisplayName("Ao listar as solicitações de cadastro, dado que o gestor parque esteja logado, espera-se que apenas as solicitações de empresas sejam listadas")
	void listarSolicitacoesAsGestorParqueTest() throws Exception {
		for (int i = 0; i < 10; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin() + (i));
			usuario.setMatricula(usuario.getMatricula() + (i));
			usuario.setTipoVinculo(getTipoVinculoEmpresa());
			testEntityManager.persist(usuario);
			testEntityManager.persist(criarSolicitacaoCadastro(usuario));
		}

		for (int i = 10; i < 20; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin() + (i));
			usuario.setMatricula(usuario.getMatricula() + (i));
			usuario.setTipoVinculo(getTipoVinculoUsuarioExterno());
			testEntityManager.persist(usuario);
			testEntityManager.persist(criarSolicitacaoCadastro(usuario));
		}

		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/listar-solicitacoes").with(
						SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/solicitacoes/listar-solicitacoes")).andReturn();
		Page<SolicitacaoCadastro> lista = (Page<SolicitacaoCadastro>) mvcResult.getModelAndView().getModelMap()
				.getAttribute("solicitacaoCadastroPage");
		EnumStatusSolicitacao status = (EnumStatusSolicitacao) mvcResult.getModelAndView().getModelMap()
				.getAttribute("status");
		Assertions.assertEquals(1, lista.getTotalPages());
		Assertions.assertEquals(10, lista.getTotalElements());
		Assertions.assertTrue(lista.stream()
				.allMatch(el -> el.getUsuarioAD().getTipoVinculo().getTipoUsuario().equals(EnumTipoUsuario.EMPRESA)));
		Assertions.assertNull(status);
	}

	@Test
	@DisplayName("Ao listar as solicitações de cadastro com os filtros de AGUARDANDO e nome = Pessoa de Teste, dado que o gestor parque esteja logado, espera-se que apenas as duas solicitações AGUARDANDO de usuários do tipo empresa sejam listados")
	void buscarSolicitacoesAsGestorParqueTest() throws Exception {
		for (int i = 0; i < 10; i++) {
			UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
			usuario.setLogin(usuario.getLogin() + (i));
			usuario.setMatricula(usuario.getMatricula() + (i));

			if (i < 5) {
				usuario.setTipoVinculo(getTipoVinculoEmpresa());
			} else {
				usuario.setTipoVinculo(getTipoVinculoUsuarioExterno());
			}
			usuario = testEntityManager.persistAndFlush(usuario);
			SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuario);
			// As duas solicitações que são AGUARDANDO e do tipo Empresa e devem ser
			// listadas
			if (i < 2) {
				sc.setStatus(EnumStatusSolicitacao.AGUARDANDO);
			}
			// Apesar de serem AGUARDANDO, não devem ser listadas, pois não são do tipo
			// Empresa
			if (i >= 5) {
				sc.setStatus(EnumStatusSolicitacao.AGUARDANDO);
			}
			testEntityManager.persistAndFlush(sc);
		}

		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/listar-solicitacoes?status=AGUARDANDO&q=Pessoa Teste").with(
						SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.view().name("admin/solicitacoes/listar-solicitacoes")).andReturn();
		Page<SolicitacaoCadastro> lista = (Page<SolicitacaoCadastro>) mvcResult.getModelAndView().getModelMap()
				.getAttribute("solicitacaoCadastroPage");
		EnumStatusSolicitacao status = (EnumStatusSolicitacao) mvcResult.getModelAndView().getModelMap()
				.getAttribute("status");
		Assertions.assertEquals(1, lista.getTotalPages());
		Assertions.assertEquals(2, lista.getNumberOfElements());
		Assertions.assertTrue(lista.stream().allMatch(el -> el.getStatus().equals(EnumStatusSolicitacao.AGUARDANDO)));
		Assertions.assertTrue(
				lista.stream().allMatch(el -> el.getUsuarioAD().getTipoVinculo().getNome().equals("Empresa")));
		Assertions.assertNotNull(status);
	}

	// =========================================================================
	// Testes em aceitarSolicitacao(/solicitacoes/aceitar)
	// =========================================================================

	@Test
	@DisplayName("Ao aceitar uma solicitação, espera-se que passe para o status AGUARDANDO")
	void aceitarSolicitacaoTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persist(sc);
		MockHttpSession session = new MockHttpSession();
		session.setAttribute(COUNT_NOTIFICACOES, 3);
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoes/aceitar").param("id", "1").session(session)
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoes/listar-solicitacoes")).andReturn();
		SolicitacaoCadastro response = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.AGUARDANDO, response.getStatus());
		Assertions.assertEquals(2, session.getAttribute(COUNT_NOTIFICACOES));
		Mockito.verify(emailService, Mockito.only()).enviarEmailAceitarSolicitacaoCadastro(sc);
	}

	@Test
	@DisplayName("Ao aceitar uma solicitação, espera-se que passe para o status AGUARDANDO. Se tratando de um servidor, o caminho deve ficar em branco")
	void aceitarSolicitacaoServidorTest() throws Exception {
		testEntityManager.persistAndFlush(criarDadosConfiguracao());
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD.setTipoVinculo(getTipoVinculoServidor());
		testEntityManager.persistAndFlush(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persistAndFlush(sc);
		testEntityManager.clear();
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoes/aceitar").param("id", "1")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoes/listar-solicitacoes")).andReturn();
		SolicitacaoCadastro response = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.AGUARDANDO, response.getStatus());
		Mockito.verify(emailService, Mockito.only()).enviarEmailAceitarSolicitacaoCadastro(sc);
	}

	@Test
	@DisplayName("Ao aceitar uma solicitação de usuário externo, espera-se que passe para o status AGUARDANDO")
	void aceitarSolicitacaoUsurarioExternoTest() throws Exception {

		testEntityManager.persist(criarDadosConfiguracao());

		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD.setLogin(null);
		usuarioAD.setCurso(null);
		usuarioAD.setIdCurso(null);
		usuarioAD.setNivel(null);
		usuarioAD.setIdApi(null);
		usuarioAD.setTipoVinculo(getTipoVinculoUsuarioExterno());
		testEntityManager.persist(usuarioAD);

		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persist(sc);
		MockHttpSession session = new MockHttpSession();
		session.setAttribute(COUNT_NOTIFICACOES, 3);
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoes/aceitar").param("id", "1").session(session)
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoes/listar-solicitacoes")).andReturn();
		SolicitacaoCadastro response = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.AGUARDANDO, response.getStatus());
		Assertions.assertEquals("IMD/UNIDADES/EXTERNO", response.getUsuarioAD().getTipoVinculo().getCaminho());
		Assertions.assertEquals(2, session.getAttribute(COUNT_NOTIFICACOES));
		Mockito.verify(emailService, Mockito.only()).enviarEmailAceitarSolicitacaoCadastro(sc);
	}

	@Test
	@DisplayName("Dado que a solicitação de cadastro seja de um usuário do tipo empresa, espera-se que o gestor do parque consiga aprovar")
	void aceitarSolicitacaoAsGestorParqueTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD.setTipoVinculo(getTipoVinculoEmpresa());
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		sc = testEntityManager.persistAndFlush(sc);
		MockHttpSession session = new MockHttpSession();
		session.setAttribute(COUNT_NOTIFICACOES, 3);
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoes/aceitar").param("id", "1").session(session)
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoes/listar-solicitacoes"))
				.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem",
						Matchers.hasProperty("tipo", Matchers.equalTo("success"))))
				.andReturn();
		SolicitacaoCadastro response = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.AGUARDANDO, response.getStatus());
		Assertions.assertEquals(2, session.getAttribute(COUNT_NOTIFICACOES));
		Mockito.verify(emailService, Mockito.only()).enviarEmailAceitarSolicitacaoCadastro(sc);
	}

	@Test
	@DisplayName("Ao aceitar uma solicitação, dado que não seja um usuário do tipo empresa, espera-se que o usuário não tenha permissão para isso e dê o status 403 - Forbidden")
	void aceitarSolicitacaoAsGestorParqueSemPermissaoTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		sc = testEntityManager.persistAndFlush(sc);
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoes/aceitar").param("id", "1")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.status().isForbidden()).andReturn();
	}

	// =========================================================================
	// Testes em rejeitarSolicitacao(/solicitacoes/rejeitar)
	// =========================================================================

	@Test
	@DisplayName("Ao rejeitar uma solicitação, espera-se que passe para o status REJEITADO")
	void rejeitarSolicitacaoTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persist(sc);
		MockHttpSession session = new MockHttpSession();
		session.setAttribute(COUNT_NOTIFICACOES, 3);
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoes/rejeitar").session(session)
				.param("id-solicitacao", "1").param("justificativa", "Não é aluno")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoes/listar-solicitacoes")).andReturn();
		SolicitacaoCadastro response = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.REJEITADO, response.getStatus());
		Assertions.assertEquals("Não é aluno", response.getMotivoRejeicao());
		Assertions.assertEquals(2, session.getAttribute(COUNT_NOTIFICACOES));
		Mockito.verify(emailService, Mockito.only()).enviarEmailRejeitarSolicitacaoCadastro(sc);
	}

	@Test
	@DisplayName("Ao rejeitar uma solicitação que não existe, espera-se que um erro seja disparado")
	void rejeitarSolicitacaoInexistenteTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persistAndFlush(sc);
		MockHttpSession session = new MockHttpSession();
		session.setAttribute(COUNT_NOTIFICACOES, 3);
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoes/rejeitar").session(session)
				.param("id-solicitacao", "2").param("justificativa", "Não é aluno")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.flash().attribute("layoutMensagem",
						Matchers.hasProperty("tipo", Matchers.equalTo("danger"))))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/solicitacoes/listar-solicitacoes")).andReturn();
		SolicitacaoCadastro response = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, response.getStatus());
		Assertions.assertNull(response.getMotivoRejeicao());
		Assertions.assertEquals(3, session.getAttribute(COUNT_NOTIFICACOES));
		Mockito.verify(emailService, Mockito.never()).enviarEmailRejeitarSolicitacaoCadastro(sc);

		response = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertNull(response);
	}

	@Test
	@DisplayName("Ao rejeitar uma solicitação, dado que não seja um usuário do tipo empresa, espera-se que o usuário não tenha permissão para isso e dê o status 403 - Forbidden")
	void rejeitarSolicitacaoAsGestorParqueSemPermissaoTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		sc = testEntityManager.persistAndFlush(sc);
		mockMvc.perform(MockMvcRequestBuilders.post("/admin/solicitacoes/rejeitar").param("id-solicitacao", "1")
				.param("justificativa", "Não é aluno").with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getGestorParqueUser())))
				.andExpect(MockMvcResultMatchers.status().isForbidden()).andReturn();
	}

	// =========================================================================
	// Testes em obterCaminhoUsuario(/admin/solicitacoes/obter-caminho-usuario)
	// =========================================================================

	@Test
	@DisplayName("Ao obter o caminho de um usuário discente espera-se que se retorne o caminho referente aos dados de configuração")
	void obterCaminhoUsuarioDiscenteTest() throws Exception {
		testEntityManager.persist(criarDadosConfiguracao());
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persist(sc);

		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/obter-caminho-usuario").param("id", "1")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.status().is(200))
				.andExpect(MockMvcResultMatchers.content().string("dn/dados")).andReturn();
	}

	@Test
	@DisplayName("Ao obter o caminho de um usuário externo espera-se que se retorne o caminho referente ao seu vínculo")
	void obterCaminhoUsuarioExternoTest() throws Exception {
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD = transformarEmUsuarioExterno(usuarioAD);
		usuarioAD.setTipoVinculo(getTipoVinculoUsuarioExterno());
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persist(sc);

		LdapAPIClient ldapApiClientInject = new LdapAPIClient();
		Mockito.when(ldapApiClient.obterCaminho(usuarioAD, null)).thenReturn(ldapApiClientInject.obterCaminho(usuarioAD, null));

		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/obter-caminho-usuario").param("id", "1")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.status().is(200))
				.andExpect(MockMvcResultMatchers.content().string("IMD/UNIDADES/EXTERNO")).andReturn();
	}

	@Test
	@DisplayName("Ao obter o caminho de um usuário servidor espera-se que se retorne o caminho referente ao setor ou unidade nos quais está vinculado")
	void obterCaminhoUsuarioServidorTest() throws Exception {
		UsuarioAD usuarioAD = criarServidor();
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persist(sc);

		LdapAPIClient ldapApiClientInject = new LdapAPIClient();
		Mockito.when(ldapApiClient.obterCaminho(usuarioAD, null)).thenReturn(ldapApiClientInject.obterCaminho(usuarioAD, null));

		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/obter-caminho-usuario").param("id", "1")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.status().is(200))
				.andExpect(MockMvcResultMatchers.content().string("IMD/CIVT/DTI")).andReturn();
	}

	@Test
	@DisplayName("Ao obter o caminho de um usuário servidor com setor nulo espera-se que se retorne o caminho referente a unidade a qual está vinculado")
	void obterCaminhoUsuarioServidorSetorNuloTest() throws Exception {
		UsuarioAD usuarioAD = criarServidor();
		usuarioAD.setSetor(null);
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persist(sc);

		LdapAPIClient ldapApiClientInject = new LdapAPIClient();
		Mockito.when(ldapApiClient.obterCaminho(usuarioAD, null)).thenReturn(ldapApiClientInject.obterCaminho(usuarioAD, null));

		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/obter-caminho-usuario").param("id", "1")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.status().is(200))
				.andExpect(MockMvcResultMatchers.content().string("caminho/imd")).andReturn();
	}

	@Test
	@DisplayName("Se não for possível definir o caminho do usuário, espera-se mostrar uma mensagem indicando que o caminho será definido posteriormente")
	void obterCaminhoUsuarioExcecaoTest() throws Exception {
		UsuarioAD usuarioAD = criarServidor();
		testEntityManager.persist(usuarioAD);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioAD);
		testEntityManager.persist(sc);

		Mockito.when(ldapApiClient.obterCaminho(usuarioAD, null)).thenReturn("");

		mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/obter-caminho-usuario").param("id", "1")
				.with(SecurityMockMvcRequestPostProcessors.csrf())
				.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.status().is(200)).andExpect(MockMvcResultMatchers.content()
						.string("A ser definido dependendo da unidade/setor ou do tipo de vínculo"))
				.andReturn();
	}

	@Test
	@DisplayName("Se não for possível o LDAP obter o caminho do usuário, espera-se que retorne uma mensagem de erro")
	void obterCaminhoSolicitacaoInexistenteTest() throws Exception {
		ServletException nestedServletException = Assertions.assertThrows(ServletException.class, () -> {
			mockMvc.perform(MockMvcRequestBuilders.get("/admin/solicitacoes/obter-caminho-usuario").param("id", "1")
					.with(SecurityMockMvcRequestPostProcessors.csrf())
					.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())));
		});

		Assertions.assertTrue(nestedServletException.getCause() instanceof NegocioException);
		Assertions.assertEquals("solicitacao_nao_existe", nestedServletException.getCause().getMessage());
	}
}
