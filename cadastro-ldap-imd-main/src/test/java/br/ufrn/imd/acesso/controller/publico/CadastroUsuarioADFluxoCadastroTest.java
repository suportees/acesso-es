package br.ufrn.imd.acesso.controller.publico;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;


import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;

import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.Setor;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.Unidade;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.repository.RecaptchaService;
import br.ufrn.imd.acesso.services.AcessoEmailService;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.model.Mensagem;
import org.springframework.web.servlet.ModelAndView;

@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
class CadastroUsuarioADFluxoCadastroTest extends GenericControllerTest{
	
	private static final String PROCESSAR_LOGOUT = "/processar-logout";

	@InjectMocks
	private CadastroUsuarioADController cadastroUsuarioADController;
	
	@MockBean
	private SinfoAPIClient apiClient;
	
	@MockBean
	private LdapAPIClient ldapApiClient;

	@MockBean
	private AcessoEmailService emailService;
	
	@MockBean
	private RecaptchaService recaptchaService;
	
	private static final String LISTA_USUARIO_AD = "listaUsuarioAD";

	@BeforeEach
	void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
		initData();
	}
	

	List<UsuarioAD> criarListaUsuarioAD(UsuarioAD... usuarioLista){
		return Arrays.asList(usuarioLista);
	}

	private void initUsuarioAD(UsuarioAD usuarioAD){
		testEntityManager.persist(usuarioAD);
	}
	
	private void persistSolicitacaoCadastro(SolicitacaoCadastro sc) {
		testEntityManager.persist(sc);
		System.out.println(">>>>>>>>>>>>>>>>> solicitação cadastro criada: "+sc.getId()+" <<<<<<<<<<<<<<<<<<<");
	}
	
	private void initSetores(){
		Unidade unidade = new Unidade();
		unidade.setNome("Unidade 1");
		unidade.setCaminho("caminho/unidade1");
		testEntityManager.persist(unidade);
		unidade = new Unidade();
		unidade.setNome("Unidade 2");
		unidade.setCaminho("caminho/unidade2");
		testEntityManager.persist(unidade);
		Setor setor = new Setor();
		setor.setNome("Setor 1");
		setor.setCaminho("caminho/unidade1/setor");
		testEntityManager.persist(setor);
		setor = new Setor();
		setor.setNome("Setor 2");
		setor.setCaminho("caminho/unidade2/setor");
		testEntityManager.persist(setor);
	}
	
	@Override
	protected void resetData() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro_usuario RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_dados_redefinicao_senha RESTART WITH 1").executeUpdate();
	}
		
	//=========================================================================
	//Testes em escolherVinculo (/escolher-vinculo)
	//=========================================================================
	
	UsuarioAD sincronizarSituacaoUsuarioADMock(UsuarioAD usuarioAD, String codigoMensagem) throws NegocioException{
		if(codigoMensagem == null) {
			return usuarioAD;
		}else {
			throw new NegocioException(codigoMensagem);
		}
	}
	
	@Test
	@DisplayName("Dado que o usuário possui um vínculo único de discente, espera-se que esse vínculo seja retornado")
	void escolherVinculoPossuiVinculoUnicoTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD(criarDiscenteAtivoCursoIMD("66786465099")));
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/escolher-vinculo/66786465099/3")
		.param("code", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.redirectedUrl("/processar-escolher-vinculo"))
		.andReturn();
		List<UsuarioAD> lista = (List<UsuarioAD>) mvcResult.getRequest().getSession().getAttribute(LISTA_USUARIO_AD);
		UsuarioAD response = lista.get(0);
		Assertions.assertEquals("Pessoa Teste", response.getNome());
		Assertions.assertEquals("2011111111", response.getMatricula());
		Assertions.assertEquals(1, response.getIdCurso());
		Assertions.assertTrue(response.isPossuiVinculoIMD());
		Assertions.assertFalse(response.isAtualizarCadastro());
		Assertions.assertEquals("a0s9g9r7b8d76sdf9", codigo);
	}

	@Test
	@DisplayName("Dado que já tenha um registro de cadastro no banco, dado que o cadastro tenha expirado, espera-se que vá para a opção atualizar cadastro")
	void escolherVinculoAtualizarCadastroTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		UsuarioAD usuario = criarDiscenteAtivoCursoIMD("66786465099");
		usuario.setDataExpiraCadastro(new Date());
		initUsuarioAD(usuario);
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD(usuario));
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/escolher-vinculo/"+usuario.getCpf()+"/3")
		.param("code", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.redirectedUrl("/processar-escolher-vinculo"))
		.andReturn();
		List<UsuarioAD> lista = (List<UsuarioAD>) mvcResult.getRequest().getSession().getAttribute(LISTA_USUARIO_AD);
		UsuarioAD response = lista.get(0);
		Assertions.assertEquals("Pessoa Teste", response.getNome());
		Assertions.assertEquals("2011111111", response.getMatricula());
		Assertions.assertEquals(1, response.getIdCurso());
		Assertions.assertTrue(response.isPossuiVinculoIMD());
		Assertions.assertTrue(response.isAtualizarCadastro());
		Assertions.assertEquals("a0s9g9r7b8d76sdf9", codigo);
	}
	
	@Test
	@DisplayName("Dado que o usuário possui um vínculo com situacao matricula invalida, é esperado erro")
	void escolherVinculoDoisVinculosTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		UsuarioAD usuario = criarDiscenteAtivoCursoIMD("66786465099");
		UsuarioAD usuario2 = criarDiscenteAtivoCursoIMD("66786465099");
		usuario2.setIdCurso(2);
		usuario.setSituacaoMatriculaValida(false);
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD(usuario, usuario2));

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/escolher-vinculo/"+usuario.getCpf()+"/3")
		.param("code", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("public/cadastro/escolher-vinculo"))
		.andReturn();
		List<UsuarioAD> lista = (List<UsuarioAD>) mvcResult.getRequest().getSession().getAttribute(LISTA_USUARIO_AD);
		Assertions.assertEquals(2, lista.size());
	}
	
	@Test
	@DisplayName("Dado que o usuário não possui um vínculo ativo, é esperado erro")
	void escolherVinculoNaoPossuiVinculoTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD());
		getTipoVinculoDiscente().getId();
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/escolher-vinculo/36565318034/3")
		.param("code", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		List<UsuarioAD> lista = (List<UsuarioAD>) mvcResult.getRequest().getSession().getAttribute(LISTA_USUARIO_AD);
		Assertions.assertNull(lista);
	}
	
	//=================================================================================
	//Testes em processarEscolherVinculo(/processar-escolher-vinculo)
	//=================================================================================
	
	private UsuarioAD atualizarCadastroTrue(UsuarioAD object){
		object.setAtualizarCadastro(true);
		return object;
	}
	
	@Test
	@DisplayName("Ao processar e escolher vinculo, caso não tenha usuarioADRadio espera-se que o primeiro vínculo da lista seja selecionado")
	void processarEscolherVinculoTest() throws Exception {
		initSetores();

		UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
		UsuarioAD usuario2 = criarDiscenteAtivoCursoIMD();
		usuario2.setNome("Pessoa Teste 2");
		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute(LISTA_USUARIO_AD, criarListaUsuarioAD(usuario, usuario2));
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> i.getArguments()[0]);
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/processar-escolher-vinculo")
			.session(mockSession)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-dados-cadastro"))
			.andReturn();
		
		List<Unidade> unidadeLista = (List<Unidade>) mvcResult.getModelAndView().getModelMap().get("unidadeLista");
		List<Setor> setorLista = (List<Setor>) mvcResult.getModelAndView().getModelMap().get("setorLista");
		UsuarioAD usuarioAD = (UsuarioAD) mvcResult.getModelAndView().getModelMap().get("usuarioAD");
		Assertions.assertEquals(2, setorLista.size());
		Assertions.assertEquals(2, unidadeLista.size());
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
	}
	
	@Test
	@DisplayName("Ao processar e escolher vinculo, caso não tenha situação de matrícula válida, espera-se que não seja possível prosseguir ")
	void processarEscolherVinculoSituacaoInvalidaTest() throws Exception {
		initSetores();

		UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
		usuario.setSituacaoMatriculaValida(false);
		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute(LISTA_USUARIO_AD, criarListaUsuarioAD(usuario));
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> i.getArguments()[0]);
		mockMvc.perform(MockMvcRequestBuilders.get("/processar-escolher-vinculo")
			.session(mockSession)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.flash().attribute("codigoMensagem", Matchers.equalTo(CodigoMensagem.SITUACAO_INVALIDA)))
			.andExpect(MockMvcResultMatchers.flash().attribute("tipoMensagem", Matchers.equalTo("warning")));
	}
	
	@Test
	@DisplayName("Ao processar e escolher vinculo, caso usuarioADRadio seja 1 espera-se que o segundo vínculo da lista seja selecionado")
	void processarEscolherVinculoSegundaOpcaoTest() throws Exception {
		initSetores();

		UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
		UsuarioAD usuario2 = criarDiscenteAtivoCursoIMD();
		usuario2.setNome("Pessoa Teste 2");
		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute(LISTA_USUARIO_AD, criarListaUsuarioAD(usuario, usuario2));
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> i.getArguments()[0]);
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/processar-escolher-vinculo")
			.param("usuarioADRadio", "1")
			.session(mockSession)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-dados-cadastro"))
			.andReturn();
		
		List<Unidade> unidadeLista = (List<Unidade>) mvcResult.getModelAndView().getModelMap().get("unidadeLista");
		List<Setor> setorLista = (List<Setor>) mvcResult.getModelAndView().getModelMap().get("setorLista");
		UsuarioAD usuarioAD = (UsuarioAD) mvcResult.getModelAndView().getModelMap().get("usuarioAD");
		Assertions.assertEquals(2, setorLista.size());
		Assertions.assertEquals(2, unidadeLista.size());
		Assertions.assertEquals("Pessoa Teste 2", usuarioAD.getNome());
	}
	
	@Test
	@DisplayName("Ao processar e escolher vinculo, caso o usuário em questão já tenha cadastro, espera-se que não seja possível continuar")
	void processarEscolherVinculoNegocioExceptionTest() throws Exception {
		initSetores();

		UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
		UsuarioAD usuario2 = criarDiscenteAtivoCursoIMD();
		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute(LISTA_USUARIO_AD, criarListaUsuarioAD(usuario, usuario2));
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenThrow(new NegocioException(CodigoMensagem.USUARIO_DADOS_JA_EXISTE));
		
		mockMvc.perform(MockMvcRequestBuilders.get("/processar-escolher-vinculo")
			.session(mockSession)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andExpect(MockMvcResultMatchers.flash().attribute("codigoMensagem", Matchers.equalTo(CodigoMensagem.USUARIO_DADOS_JA_EXISTE)))
			.andExpect(MockMvcResultMatchers.flash().attribute("tipoMensagem", Matchers.equalTo("warning")))
			.andReturn();
	}
	@Test
	@DisplayName("Ao processar e escolher vinculo, caso possuiVinculoIMD seja false, ir para a tela de solicitação de cadastro")
	void processarEscolherVinculoNaoPossuiVinculoIMDTest() throws Exception {
		initSetores();

		UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
		usuario.setPossuiVinculoIMD(false);
		UsuarioAD usuario2 = criarDiscenteAtivoCursoIMD();
		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute(LISTA_USUARIO_AD, criarListaUsuarioAD(usuario, usuario2));
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> atualizarCadastroTrue((UsuarioAD) i.getArguments()[0]));
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/processar-escolher-vinculo")
				.session(mockSession)
				.with(SecurityMockMvcRequestPostProcessors.csrf()))
				.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-solicitar-cadastro"))
				.andReturn();
			
		UsuarioAD usuarioAD = (UsuarioAD) mvcResult.getModelAndView().getModelMap().get("usuarioAD");
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
	}
	
	@Test
	@DisplayName("Ao processar e escolher vinculo, caso possuiVinculoIMD seja false, ir para a tela de solicitação de cadastro")
	void processarEscolherVinculoPossuiSolicitacaoPendenteTest() throws Exception {
		initSetores();
		
		UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
		usuario.setPossuiVinculoIMD(false);
		initUsuarioAD(usuario);
		persistSolicitacaoCadastro(criarSolicitacaoCadastro(usuario));
		
		UsuarioAD usuario2 = criarDiscenteAtivoCursoIMD();
		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute(LISTA_USUARIO_AD, criarListaUsuarioAD(usuario, usuario2));
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> atualizarCadastroTrue((UsuarioAD) i.getArguments()[0]));
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/processar-escolher-vinculo")
			.session(mockSession)
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
				.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Assertions.assertEquals(CodigoMensagem.SOLICITACAO_JA_EXISTE, mvcResult.getFlashMap().get("codigoMensagem"));
	}
	
	//=================================================================================
	//Testes em processarCadastro(/processar-cadastro)
	//=================================================================================
	
	@Test
	@DisplayName("Ao processar o cadastro, espera-se que o usuario seja salvo no banco")
	void processarCadastroTest() throws Exception {
		initSetores();

		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
			.session(mockSession)
			.params(criarParametrosProcessarCadastro(usuarioParams))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro/cadastro-finalizado"))
			.andExpect(MockMvcResultMatchers.model().attributeExists("usuarioAD"))
			.andReturn();

		Mockito.verify(emailService, Mockito.times(1)).enviarEmailFinalizarCadastro(Mockito.any(UsuarioAD.class));

		UsuarioAD usuarioAD = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals("success", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Assertions.assertNotNull(usuarioAD.getDataExpiraCadastro());
		Assertions.assertEquals("dn", usuarioAD.getDn());
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertEquals("BTI", usuarioAD.getCurso());
		Assertions.assertEquals(1, usuarioAD.getIdApi());
		Assertions.assertTrue(usuarioAD.isFinalizouCadastro());
		Assertions.assertEquals("mail@si.ufrn.br", usuarioAD.getEmail());
	}
	
	@Test
	@DisplayName("Ao processar o cadastro como usuário externo, espera-se que o usuario seja salvo no banco e os tratamentos sejam realizados")
	void processarCadastroUsuarioExternoTest() throws Exception {
		TipoVinculo tv = getTipoVinculoEmpresa();
		UsuarioAD usuarioParams = testEntityManager.persistAndFlush(criarUsuarioADExternoProcessarCadastro(tv));
		usuarioParams.setNomeEmpresa("Empresa");
		usuarioParams.setLogin("pessoa.teste.318");
		testEntityManager.clear();
		UsuarioAD asd = testEntityManager.find(UsuarioAD.class, 1);
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
			.session(mockSession)
			.params(criarParametrosProcessarCadastro(usuarioParams))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro/cadastro-finalizado"))
			.andExpect(MockMvcResultMatchers.model().attributeExists("usuarioAD"))
			.andExpect(MockMvcResultMatchers.model().attribute("usuarioAD", Matchers.hasProperty("nomeEmpresa", Matchers.equalTo("Empresa"))))
			.andReturn();
		
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailFinalizarCadastro(Mockito.any(UsuarioAD.class));
		
		UsuarioAD usuarioAD = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals("success", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Assertions.assertNotNull(usuarioAD.getDataExpiraCadastro());
		Assertions.assertEquals("dn", usuarioAD.getDn());
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertEquals("pessoa.teste.318", usuarioAD.getLogin());
		Assertions.assertTrue(usuarioAD.isFinalizouCadastro());
		Assertions.assertEquals("mail@si.ufrn.br", usuarioAD.getEmail());
		Assertions.assertEquals(EnumTipoUsuario.EMPRESA, usuarioAD.getTipoVinculo().getTipoUsuario());
	}
	
	@Test
	@DisplayName("Ao processar o cadastro com um email invalido, espera-se que o usuario seja salvo no banco")
	void processarCadastroEmailInvalidoTest() throws Exception {
		initSetores();

		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setEmail("mailinvalido");
		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute("listaUsuarioAD", new ArrayList<UsuarioAD>());
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
			.session(mockSession)
			.params(criarParametrosProcessarCadastro(usuarioParams))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-dados-cadastro"))
			.andReturn();
		
		Mockito.verify(emailService, Mockito.never()).enviarEmailFinalizarCadastro(Mockito.any(UsuarioAD.class));
	}
	
	@Test
	@DisplayName("Ao processar o cadastro, caso aconteça uma NegocioException, espera-se que seja repassada para a tela")
	void processarCadastroNETest() throws Exception {
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute("listaUsuarioAD", new ArrayList<UsuarioAD>());
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenThrow(new NegocioException(CodigoMensagem.ERRO_OPERACAO));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
			.session(mockSession)
			.params(criarParametrosProcessarCadastro(usuarioParams))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-dados-cadastro"))
			.andExpect(MockMvcResultMatchers.model().attributeExists("usuarioAD"))
			.andReturn();
		
		Mockito.verify(emailService, Mockito.never()).enviarEmailFinalizarCadastro(Mockito.any(UsuarioAD.class));
		
		UsuarioAD usuarioAD = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals("warning", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Assertions.assertNull(usuarioAD);
	}
	
	@Test
	@DisplayName("Ao processar o cadastro como usuário externo, dado que haja um NegocioException na validação, espera-se que volte para o form")
	void processarCadastroUsuarioExternoNETest() throws Exception {
		TipoVinculo tv = getTipoVinculoUsuarioExterno();
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		usuarioParams = testEntityManager.persist(criarUsuarioADExternoProcessarCadastro(tv));
		usuarioParams.setLogin("pessoa.teste.318");
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenThrow(new NegocioException(CodigoMensagem.ERRO_OPERACAO));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
			.session(mockSession)
			.params(criarParametrosProcessarCadastro(usuarioParams))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-dados-cadastro"))
			.andReturn();
		
		UsuarioAD usuarioAD = (UsuarioAD) mvcResult.getModelAndView().getModelMap().get("usuarioAD");
		Mockito.verify(emailService, Mockito.never()).enviarEmailFinalizarCadastro(Mockito.any(UsuarioAD.class));
		Assertions.assertEquals(EnumTipoUsuario.USUARIO_EXTERNO, usuarioAD.getTipoVinculo().getTipoUsuario());
		Assertions.assertEquals("warning", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
	}
	
	@Test
	@DisplayName("Ao processar o cadastro pelo fluxo da solicitacao, espera-se que o usuario seja salvo no banco e a solicitacao finalizada")
	void processarCadastroFinalizarSolicitacaoTest() throws Exception {
		initSetores();
		
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setPossuiVinculoIMD(false);
		initUsuarioAD(usuarioParams);
		persistSolicitacaoCadastro(criarSolicitacaoCadastro(usuarioParams));
		
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
			.session(mockSession)
			.params(criarParametrosProcessarCadastro(usuarioParams))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.view().name("public/cadastro/cadastro-finalizado"))
			.andExpect(MockMvcResultMatchers.model().attributeExists("usuarioAD"))
			.andReturn();
		
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailFinalizarCadastro(Mockito.any(UsuarioAD.class));
		
		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, solicitacao.getStatus());
		
		UsuarioAD usuarioAD = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals("success", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Assertions.assertNotNull(usuarioAD.getDataExpiraCadastro());
		Assertions.assertEquals("dn", usuarioAD.getDn());
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertEquals("BTI", usuarioAD.getCurso());
		Assertions.assertEquals(1, usuarioAD.getIdApi());
		Assertions.assertTrue(usuarioAD.isFinalizouCadastro());
		Assertions.assertEquals("mail@si.ufrn.br", usuarioAD.getEmail());
	}

	@Disabled("teste falha se rodar em conjunto, os testes estão interferindo em outros ao salvar uma solicitação")
	@Test
	@DisplayName("Ao processar o cadastro em uma atualização de cadastro, espera-se que o usuario seja salvo no banco")
	void processarCadastroAtualizarCadastroTest() throws Exception {
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setPossuiVinculoIMD(false);
		initUsuarioAD(usuarioParams);
		persistSolicitacaoCadastro(criarSolicitacaoCadastro(usuarioParams));
		usuarioParams.setAtualizarCadastro(true);
		
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.atualizarCadastro(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
			.session(mockSession)
			.params(criarParametrosProcessarCadastro(usuarioParams))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.model().attributeExists("usuarioAD"))
			.andReturn();
		
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailFinalizarCadastro(Mockito.any(UsuarioAD.class));

		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, solicitacao.getStatus());
		
		UsuarioAD usuarioAD = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals("success", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Assertions.assertNotNull(usuarioAD.getDataExpiraCadastro());
		Assertions.assertEquals("dn", usuarioAD.getDn());
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertEquals("BTI", usuarioAD.getCurso());
		Assertions.assertEquals(1, usuarioAD.getIdApi());
		Assertions.assertTrue(usuarioAD.isFinalizouCadastro());
		Assertions.assertEquals("mail@si.ufrn.br", usuarioAD.getEmail());
	}

	@Test
	@DisplayName("Processar cadastro com SetorId nulo")
	void processarCadastroComSetorIdNuloTest() throws Exception{
		initSetores();

		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		Setor setor = new Setor();
		setor.setId(1);
		usuarioParams.setSetor(setor);

		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));

		MockHttpSession mockSession = new MockHttpSession();

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
				.session(mockSession)
				.params(criarParametrosProcessarCadastro(usuarioParams))
				.with(SecurityMockMvcRequestPostProcessors.csrf()))
				.andExpect(MockMvcResultMatchers.view().name("public/cadastro/cadastro-finalizado"))
				.andExpect(MockMvcResultMatchers.model().attributeExists("usuarioAD")).andReturn();

		Assertions.assertEquals("public/cadastro/cadastro-finalizado",mvcResult.getModelAndView().getViewName());
	}

	@Test
	@DisplayName("Processar cadastro com SetorNome não nulo")
	void processarCadastroComSetorNomeNaoNuloTest() throws Exception{
		initSetores();

		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setSetorNome("TESTE");

		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		MockHttpSession mockSession = new MockHttpSession();

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-cadastro")
						.session(mockSession)
						.params(criarParametrosProcessarCadastro(usuarioParams))
						.with(SecurityMockMvcRequestPostProcessors.csrf()))
				.andExpect(MockMvcResultMatchers.view().name("public/cadastro/cadastro-finalizado"))
				.andExpect(MockMvcResultMatchers.model().attributeExists("usuarioAD")).andReturn();

		Assertions.assertEquals("public/cadastro/cadastro-finalizado",mvcResult.getModelAndView().getViewName());

		UsuarioAD usuarioADResult = (UsuarioAD) mvcResult.getModelAndView().getModel().get("usuarioAD");
		Assertions.assertEquals("TESTE",usuarioADResult.getSetorNome());
	}
	
	UsuarioAD mockSalvarDadosAD(UsuarioAD usuarioAD) {
		usuarioAD.setDn("dn");
		usuarioAD.setAtivo(true);
		usuarioAD.setDataExpiraCadastro(new Date());
		return usuarioAD;
	}
	
	UsuarioAD criarUsuarioADExternoProcessarCadastro(TipoVinculo tv) {
		UsuarioAD usuarioAD = criarUsuarioADProcessarCadastro();
		usuarioAD.setCurso(null);
		usuarioAD.setIdCurso(null);
		usuarioAD.setNivel(null);
		usuarioAD.setIdApi(null);
		usuarioAD.setLogin(null);
		usuarioAD.setTipoVinculo(tv);
		return usuarioAD;
	}
	
	private LinkedMultiValueMap<String, String> criarParametrosProcessarCadastro(UsuarioAD usuarioAD) throws Exception {
		LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
		if(usuarioAD.getId() != null) {
			requestParams.add("id", String.valueOf(usuarioAD.getId()));
		}
		requestParams.add("login", usuarioAD.getLogin());
		requestParams.add("matricula", usuarioAD.getMatricula());
		requestParams.add("curso", usuarioAD.getCurso());
		requestParams.add("nivel", usuarioAD.getNivel());
		requestParams.add("cpf", usuarioAD.getCpf());
		requestParams.add("possuiVinculoIMD", String.valueOf(usuarioAD.isPossuiVinculoIMD()));
		requestParams.add("nome", usuarioAD.getNome());
		requestParams.add("dn", usuarioAD.getDn());
		requestParams.add("tipoVinculoId", String.valueOf(usuarioAD.getTipoVinculo().getId()));
		if(usuarioAD.getTipoVinculo().getTipoUsuario() == EnumTipoUsuario.DISCENTE) {
			requestParams.add("idCurso", String.valueOf(usuarioAD.getIdCurso()));
			requestParams.add("idApi", String.valueOf(usuarioAD.getIdApi()));
		}
		if(usuarioAD.getNomeEmpresa() != null) {
			requestParams.add("nomeEmpresa", String.valueOf(usuarioAD.getNomeEmpresa()));
		}
		requestParams.add("atualizarCadastro", String.valueOf(usuarioAD.isAtualizarCadastro()));
		requestParams.add("dataExpiraCadastro", new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
		requestParams.add("urlFotoAPI", usuarioAD.getUrlFotoApi());
		requestParams.add("tipoVinculoId", String.valueOf(usuarioAD.getTipoVinculo().getId()));
		requestParams.add("cargo", usuarioAD.getCargo());
		
		requestParams.add("setorNome", usuarioAD.getSetorNome());
		requestParams.add("sala", usuarioAD.getSala());
		requestParams.add("ramal", usuarioAD.getRamal());
		requestParams.add("email", usuarioAD.getEmail());
		requestParams.add("senha", usuarioAD.getSenha());
		return requestParams;
	}
	
	
	//=================================================================================
	//Testes em enviarSolicitacaoCadastro(/enviar-solicitacao-cadastro)
	//=================================================================================
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro, espera-se que o objeto solicitacaoCadastro seja criado")
	void enviarSolicitacaoCadastroTest() throws Exception {
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("info", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		UsuarioAD usuarioAD = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertEquals("BTI", usuarioAD.getCurso());
		Assertions.assertEquals(1, usuarioAD.getIdApi());
		Assertions.assertFalse(usuarioAD.isFinalizouCadastro());
		Assertions.assertEquals("mail@si.ufrn.br", usuarioAD.getEmail());
		
		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 1);
		//Assertions.assertEquals("filename.pdf", solicitacao.getArquivoIdentidade().getNomeOriginal());
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, solicitacao.getStatus());
		Assertions.assertEquals(1, solicitacao.getId());
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro, dado que não é um usuário externo, espera-se que seja possível prosseguir mesmo sem enviar um arquivo")
	void enviarSolicitacaoCadastroSemArquivoTest() throws Exception {
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "filename.pdf", "application/pdf", "".getBytes());		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("info", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro, caso já exista uma solicitação de cadastro, não é para ser permitido a criação")
	void enviarSolicitacaoCadastroJaExisteTest() throws Exception {
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setPossuiVinculoIMD(false);
		initUsuarioAD(usuarioParams);
		persistSolicitacaoCadastro(criarSolicitacaoCadastro(usuarioParams));

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		Long count = (Long) testEntityManager.getEntityManager().createQuery("select count (u) from UsuarioAD u").getSingleResult();
		Assertions.assertEquals(1, count);
		
		count = (Long) testEntityManager.getEntityManager().createQuery("select count (s) from SolicitacaoCadastro s").getSingleResult();
		Assertions.assertEquals(1, count);
		
		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, solicitacao.getStatus());
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro com parâmetros inválidos, espera-se que não seja possível criar a solicitação")
	void enviarSolicitacaoCadastroParametrosInvalidosTest() throws Exception {
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setEmail("email_invalido");
		MockHttpSession mockSession = new MockHttpSession();
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertNull(solicitacao);
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, espera-se que o objeto solicitacaoCadastro seja criado")
	void enviarSolicitacaoCadastroUsuarioExternoTest() throws Exception {
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(getTipoVinculoUsuarioExterno());
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("info", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		UsuarioAD usuarioAD = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertNull(usuarioAD.getLogin());
		Assertions.assertNull(usuarioAD.getIdApi());
		Assertions.assertNull(usuarioAD.getCurso());
		Assertions.assertEquals("31867897024", usuarioAD.getCpf());
		Assertions.assertEquals(EnumTipoUsuario.USUARIO_EXTERNO, usuarioAD.getTipoVinculo().getTipoUsuario());
		Assertions.assertEquals("mail@si.ufrn.br", usuarioAD.getEmail());
		Assertions.assertFalse(usuarioAD.isFinalizouCadastro());
		
		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, solicitacao.getStatus());
		Assertions.assertEquals(1, solicitacao.getId());
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como empresa, espera-se que o objeto solicitacaoCadastro seja criado")
	void enviarSolicitacaoCadastroUsuarioExternoEmpresaTest() throws Exception {
		TipoVinculo tv = getTipoVinculoEmpresa();
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		usuarioParams.setNomeEmpresa("Empresa");
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("info", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		UsuarioAD usuarioAD = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertNull(usuarioAD.getLogin());
		Assertions.assertNull(usuarioAD.getIdApi());
		Assertions.assertNull(usuarioAD.getCurso());
		Assertions.assertEquals("31867897024", usuarioAD.getCpf());
		Assertions.assertEquals("Empresa", usuarioAD.getNomeEmpresa());
		Assertions.assertEquals(EnumTipoUsuario.EMPRESA, usuarioAD.getTipoVinculo().getTipoUsuario());
		Assertions.assertEquals("Empresa", usuarioAD.getTipoVinculo().getNome());
		Assertions.assertEquals("mail@si.ufrn.br", usuarioAD.getEmail());
		Assertions.assertFalse(usuarioAD.isFinalizouCadastro());
		
		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, solicitacao.getStatus());
		Assertions.assertEquals(1, solicitacao.getId());
	}

	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, se já existe um usuário com o mesmo cpf, a solicitação não deve ser aceita")
	void enviarSolicitacaoCadastroUsuarioExternoUsuarioComEmailJaExisteTest() throws Exception {
		TipoVinculo tv = getTipoVinculoUsuarioExterno();
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		usuarioParams.setFinalizouCadastro(true);
		initUsuarioAD(usuarioParams);

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		//CPF duplicado e email novo
		usuarioParams.setCpf("31867897024");
		usuarioParams.setEmail("mailnovo@si.ufrn.br");
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
						.file(fileIdentidade)
						.file(fileComprovante)
						.session(mockSession)
						.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
						.with(SecurityMockMvcRequestPostProcessors.csrf()))
				.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
				.andReturn();

		Assertions.assertEquals(CodigoMensagem.USUARIO_JA_EXISTE, mvcResult.getFlashMap().get("codigoMensagem"));
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertNull(solicitacao);
	}

	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, dado que uma solicitação com o mesmo CPF já existe como SOLICITADA, a solicitação não deve ser aceita")
	void enviarSolicitacaoCadastroUsuarioExternoSolicitacaoJaExisteTest() throws Exception {
		TipoVinculo tv = getTipoVinculoUsuarioExterno();
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		initUsuarioAD(usuarioParams);
		persistSolicitacaoCadastro(criarSolicitacaoCadastro(usuarioParams));

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertNull(solicitacao);
	}

	@Disabled("teste falha se rodar em conjunto, os testes estão interferindo em outros ao salvar uma solicitação")
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, dado que uma solicitação com o mesmo CPF já existe e foi rejeitada anteriormente, deve ser possível que esse usuário crie uma nova solicitação")
	void enviarSolicitacaoCadastroUsuarioExternoSolicitacaoRejeitadaExisteTest() throws Exception {
		TipoVinculo tv = getTipoVinculoUsuarioExterno();
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		initUsuarioAD(usuarioParams);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioParams);
		sc.setStatus(EnumStatusSolicitacao.REJEITADO);
		persistSolicitacaoCadastro(sc);

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
						.file(fileIdentidade)
						.file(fileComprovante)
						.session(mockSession)
						.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
						.with(SecurityMockMvcRequestPostProcessors.csrf()))
				.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
				.andReturn();

		Mockito.verify(emailService, Mockito.times(1)).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));
		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertNotNull(solicitacao);
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro, espera-se que a solicitação não seja efetuada")
	void enviarSolicitacaoCadastroUsuarioExternoCaptchaInvalidoTest() throws Exception {
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(getTipoVinculoUsuarioExterno());
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(false);
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();

		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro, espera-se que o cadastro considere a possibilidade de existir caracteres pouco usuais no nome e seja aceito")
	void enviarSolicitacaoCadastroUsuarioExternoNomeCaracteresDiferentesTest() throws Exception {
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(getTipoVinculoUsuarioExterno());
		//Apenas o primeiro nome, não deve ser aceito
		usuarioParams.setNome("D'art C-iel Sñáël");
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("info", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));
		
		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, solicitacao.getStatus());
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, um email duplicado não deve ser aceito")
	void enviarSolicitacaoCadastroUsuarioExternoEmailDuplicadoTest() throws Exception {
		TipoVinculo tv = getTipoVinculoUsuarioExterno();
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		initUsuarioAD(usuarioParams);
		persistSolicitacaoCadastro(criarSolicitacaoCadastro(usuarioParams));

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		
		usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);
		//Email duplicado
		usuarioParams.setEmail("mail@si.ufrn.br");
		usuarioParams.setCpf("92982746026");
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertNull(solicitacao);
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, um CPF inválido não deve ser aceito")
	void enviarSolicitacaoCadastroUsuarioExternoCpfInválidoTest() throws Exception {
		TipoVinculo tv = getTipoVinculoUsuarioExterno();
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		
		//CPF inválido e email novo
		usuarioParams.setCpf("00000000000");
		usuarioParams.setEmail("mailnovo@si.ufrn.br");
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertNull(solicitacao);
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, dado que o tipo de vínculo não foi selecionado, espera-se que o cadastro não seja aceito")
	void enviarSolicitacaoCadastroUsuarioExternoTipoVinculoNaoSelecionadoTest() throws Exception {
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(null);

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertNull(solicitacao);
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, dado que foi colocado somente o primeiro nome, não deve ser aceito")
	void enviarSolicitacaoCadastroUsuarioExternoApenasPrimeiroNomeTest() throws Exception {
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(testEntityManager.persist(getTipoVinculoUsuarioExterno()));
		//Apenas o primeiro nome, não deve ser aceito
		usuarioParams.setNome("Teste");
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, dado que o nome tem caracteres inválidos, não deve ser aceito")
	void enviarSolicitacaoCadastroUsuarioExternoNomeInvalidoTest() throws Exception {
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(testEntityManager.persist(getTipoVinculoUsuarioExterno()));
		//Apenas o primeiro nome, não deve ser aceito
		usuarioParams.setNome("<script> \\0000Nome");
		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.pdf", "application/pdf", "some pdf".getBytes());		
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "comprovante.pdf", "application/pdf", "some pdf".getBytes());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));
	}
	
	@Test
	@DisplayName("Ao enviar a solicitação de cadastro como usuário externo, dado que o arquivo não foi selecionado, espera-se que o cadastro não seja aceito")
	void enviarSolicitacaoCadastroUsuarioExternoArquivoNaoSelecionadoTest() throws Exception {
		TipoVinculo tv = getTipoVinculoUsuarioExterno();
		UsuarioAD usuarioParams = criarUsuarioADExternoProcessarCadastro(tv);

		MockHttpSession mockSession = new MockHttpSession();
		Mockito.when(ldapApiClient.criarUsuarioAD(Mockito.any(UsuarioAD.class), Mockito.isNull())).thenAnswer((i) -> mockSalvarDadosAD((UsuarioAD) i.getArguments()[0]));
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		
		MockMultipartFile fileIdentidade = new MockMultipartFile("documento-identidade", "filename.txt", "text/plain", "".getBytes());
		MockMultipartFile fileComprovante = new MockMultipartFile("documento-comprovante", "filename.txt", "text/plain", "".getBytes());

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.multipart("/enviar-solicitacao-cadastro")
			.file(fileIdentidade)
			.file(fileComprovante)
			.session(mockSession)
			.params(criarParametrosEnviarSolicitacaoCadastro(usuarioParams, "obs"))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
			.andReturn();
		
		Assertions.assertEquals("arquivo-identidade", mvcResult.getFlashMap().get("args"));
		Assertions.assertEquals(CodigoMensagem.CAMPO_INVALIDO, mvcResult.getFlashMap().get("codigoMensagem"));
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailSolicitacaoCadastro(Mockito.any(SolicitacaoCadastro.class));

		SolicitacaoCadastro solicitacao = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertNull(solicitacao);
	}
	
	private LinkedMultiValueMap<String, String> criarParametrosEnviarSolicitacaoCadastro(UsuarioAD usuarioAD, String observacao) throws Exception {
		LinkedMultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
		if(usuarioAD.hasVinculoSigaa()) {
			requestParams.add("login", usuarioAD.getLogin());
			requestParams.add("matricula", usuarioAD.getMatricula());
			requestParams.add("curso", usuarioAD.getCurso());
			requestParams.add("nivel", usuarioAD.getNivel());
			requestParams.add("idCurso", String.valueOf(usuarioAD.getIdCurso()));
			requestParams.add("idApi", String.valueOf(usuarioAD.getIdApi()));
			requestParams.add("urlFotoAPI", usuarioAD.getUrlFotoApi());
		}else {
			requestParams.add("g-recaptcha-response", "captcha");
			if(usuarioAD.getNomeEmpresa() != null) {
				requestParams.add("nomeEmpresa", usuarioAD.getNomeEmpresa());
			}
		}
		if(usuarioAD.getTipoVinculo() != null) {
			requestParams.add("tipoVinculoId", String.valueOf(usuarioAD.getTipoVinculo().getId()));
		}
		requestParams.add("cpf", usuarioAD.getCpf());
		requestParams.add("nome", usuarioAD.getNome());
		requestParams.add("dn", usuarioAD.getDn());
		requestParams.add("atualizarCadastro", String.valueOf(usuarioAD.isAtualizarCadastro()));
		requestParams.add("email", usuarioAD.getEmail());
		requestParams.add("observacao", observacao);
		return requestParams;
	}
	
	//=========================================================================
	//Testes em avancarCadastro (/avancar-cadastro)
	//=========================================================================
	
	@Test
	@DisplayName("Ao avancar um cadastro dado que a solicitação correspondente esteja AGUARDANDO, espera-se que vá para a tela de form-dados-cadastro")
	void avancarCadastroTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setPossuiVinculoIMD(false);
		initUsuarioAD(usuarioParams);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioParams);
		sc.setCodigo(codigo);
		sc.setStatus(EnumStatusSolicitacao.AGUARDANDO);
		persistSolicitacaoCadastro(sc);
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> sincronizarSituacaoUsuarioADMock ((UsuarioAD) i.getArguments()[0], null));
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD(criarDiscenteAtivoCursoIMD()));

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/avancar-cadastro")
		.param("codigo", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-dados-cadastro"))
		.andReturn();
		
		List<Unidade> unidadeLista = (List<Unidade>) mvcResult.getModelAndView().getModelMap().get("unidadeLista");
		List<Setor> setorLista = (List<Setor>) mvcResult.getModelAndView().getModelMap().get("setorLista");
		UsuarioAD usuarioAD = (UsuarioAD) mvcResult.getModelAndView().getModelMap().get("usuarioAD");
		Assertions.assertEquals(2, setorLista.size());
		Assertions.assertEquals(2, unidadeLista.size());
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
	}
	
	@Test
	@DisplayName("Ao avancar um cadastro de um usuário externo e a solicitação correspondente esteja AGUARDANDO, espera-se que vá para a tela de form-dados-cadastro e o login seja gerado")
	void avancarCadastroAsUsuarioExternoTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		
		//initSetores();
		TipoVinculo tv = getTipoVinculoUsuarioExterno();
		UsuarioAD usuarioParams = testEntityManager.persist(criarUsuarioADExternoProcessarCadastro(tv));

		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioParams);
		sc.setCodigo(codigo);
		sc.setStatus(EnumStatusSolicitacao.AGUARDANDO);
		persistSolicitacaoCadastro(sc);
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> sincronizarSituacaoUsuarioADMock ((UsuarioAD) i.getArguments()[0], null));
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD(criarDiscenteAtivoCursoIMD()));

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/avancar-cadastro")
		.param("codigo", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-dados-cadastro"))
		.andReturn();
		
		UsuarioAD usuarioAD = (UsuarioAD) mvcResult.getModelAndView().getModelMap().get("usuarioAD");
		Assertions.assertEquals("Pessoa Teste", usuarioAD.getNome());
		Assertions.assertEquals("pessoa.teste.318", usuarioAD.getLogin());
	}
	
	@Test
	@DisplayName("Ao avancar um cadastro dado que a solicitação correspondente esteja FINALIZADA, espera-se que não seja possível continuar")
	void avancarCadastroSolicitacaoJaFinalizadaTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setPossuiVinculoIMD(false);
		initUsuarioAD(usuarioParams);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioParams);
		sc.setStatus(EnumStatusSolicitacao.FINALIZADO);
		sc.setCodigo(codigo);
		persistSolicitacaoCadastro(sc);
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenAnswer((i) -> sincronizarSituacaoUsuarioADMock ((UsuarioAD) i.getArguments()[0], null));
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD(criarDiscenteAtivoCursoIMD()));

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/avancar-cadastro")
		.param("codigo", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
		.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
	}
	
	@Test
	@DisplayName("Ao avancar um cadastro dado o sincronizarSituacaoUsuarioAD apresente erro, espera-se que seja repassado")
	void avancarCadastroSolicitacaoErroSincronizacaoTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setPossuiVinculoIMD(false);
		initUsuarioAD(usuarioParams);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioParams);
		sc.setStatus(EnumStatusSolicitacao.FINALIZADO);
		sc.setCodigo(codigo);
		persistSolicitacaoCadastro(sc);
		
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenThrow(new NegocioException(CodigoMensagem.ERRO_OPERACAO));
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD(criarDiscenteAtivoCursoIMD()));

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/avancar-cadastro")
		.param("codigo", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
		.andReturn();
		
		Assertions.assertEquals("warning", mvcResult.getFlashMap().get("tipoMensagem"));
	}

	@Test
	@DisplayName("Teste para o método avancarCadastro quando solicitacaoCadastro é null")
	void avancarCadastroNullTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";

		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		initUsuarioAD(usuarioParams);
		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenThrow(new NegocioException(CodigoMensagem.ERRO_OPERACAO));
		Mockito.when(apiClient.carregarVinculosUsuarioAD(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(criarListaUsuarioAD(criarDiscenteAtivoCursoIMD()));

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/avancar-cadastro")
						.param("codigo", codigo)
						.session(new MockHttpSession())
						.with(SecurityMockMvcRequestPostProcessors.csrf()))
				//.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
				.andReturn();

		ModelAndView modelAndView = mvcResult.getModelAndView();
		String tipoMensagem = (String) mvcResult.getFlashMap().get("tipoMensagem");
		Assertions.assertNotNull(tipoMensagem);
		Assertions.assertEquals("warning", tipoMensagem);
		Assertions.assertNotNull(modelAndView);
	}

	@Test
	@DisplayName("Teste para o método avancarCadastro quando NegocioException é lançada")
	void avancarCadastroExceptionTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";

		// Inicializa os dados necessários
		initSetores();
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		usuarioParams.setPossuiVinculoIMD(false);
		initUsuarioAD(usuarioParams);
		SolicitacaoCadastro sc = criarSolicitacaoCadastro(usuarioParams);
		sc.setCodigo(codigo);
		sc.setStatus(EnumStatusSolicitacao.AGUARDANDO);
		persistSolicitacaoCadastro(sc);

		Mockito.when(ldapApiClient.sincronizarSituacaoUsuarioAD(Mockito.any(UsuarioAD.class))).thenThrow(new NegocioException(CodigoMensagem.ERRO_OPERACAO));

		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/avancar-cadastro")
						.param("codigo", codigo)
						.session(new MockHttpSession())
						.with(SecurityMockMvcRequestPostProcessors.csrf()))
				//.andExpect(MockMvcResultMatchers.redirectedUrl(PROCESSAR_LOGOUT))
				.andReturn();

		ModelAndView modelAndView = mvcResult.getModelAndView();
		Assertions.assertNotNull(modelAndView);

		String tipoMensagem = (String) mvcResult.getFlashMap().get("tipoMensagem");
		Assertions.assertNotNull(tipoMensagem);
		Assertions.assertEquals("warning", tipoMensagem);
	}

	
	//=========================================================================
	//Testes em processarVerificacaoVinculo (/processar-verificacao-vinculo)
	//=========================================================================

	@Test
	@DisplayName("Espera-se que ao final deste método, o usuário seja redirecionado para a tela de autenticação do SIGAA")
	void processarVerificacaoCPFComVinculoDiscente() throws Exception {
		String urlAutenticacaoSIGAA = "https://autenticacao.info.ufrn.br/authz-server/oauth/authorize?client_id=cadastro-ad-imd-id&response_type=code&redirect_uri=http://localhost:8080/acesso/escolher-vinculo/12345678912/3";

		Mockito.when(apiClient.verificarPossuiVinculoSigaa(Mockito.any(String.class))).thenReturn(true);
		mockMvc.perform(MockMvcRequestBuilders.get("/processar-verificacao-vinculo")
					.param("cpf", "12345678912")
					.param("tipoVinculo", String.valueOf(getTipoVinculoDiscente().getId()))
					.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(MockMvcResultMatchers.redirectedUrl(urlAutenticacaoSIGAA))
			.andReturn();
	}

	@Test
	@DisplayName("Dado que o usuário selecionou que o vínculo é de usuário externo, espera-se que o usuário seja redirecionado para o formulário de usuário externoo")
	void processarVerificacaoCPFComVinculoExterno() throws Exception {
		UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
		usuario.setCpf("12345678912");
		usuario.setPossuiVinculoIMD(false);

		mockMvc.perform(MockMvcRequestBuilders.get("/processar-verificacao-vinculo")
			.param("cpf", "12345678912")
			.param("tipoVinculo", String.valueOf(getTipoVinculoUsuarioExterno().getId()))
			.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("public/cadastro/form-solicitar-cadastro"))
		.andExpect(MockMvcResultMatchers.model().attribute("usuarioAD", Matchers.hasProperty("tipoVinculoId", Matchers.is(getTipoVinculoUsuarioExterno().getId()))))
		.andExpect(MockMvcResultMatchers.model().attribute("usuarioAD", Matchers.hasProperty("cpf", Matchers.is("12345678912"))))
		.andReturn();
	}

	@Test
	@DisplayName("Caso o tipo de vínculo, que é campo obrigatório, seja deixado em branco, espera-se que não seja possível prosseguir")
	void processarVerificacaoCPFSemEspecificarTipoVinculo() throws Exception {
		Mockito.when(apiClient.verificarPossuiVinculoSigaa(Mockito.any(String.class))).thenReturn(true);
		mockMvc.perform(MockMvcRequestBuilders.get("/processar-verificacao-vinculo")
						.param("cpf", "12345678912")
						.with(SecurityMockMvcRequestPostProcessors.csrf()))
				.andExpect(MockMvcResultMatchers.status().isNotFound());

	}
}
