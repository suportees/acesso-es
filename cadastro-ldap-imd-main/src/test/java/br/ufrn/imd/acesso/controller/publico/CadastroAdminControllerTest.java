package br.ufrn.imd.acesso.controller.publico;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.dto.UsuarioDto;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.repository.RecaptchaService;
import br.ufrn.imd.acesso.services.AcessoEmailService;
import br.ufrn.imd.imdevframe.model.Usuario;

@ExtendWith(SpringExtension.class)
@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
@TestPropertySource(properties = {"classpath:application.properties", "classpath:global.properties"})
class CadastroAdminControllerTest extends GenericControllerTest{
	
	@InjectMocks
	private CadastroUsuarioADController indexController;
	
	@MockBean
	private SinfoAPIClient apiClient;
	
	@MockBean
	private LdapAPIClient ldapApiClient;
	
	@MockBean
	private AcessoEmailService emailService;
	
	@MockBean
	private RecaptchaService recaptchaService;

	private static final String USUARIO = "usuario";

	private static final String USUARIO_LOGADO = "usuarioLogado";
	
	@BeforeEach
	void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
		initData();
	}
	

	List<UsuarioAD> criarListaUsuarioAD(UsuarioAD... usuarioLista){
		List<UsuarioAD> lista = new ArrayList<UsuarioAD>();
		for(UsuarioAD usuario: usuarioLista) {
			lista.add(usuario);
		}
		return lista;
	}

	@Override
	protected void resetData() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro_usuario RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_dados_redefinicao_senha RESTART WITH 1").executeUpdate();
	}
	
	//=========================================================================
	//Testes em cadastroAdminApi (/cadastro-admin-api)
	//=========================================================================
	
	@Test
	@DisplayName("Caso não exista nenhuma solicitação de cadastro em andamento, o sistema deve redirecionar para cadastro-admin-api e adicionar os objetos de usuário e assim o cadastro correrá normalmente")
	void cadastroAdminApi() throws Exception {	
		Usuario usuario = criarUsuario();
		MockHttpSession sessionMock = new MockHttpSession();
		Mockito.when(apiClient.carregarUsuarioAPI("code")).thenReturn(usuario);
		Mockito.when(apiClient.verificarPossuiVinculoServidor(Mockito.any(Usuario.class))).thenReturn(true);
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/cadastro-admin-api")
			.param("code", "code")
			.session(sessionMock)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro-admin/cadastro-admin-api"))
			.andExpect(MockMvcResultMatchers.model().attribute("code", "code"))
			.andReturn();
		
		Usuario usuarioModel = (Usuario) mvcResult.getModelAndView().getModelMap().get(USUARIO);
		Assertions.assertEquals("usuario", usuarioModel.getLogin());
		Assertions.assertEquals("Pessoa Teste", usuarioModel.getPessoa().getNome());
	}
	
	@Test
	@DisplayName("Caso já exista solicitação de cadastro em andamento, o sistema não deve permitir que o cadastro continue e dar uma mensagem")
	void cadastroAdminApiSolicitacaoJaExisteTest() throws Exception {	
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		usuario = testEntityManager.persist(usuario);
		testEntityManager.persist(criarSolicitacaoCadastroUsuario(null, EnumStatusSolicitacao.SOLICITADO, usuario));
		MockHttpSession sessionMock = new MockHttpSession();
		Mockito.when(apiClient.carregarUsuarioAPI("code")).thenReturn(usuario);
		Mockito.when(apiClient.verificarPossuiVinculoServidor(Mockito.any(Usuario.class))).thenReturn(true);
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/cadastro-admin-api")
			.param("code", "code")
			.session(sessionMock)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/processar-logout"))
			.andExpect(MockMvcResultMatchers.model().attribute("usuario", Matchers.nullValue()))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Assertions.assertEquals(CodigoMensagem.SOLICITACAO_JA_EXISTE, mvcResult.getFlashMap().get("codigoMensagem"));
	}
	
	@Test
	@DisplayName("Caso já exista solicitação de cadastro rejeitada, o sistema deve permitir que o usuário consiga fazer um novo cadastro")
	void cadastroAdminApiSolicitacaoRejeitadaTest() throws Exception {	
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		usuario = testEntityManager.persist(usuario);
		testEntityManager.persist(criarSolicitacaoCadastroUsuario(null, EnumStatusSolicitacao.REJEITADO, usuario));
		MockHttpSession sessionMock = new MockHttpSession();
		Mockito.when(apiClient.carregarUsuarioAPI("code")).thenReturn(usuario);
		Mockito.when(apiClient.verificarPossuiVinculoServidor(Mockito.any(Usuario.class))).thenReturn(true);
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/cadastro-admin-api")
			.param("code", "code")
			.session(sessionMock)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro-admin/cadastro-admin-api"))
			.andExpect(MockMvcResultMatchers.model().attribute("code", "code"))
			.andReturn();
		
		Usuario usuarioModel = (Usuario) mvcResult.getModelAndView().getModelMap().get(USUARIO);
		Assertions.assertEquals("usuario", usuarioModel.getLogin());
		Assertions.assertEquals("Pessoa Teste", usuarioModel.getPessoa().getNome());
	}
	
	@Test
	@DisplayName("Caso o usuário exista e já tenha finalizado o cadastro, a ação esperada é logar o usuário")
	void cadastroAdminApiSolicitacaoFinalizadaLogarUsuarioTest() throws Exception {	
		Usuario usuario = testEntityManager.persist(criarUsuario());
		testEntityManager.persist(criarSolicitacaoCadastroUsuario(null, EnumStatusSolicitacao.FINALIZADO, usuario));
		MockHttpSession sessionMock = new MockHttpSession();
		Mockito.when(apiClient.carregarUsuarioAPI("code")).thenReturn(usuario);
		Mockito.when(apiClient.verificarPossuiVinculoServidor(Mockito.any(Usuario.class))).thenReturn(true);
		mockMvc.perform(MockMvcRequestBuilders.get("/cadastro-admin-api")
			.param("code", "code")
			.session(sessionMock)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/usuarioAD/listar"))
			.andReturn();
		
		Assertions.assertNotNull(sessionMock.getAttribute(USUARIO_LOGADO));
	}
	
	@Test
	@DisplayName("Caso o usuário exista e já tenha finalizado o cadastro, mesmo se não tiver o vínculo de servidor, deve ser possível logar")
	void cadastroAdminApiSolicitacaoFinalizadaLogarUsuarioSemVinculoServidorTest() throws Exception {	
		Usuario usuario = testEntityManager.persist(criarUsuario());
		testEntityManager.persist(criarSolicitacaoCadastroUsuario(null, EnumStatusSolicitacao.FINALIZADO, usuario));
		MockHttpSession sessionMock = new MockHttpSession();
		Mockito.when(apiClient.carregarUsuarioAPI("code")).thenReturn(usuario);
		Mockito.when(apiClient.verificarPossuiVinculoServidor(Mockito.any(Usuario.class))).thenReturn(false);
		mockMvc.perform(MockMvcRequestBuilders.get("/cadastro-admin-api")
			.param("code", "code")
			.session(sessionMock)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/usuarioAD/listar"))
			.andReturn();
		
		Assertions.assertNotNull(sessionMock.getAttribute(USUARIO_LOGADO));
	}
	
	@Test
	@DisplayName("Caso o usuário não possua vínculo como servidor, espera-se que o cadastro seja barrado")
	void cadastroAdminApiNaoPossuiVinculoServidorTest() throws Exception {	
		Usuario usuario = criarUsuario();
		usuario.setAtivo(false);
		usuario = testEntityManager.persist(usuario);
		MockHttpSession sessionMock = new MockHttpSession();
		Mockito.when(apiClient.carregarUsuarioAPI("code")).thenReturn(usuario);
		Mockito.when(apiClient.verificarPossuiVinculoServidor(Mockito.any(Usuario.class))).thenReturn(false);
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/cadastro-admin-api")
			.param("code", "code")
			.session(sessionMock)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/processar-logout"))
			.andExpect(MockMvcResultMatchers.model().attribute("usuario", Matchers.nullValue()))
			.andReturn();
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Assertions.assertEquals(CodigoMensagem.NAO_POSSUI_VINCULO_SERVIDOR, mvcResult.getFlashMap().get("codigoMensagem"));
	}
	
	@Test
	@DisplayName("Caso o usuário exista no banco e com o vínculo ativo, espera-se que seja possível logar")
	void cadastroAdminApiLoginUsuarioCadastradoTest() throws Exception {	
		Usuario usuario = criarUsuario();
		usuario.setAtivo(true);
		usuario = testEntityManager.persist(usuario);
		MockHttpSession sessionMock = new MockHttpSession();
		Mockito.when(apiClient.carregarUsuarioAPI("code")).thenReturn(usuario);
		Mockito.when(apiClient.verificarPossuiVinculoServidor(Mockito.any(Usuario.class))).thenReturn(false);
		mockMvc.perform(MockMvcRequestBuilders.get("/cadastro-admin-api")
			.param("code", "code")
			.session(sessionMock)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/usuarioAD/listar"))
			.andReturn();
		
		Assertions.assertNotNull(sessionMock.getAttribute(USUARIO_LOGADO));
	}
	
	//=========================================================================
	//Testes em enviarSolicitacaoCadastroAdmin (/enviar-solicitacao-cadastro-admin)
	//=========================================================================
	
	private LinkedMultiValueMap<String, String> criarParametrosProcessarCadastroAdm(UsuarioDto usuarioDto) throws Exception {
		LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
		requestParams.add("cpf", usuarioDto.getCpf());
		requestParams.add("login", usuarioDto.getLogin());
		requestParams.add("nome", usuarioDto.getNome());
		requestParams.add("urlFotoApi", usuarioDto.getUrlFotoAPI());
		requestParams.add("dataNascimento", new SimpleDateFormat("yyyy-MM-dd").format(usuarioDto.getDataNascimento()) );
		return requestParams;
	}
	
//	@Test
//	@DisplayName("Ao enviar uma solicitação de cadastro para admin, espera-se que a solicitação seja criada")
//	void enviarSolicitacaoCadastroAdminTest() throws Exception {
//		MockHttpSession mockSession = new MockHttpSession();
//		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
//		UsuarioDto usuarioDto = new UsuarioDto.Builder()
//				.nome("Novo admin")
//				.cpf("58874936079")
//				.dataNascimento(new SimpleDateFormat("yyyy-MM-dd").parse("1991-11-11"))
//				.email("desenvteste@imd.ufrn.br")
//				.login("novoadmin")
//				.build();
//		MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/enviar-solicitacao-cadastro-admin")
//			.session(mockSession)
//			.params(criarParametrosProcessarCadastroAdm(usuarioDto))
//			.with(SecurityMockMvcRequestPostProcessors.csrf()))
//				.andExpect(MockMvcResultMatchers.redirectedUrl("/processar-logout"))
//			.andReturn();
//
//		Assertions.assertEquals("info", result.getFlashMap().get("tipoMensagem"));
//		Assertions.assertEquals(CodigoMensagem.SOLICITACAO_ADMIN_ENVIADA, result.getFlashMap().get("codigoMensagem"));
//
//		SolicitacaoCadastroUsuario scu = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
//		Assertions.assertEquals("novoadmin", scu.getUsuario().getLogin());
//	}
	
//	@Test
//	@DisplayName("Ao enviar uma solicitação de cadastro para admin, dado que a solicitação já exista espera-se que não seja possível criar uma nova solicitação")
//	void enviarSolicitacaoCadastroAdminJaExisteTest() throws Exception {
//		MockHttpSession mockSession = new MockHttpSession();
//		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
//		Usuario usuario = testEntityManager.persist(criarUsuario());
//		SolicitacaoCadastroUsuario scu = new SolicitacaoCadastroUsuario();
//		scu.setStatus(EnumStatusSolicitacao.SOLICITADO);
//		scu.setUsuario(usuario);
//		testEntityManager.persist(scu);
//
//		UsuarioDto usuarioDto = usuarioConverter.toDto(usuario);
//		MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/enviar-solicitacao-cadastro-admin")
//			.session(mockSession)
//			.params(criarParametrosProcessarCadastroAdm(usuarioDto))
//			.with(SecurityMockMvcRequestPostProcessors.csrf()))
//			.andExpect(MockMvcResultMatchers.redirectedUrl("/processar-logout"))
//			.andReturn();
//
//		Assertions.assertEquals("warning", result.getFlashMap().get("tipoMensagem"));
//		Assertions.assertEquals(CodigoMensagem.SOLICITACAO_JA_EXISTE, result.getFlashMap().get("codigoMensagem"));
//
//		//Assegura que a solicitação existente não mudou de status
//		scu = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
//		Assertions.assertEquals("usuario", scu.getUsuario().getLogin());
//		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO ,scu.getStatus());
//		//Assegura que nenhuma nova solicitacao foi criada
//		scu = testEntityManager.find(SolicitacaoCadastroUsuario.class, 2);
//		Assertions.assertNull(scu);
//	}
		
//	@Test
//	@DisplayName("Ao enviar uma solicitação de cadastro para admin, dado que a solicitação anterior tenha sido rejeitada, espera-se que seja possível criar uma nova")
//	void enviarSolicitacaoCadastroAdminAnteriorRejeitadaTest() throws Exception {
//		MockHttpSession mockSession = new MockHttpSession();
//		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
//		Usuario usuario = testEntityManager.persist(criarUsuario());
//		SolicitacaoCadastroUsuario scu = new SolicitacaoCadastroUsuario();
//		scu.setStatus(EnumStatusSolicitacao.REJEITADO);
//		scu.setUsuario(usuario);
//		testEntityManager.persist(scu);
//		UsuarioDto usuarioDto = new UsuarioDto.Builder()
//			.nome(usuario.getPessoa().getNome())
//			.cpf(usuario.getPessoa().getCpf())
//			.dataNascimento(new SimpleDateFormat("yyyy-MM-dd").parse("1991-11-11"))
//			.email(usuario.getPessoa().getEmail())
//			.login(usuario.getLogin())
//			.build();
//		MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/enviar-solicitacao-cadastro-admin")
//			.session(mockSession)
//			.params(criarParametrosProcessarCadastroAdm(usuarioDto))
//			.with(SecurityMockMvcRequestPostProcessors.csrf()))
//			.andExpect(MockMvcResultMatchers.redirectedUrl("/processar-logout"))
//			.andReturn();
//
//		Assertions.assertEquals("info", result.getFlashMap().get("tipoMensagem"));
//		Assertions.assertEquals(CodigoMensagem.SOLICITACAO_ADMIN_ENVIADA, result.getFlashMap().get("codigoMensagem"));
//
//		SolicitacaoCadastroUsuario scuBanco = testEntityManager.find(SolicitacaoCadastroUsuario.class, 1);
//		Assertions.assertEquals("usuario", scuBanco.getUsuario().getLogin());
//		Assertions.assertEquals(EnumStatusSolicitacao.REJEITADO ,scu.getStatus());
//
//		scuBanco = testEntityManager.find(SolicitacaoCadastroUsuario.class, 2);
//		Assertions.assertEquals("usuario", scuBanco.getUsuario().getLogin());
//		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO ,scuBanco.getStatus());
//	}
	
	UsuarioAD mockSalvarDadosAD(UsuarioAD usuarioAD) {
		usuarioAD.setDn("dn");
		usuarioAD.setAtivo(true);
		usuarioAD.setDataExpiraCadastro(new Date());
		return usuarioAD;
	}
}
