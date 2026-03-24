package br.ufrn.imd.acesso.controller.publico;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.model.DadosRedefinirSenha;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.repository.RecaptchaService;
import br.ufrn.imd.acesso.services.AcessoEmailService;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.model.Mensagem;

@SpringBootTest (classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
class RedefinicaoSenhaControllerTest extends GenericControllerTest{
	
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

	private void initUsuarioAD(UsuarioAD usuarioAD){
		testEntityManager.persist(usuarioAD);
	}
	
	@Override
	protected void resetData() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_solicitacao_cadastro_usuario RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_dados_redefinicao_senha RESTART WITH 1").executeUpdate();
	}
	
	//=========================================================================
	//Testes em formRedefinirSenha (/form-redefinir-senha)
	//=========================================================================
	@Test
	@DisplayName("Ao entrar no formRedefinirSenha, espera-se que seja redirecionado para a tela de preencher os dados da nova senha")
	void formRedefinirSenhaTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		DadosRedefinirSenha drs = criarDrs();
		testEntityManager.persist(drs);
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/form-redefinir-senha")
		.param("codigo", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("public/senha/form-redefinir-senha"))
		.andReturn();
		
		DadosRedefinirSenha response = (DadosRedefinirSenha) mvcResult.getModelAndView().getModelMap().get("drs");
		Assertions.assertEquals("pessoa.teste", response.getLogin());
		Assertions.assertEquals("mail@si.ufrn.br", response.getEmail());
		Assertions.assertEquals("dn", response.getDn());
	}
	
	@Test
	@DisplayName("Ao entrar no formRedefinirSenha, dado que o código seja inválido espera-se que não seja possível redefinir senha")
	void formRedefinirSenhaCodigoInvalidoTest() throws Exception{
		String codigo = "0";
		DadosRedefinirSenha drs = criarDrs();
		testEntityManager.persist(drs);
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/form-redefinir-senha")
		.param("codigo", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.redirectedUrl("/"))
		.andReturn();
		
		Assertions.assertEquals("warning", ((Mensagem)mvcResult.getFlashMap().get("layoutMensagem")).getTipo());
	}
	
	@Test
	@DisplayName("Ao entrar no formRedefinirSenha, dado que o código já foi utilizado espera-se que não seja possível redefinir senha")
	void formRedefinirSenhaCodigoJaUtilizadoTest() throws Exception{
		String codigo = "a0s9g9r7b8d76sdf9";
		DadosRedefinirSenha drs = criarDrs();
		drs.setRedefiniuSenha(true);
		testEntityManager.persist(drs);
		
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.get("/form-redefinir-senha")
		.param("codigo", codigo)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.redirectedUrl("/"))
		.andReturn();
		
		Assertions.assertEquals("warning", ((Mensagem)mvcResult.getFlashMap().get("layoutMensagem")).getTipo());
	}
	
	//=========================================================================
	//Testes em processarFormEsqueceuSenha (/processar-form-esqueceu-senha)
	//=========================================================================
	
	UsuarioAD verificarDadosRedefinicaoSenhaMock(String loginOuEmailOuCpf) throws NegocioException{
		if(!loginOuEmailOuCpf.equals("pessoa.teste") && !loginOuEmailOuCpf.equals("mail@si.ufrn.br")){
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD.setLogin("pessoa.teste");
		usuarioAD.setEmail("mail@si.ufrn.br");
		usuarioAD.setDn("dn");
		return usuarioAD;
		
	}
	
	@Test
	@DisplayName("Ao solicitar a redefinição de senha preenchendo o proprio email, espera-se que DadosRedefinirSenha seja criado")
	void processarFormEsqueceuSenhaUsandoEmailTest() throws Exception{
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		initUsuarioAD(usuarioParams);

		String email = "mail@si.ufrn.br";
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(email)).thenAnswer(i -> verificarDadosRedefinicaoSenhaMock((String) i.getArguments()[0]));
		Mockito.doNothing().when(apiClient).verificarPossuiMesmoVinculo(Mockito.any(UsuarioAD.class));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-form-esqueceu-senha")
		.param("loginOuEmailOuCpf", email)
		.param("g-recaptcha-response", "captcha")
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("index"))
		.andReturn();
		
		DadosRedefinirSenha response = testEntityManager.find(DadosRedefinirSenha.class, 1);
		Assertions.assertEquals("pessoa.teste", response.getLogin());
		Assertions.assertEquals("mail@si.ufrn.br", response.getEmail());
		Assertions.assertEquals("dn", response.getDn());
		
		Assertions.assertEquals("info", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Mockito.verify(emailService, Mockito.only()).enviarEmailRedefinirSenha(response);
	}
	
	@Test
	@DisplayName("Ao solicitar a redefinição de senha preenchendo o login, espera-se que DadosRedefinirSenha seja criado e um email para o usuario correspondente seja enviado")
	void processarFormEsqueceuSenhaUsandoLoginTest() throws Exception{
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		initUsuarioAD(usuarioParams);

		String login = "pessoa.teste";
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(login)).thenAnswer(i -> verificarDadosRedefinicaoSenhaMock((String) i.getArguments()[0]));
		Mockito.doNothing().when(apiClient).verificarPossuiMesmoVinculo(Mockito.any(UsuarioAD.class));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-form-esqueceu-senha")
		.param("loginOuEmailOuCpf", login)
		.param("g-recaptcha-response", "captcha")
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("index"))
		.andReturn();
		
		DadosRedefinirSenha response = testEntityManager.find(DadosRedefinirSenha.class, 1);
		Assertions.assertEquals("pessoa.teste", response.getLogin());
		Assertions.assertEquals("mail@si.ufrn.br", response.getEmail());
		Assertions.assertEquals("dn", response.getDn());
		
		Assertions.assertEquals("info", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Assertions.assertTrue(((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getConteudo().contains("mai*****@si.ufrn.br"));
		Mockito.verify(emailService, Mockito.only()).enviarEmailRedefinirSenha(response);
	}
	
	@Test
	@DisplayName("Ao solicitar a redefinição de senha, dado que o usuário já solicitou, espera-se que nada aconteça")
	void processarFormEsqueceuSenhaEmailJaEnviadoTest() throws Exception{
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		initUsuarioAD(usuarioParams);
		
		String email = "mail@si.ufrn.br";
		
		DadosRedefinirSenha drs = criarDrs();
		testEntityManager.persist(drs);
		
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(email)).thenAnswer(i -> verificarDadosRedefinicaoSenhaMock((String) i.getArguments()[0]));
		Mockito.doNothing().when(apiClient).verificarPossuiMesmoVinculo(Mockito.any(UsuarioAD.class));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-form-esqueceu-senha")
		.param("loginOuEmailOuCpf", email)
		.param("g-recaptcha-response", "captcha")
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("index"))
		.andReturn();
		
		DadosRedefinirSenha response = testEntityManager.find(DadosRedefinirSenha.class, 1);
		Assertions.assertEquals("pessoa.teste", response.getLogin());
		Assertions.assertEquals("mail@si.ufrn.br", response.getEmail());
		Assertions.assertEquals("dn", response.getDn());
		
		Assertions.assertEquals("warning", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Assertions.assertTrue(((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getConteudo().contains("mai*****@si.ufrn.br"));
		Mockito.verify(emailService, Mockito.never()).enviarEmailRedefinirSenha(response);
	}
	
	@Test
	@DisplayName("Ao solicitar a redefinição de senha, dado que a solicitação anterior tenha expirada, espera-se que uma nova seja criada e a anterior seja removida")
	void processarFormEsqueceuSenhaEmailExpirouTest() throws Exception{
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		initUsuarioAD(usuarioParams);
		
		String email = "mail@si.ufrn.br";
		
		DadosRedefinirSenha drs = criarDrs();
		drs.setDataCriacao(new SimpleDateFormat("yyyy-DD-mm").parse("2022-01-01"));
		testEntityManager.persistAndFlush(drs);
		Mockito.when(recaptchaService.verifyCaptcha("captcha")).thenReturn(true);
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(email)).thenAnswer(i -> verificarDadosRedefinicaoSenhaMock((String) i.getArguments()[0]));
		Mockito.doNothing().when(apiClient).verificarPossuiMesmoVinculo(Mockito.any(UsuarioAD.class));
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-form-esqueceu-senha")
		.param("loginOuEmailOuCpf", email)
		.param("g-recaptcha-response", "captcha")
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("index"))
		.andReturn();

		DadosRedefinirSenha response = testEntityManager.find(DadosRedefinirSenha.class, 2);
		Assertions.assertEquals("pessoa.teste", response.getLogin());
		Assertions.assertEquals("mail@si.ufrn.br", response.getEmail());
		Assertions.assertEquals("dn", response.getDn());
		
		Assertions.assertEquals("info", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
		Mockito.verify(emailService, Mockito.only()).enviarEmailRedefinirSenha(response);
		
		testEntityManager.clear();
		response = testEntityManager.find(DadosRedefinirSenha.class, 1);
		Assertions.assertFalse(response.isAtivo());
	}
	
	//=========================================================================
	//Testes em redefinirSenha (/processar-redefinir-senha)
	//=========================================================================
	
	@Test
	@DisplayName("Espera-se que ao final deste método, a senha do usuário seja modificada")
	void processarRedefinirSenhaTest() throws Exception{
		DadosConfiguracao dc = new DadosConfiguracao();
		Date date = new Date();
		dc.setDataExpiracao(date);
		dc.setCaminho("dn");
		testEntityManager.persist(dc);
		
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		String login = "pessoa.teste";
		String senha = "ABCabc@123";
		initUsuarioAD(usuarioParams);
		
		DadosRedefinirSenha drs = criarDrs();
		testEntityManager.persist(drs);
		
		Mockito.doNothing().when(ldapApiClient).alterarSenhaUsuarioAD("dn", login, senha, new Date());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-redefinir-senha")
		.param("login", login)
		.param("dn", "dn")
		.param("senha", senha)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("index"))
		.andReturn();
		
		UsuarioAD usuarioResponse = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertEquals(date, usuarioResponse.getDataExpiraCadastro());
		
		DadosRedefinirSenha drsResponse = testEntityManager.find(DadosRedefinirSenha.class, 1);
		Assertions.assertTrue(drsResponse.isRedefiniuSenha());
		Assertions.assertNull(drsResponse.getCodigo());
		Assertions.assertEquals("success", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
	}
	
	@Test
	@DisplayName("Espera-se que ao final deste método, caso a senha seja fraca, espera-se que não seja possível modificar")
	void processarRedefinirSenhaFracaTest() throws Exception{
		DadosConfiguracao dc = new DadosConfiguracao();
		Date date = new Date();
		dc.setDataExpiracao(date);
		dc.setCaminho("dn");
		testEntityManager.persist(dc);
		
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		String login = "pessoa.teste";
		String senha = "123456";
		initUsuarioAD(usuarioParams);
		
		DadosRedefinirSenha drs = criarDrs();
		testEntityManager.persist(drs);
		
		Mockito.doNothing().when(ldapApiClient).alterarSenhaUsuarioAD("dn", login, senha, new Date());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-redefinir-senha")
		.param("login", login)
		.param("dn", "dn")
		.param("senha", senha)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("public/senha/form-redefinir-senha"))
		.andReturn();
		
		UsuarioAD usuarioResponse = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertNotEquals(date, usuarioResponse.getDataExpiraCadastro());
		
		DadosRedefinirSenha drsResponse = testEntityManager.find(DadosRedefinirSenha.class, 1);
		Assertions.assertFalse(drsResponse.isRedefiniuSenha());

		Assertions.assertEquals("warning", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
	}
	
	@Test
	@DisplayName("Espera-se que ao final deste método, caso o login esteja contido na senha, espera-se que não seja possível modificar")
	void processarRedefinirSenhaContidaTest() throws Exception{
		DadosConfiguracao dc = new DadosConfiguracao();
		Date date = new Date();
		dc.setDataExpiracao(date);
		dc.setCaminho("dn");
		testEntityManager.persist(dc);
		
		UsuarioAD usuarioParams = criarUsuarioADProcessarCadastro();
		String login = "firzen";
		String senha = "firzen@123F";
		initUsuarioAD(usuarioParams);
		
		DadosRedefinirSenha drs = criarDrs();
		testEntityManager.persist(drs);
		
		Mockito.doNothing().when(ldapApiClient).alterarSenhaUsuarioAD("dn", login, senha, new Date());
		MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/processar-redefinir-senha")
		.param("login", login)
		.param("dn", "dn")
		.param("senha", senha)
		.session(new MockHttpSession())
		.with(SecurityMockMvcRequestPostProcessors.csrf()))
		.andExpect(MockMvcResultMatchers.view().name("public/senha/form-redefinir-senha"))
		.andReturn();
		
		UsuarioAD usuarioResponse = testEntityManager.find(UsuarioAD.class, 1);
		Assertions.assertNotEquals(date, usuarioResponse.getDataExpiraCadastro());
		
		DadosRedefinirSenha drsResponse = testEntityManager.find(DadosRedefinirSenha.class, 1);
		Assertions.assertFalse(drsResponse.isRedefiniuSenha());

		Assertions.assertEquals("warning", ((Mensagem)mvcResult.getModelAndView().getModelMap().get("layoutMensagem")).getTipo());
	}
}
