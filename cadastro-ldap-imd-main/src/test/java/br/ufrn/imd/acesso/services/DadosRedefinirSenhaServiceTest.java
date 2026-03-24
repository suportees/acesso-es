package br.ufrn.imd.acesso.services;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

import br.ufrn.imd.imdevframe.repository.GenericRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.DadosRedefinirSenha;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.repository.DadosRedefinirSenhaRepository;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DadosRedefinirSenhaServiceTest {
	
	@InjectMocks
	private DadosRedefinirSenhaService dadosRedefinirSenhaService;
	
	@Mock
	private DadosRedefinirSenhaRepository drsRepository;

	@Mock
	private GenericRepository<DadosRedefinirSenha> generciRepository;
	
	@Mock
	private AcessoEmailService emailService;
	
	@Mock
	private LdapAPIClient ldapApiClient;
	
	@Mock
	private SinfoAPIClient sinfoApiClient;
	
	@Mock
	private UsuarioADService usuarioADService;
	
	@Mock
	private DadosRedefinirSenhaRepository repository;
	
	@BeforeEach
    public void setUp() {
    	MockitoAnnotations.openMocks(this);
		ReflectionTestUtils.setField(dadosRedefinirSenhaService, "repository", generciRepository);
    	initData();
    }
	
	void initData(){
		
	}
	
	private DadosRedefinirSenha criarDrs() {
		DadosRedefinirSenha drs = new DadosRedefinirSenha();
		drs.setCodigo("a1b2c3");
		drs.setDn("dn");
		drs.setEmail("mail@si.ufrn.br");
		drs.setId(1);
		drs.setLogin("login");
		drs.setRedefiniuSenha(false);
		drs.setDataCriacao(new Date());
		return drs;
	}
	
	private UsuarioAD criarUsuarioAd(int id) {
		UsuarioAD usuarioAD = new UsuarioAD();
		usuarioAD.setCpf("000.000.000-0"+id);
		usuarioAD.setId(id);
		usuarioAD.setIdApi(id);
		usuarioAD.setDn("dn");
		usuarioAD.setEmail("email"+id+"@si.ufrn.br");
		usuarioAD.setLogin("login");
		usuarioAD.setNome("Nome "+id);
		usuarioAD.setMatricula("200000000"+id);
		usuarioAD.setTipoVinculo(new TipoVinculo());
		usuarioAD.getTipoVinculo().setId(1);
		usuarioAD.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.DISCENTE);
		return usuarioAD;
	}
	
	//=======================================================================================================================
	//findByEmail
	//=======================================================================================================================
	
	@Test
	void findByEmailTest() {
		String mail = "email@si.ufrn.br";
		dadosRedefinirSenhaService.findByEmail(mail);
		Mockito.verify(drsRepository, Mockito.times(1)).findByEmailAndRedefiniuSenhaFalseAndAtivoTrue(mail);
	}
	
	//=======================================================================================================================
	//findByCodigo
	//=======================================================================================================================
	
	@Test
	@DisplayName("Caso exista um DadosRedefinirSenha que não foi expirado, espera-se o retorno do objeto")
	void findByCodigoTest() {
		String codigo = "a1b2c3";
		Mockito.when(drsRepository.findByCodigoAndRedefiniuSenhaFalseAndAtivoTrue(codigo)).thenReturn(criarDrs());
		
		DadosRedefinirSenha response = Assertions.assertDoesNotThrow(() -> dadosRedefinirSenhaService.findByCodigo(codigo));
		Assertions.assertEquals(1, response.getId());
		Assertions.assertFalse(response.isRedefiniuSenha());
	}

	@Test
	@DisplayName("Caso o código já tenha sido utilizado, uma exceção deve ser disparada")
	void findByCodigoJaUtilizadoTest() {
		String codigo = "a1b2c3";
		DadosRedefinirSenha drs = criarDrs();
		drs.setRedefiniuSenha(true);
		Mockito.when(drsRepository.findByCodigoAndRedefiniuSenhaFalseAndAtivoTrue(codigo)).thenReturn(drs);
		
		NegocioException response = Assertions.assertThrows(NegocioException.class, () -> dadosRedefinirSenhaService.findByCodigo(codigo));
		Assertions.assertEquals(CodigoMensagem.CODIGO_JA_UTILIZADO, response.getMessage());
		
		Mockito.when(drsRepository.findByCodigoAndRedefiniuSenhaFalseAndAtivoTrue(codigo)).thenReturn(null);
		response = Assertions.assertThrows(NegocioException.class, () -> dadosRedefinirSenhaService.findByCodigo(codigo));
		Assertions.assertEquals(CodigoMensagem.CODIGO_JA_UTILIZADO, response.getMessage());
	}
	
	@Test
	@DisplayName("Caso exista um DadosRedefinirSenha com data de criação no dia anterior, o código deve ser dado como expirado")
	void findByCodigoExpiradoTest() {
		String codigo = "a1b2c3";
		DadosRedefinirSenha drs = criarDrs();
		LocalDate yesterday = LocalDate.now().plusDays(-1);
		drs.setDataCriacao(Date.from(yesterday.atStartOfDay(ZoneId.systemDefault()).toInstant()));
		Mockito.when(drsRepository.findByCodigoAndRedefiniuSenhaFalseAndAtivoTrue(codigo)).thenReturn(drs);
		
		NegocioException response = Assertions.assertThrows(NegocioException.class, () -> dadosRedefinirSenhaService.findByCodigo(codigo));
		Assertions.assertEquals(CodigoMensagem.CODIGO_EXPIRADO, response.getMessage());
	}
	
	//=======================================================================================================================
	//finalizarRedefinicaoSenha
	//=======================================================================================================================
	@Test
	@DisplayName("Após a chamada desse método, é esperado que a entidade seja salva com redefiniuSenha = true")
	void finalizarRedefinicaoSenhaTest() {
		String dn = "dn";
		DadosRedefinirSenha drs = criarDrs();
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse(dn)).thenReturn(Optional.of(drs));
		Mockito.when(drsRepository.save(Mockito.any())).thenAnswer(i -> i.getArgument(0));
		Date date = Date.from(LocalDate.of(2022, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant());
		UsuarioAD usuario = criarUsuarioAd(1);
		Mockito.when(usuarioADService.findByLogin("login")).thenReturn(usuario);
		DadosRedefinirSenha response = Assertions.assertDoesNotThrow(() -> dadosRedefinirSenhaService.finalizarRedefinicaoSenha(dn, date));
		
		Assertions.assertTrue(response.isRedefiniuSenha());
		Mockito.verify(usuarioADService, Mockito.times(1)).salvar(usuario);
		Mockito.verify(drsRepository, Mockito.times(1)).save(drs);
	}
	
	@Test
	@DisplayName("Após a chamada desse método, dado que o código está expirado, espera-se que a exceção seja lançada")
	void finalizarRedefinicaoSenhaCodigoExpiradoTest() {
		String dn = "dn";
		DadosRedefinirSenha drs = criarDrs();
		Date date = Date.from(LocalDate.of(2022, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant());
		drs.setDataCriacao(date);
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse(dn)).thenReturn(Optional.of(drs));
		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> dadosRedefinirSenhaService.finalizarRedefinicaoSenha(dn, date));
		Assertions.assertEquals(CodigoMensagem.CODIGO_EXPIRADO, ne.getMessage());
	}
	
	
	@Test
	@DisplayName("Quando o drs não é encontrado, NegocioException deve ser disparado")
	void finalizarRedefinicaoSenhaDrsNullTest() {
		String dn = "dn";
		DadosRedefinirSenha drs = criarDrs();
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse(dn)).thenReturn(Optional.empty());
		Date date = Date.from(LocalDate.of(2022, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant());
		
		Assertions.assertThrows(NegocioException.class, () -> dadosRedefinirSenhaService.finalizarRedefinicaoSenha(dn, date));
		
		Mockito.verify(drsRepository, Mockito.never()).save(drs);
	}
	
	//=======================================================================================================================
	//findByDn
	//=======================================================================================================================

	@Test
	@DisplayName("Ao chamar o findByDn, espera-se que findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse seja chamado")
	void findByDnTest() {
		String dn = "dn";
		Assertions.assertDoesNotThrow(() -> dadosRedefinirSenhaService.findByDn(dn));
		Mockito.verify(drsRepository, Mockito.times(1)).findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse(dn);
	}
	
	//=======================================================================================================================
	//criarDadosRedefinirSenha
	//=======================================================================================================================
	
	@Test
	@DisplayName("Ao chamar o método, espera-se que um DadosRedefinirSenha seja salvo e um email seja enviado e o vínculo seja verificado")
	void criarDadosRedefinirSenhaTest() throws NegocioException {
		String login = "login";
		UsuarioAD usuarioAD = criarUsuarioAd(1);
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(login)).thenReturn(usuarioAD);
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse("dn")).thenReturn(Optional.empty());
		Mockito.doNothing().when(sinfoApiClient).verificarPossuiMesmoVinculo(usuarioAD);
		
		DadosRedefinirSenha response = Assertions.assertDoesNotThrow(() -> dadosRedefinirSenhaService.criarDadosRedefinirSenha(login));
		
		Assertions.assertNotNull(response.getCodigo());
		Assertions.assertEquals("login", response.getLogin());
		Assertions.assertEquals("dn", response.getDn());
		Assertions.assertEquals("email1@si.ufrn.br", response.getEmail());
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailRedefinirSenha(Mockito.any(DadosRedefinirSenha.class));
		//Discente precisa verificar se possui mesmo vínculo
		Mockito.verify(sinfoApiClient, Mockito.times(1)).verificarPossuiMesmoVinculo(usuarioAD);
	}
	
	//=======================================================================================================================
	//criarDadosRedefinirSenha
	//=======================================================================================================================
	
	@Test
	@DisplayName("Ao chamar o método, espera-se que um DadosRedefinirSenha seja salvo e um email seja enviado e o vínculo seja verificado")
	void criarDadosRedefinirSenhaAsServidorTest() throws NegocioException {
		String login = "login";
		UsuarioAD usuarioAD = criarUsuarioAd(1);
		usuarioAD.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.SERVIDOR);
		usuarioAD.setMatricula("S1001001");
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(login)).thenReturn(usuarioAD);
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse("dn")).thenReturn(Optional.empty());
		Mockito.doNothing().when(sinfoApiClient).verificarPossuiMesmoVinculo(usuarioAD);
		
		DadosRedefinirSenha response = Assertions.assertDoesNotThrow(() -> dadosRedefinirSenhaService.criarDadosRedefinirSenha(login));
		
		Assertions.assertNotNull(response.getCodigo());
		Assertions.assertEquals("login", response.getLogin());
		Assertions.assertEquals("dn", response.getDn());
		Assertions.assertEquals("email1@si.ufrn.br", response.getEmail());
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailRedefinirSenha(Mockito.any(DadosRedefinirSenha.class));
		//Discente precisa verificar se possui mesmo vínculo
		Mockito.verify(sinfoApiClient, Mockito.times(1)).verificarPossuiMesmoVinculo(usuarioAD);
	}
	
	
	@Test
	@DisplayName("Ao chamar o método, dado que se trate de um usuário externo, espera-se que um DadosRedefinirSenha seja salvo sem a necessidade de verificar vínculo do sigaa e um email seja enviado")
	void criarDadosRedefinirSenhaAsUsuarioExternoTest() throws NegocioException {
		String login = "login";
		UsuarioAD usuarioAD = criarUsuarioAd(1);
		usuarioAD.setMatricula("0");
		usuarioAD.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.USUARIO_EXTERNO);
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(login)).thenReturn(usuarioAD);
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse("dn")).thenReturn(Optional.empty());

		DadosRedefinirSenha response = Assertions.assertDoesNotThrow(() -> dadosRedefinirSenhaService.criarDadosRedefinirSenha(login));
		
		Assertions.assertNotNull(response.getCodigo());
		Assertions.assertEquals("login", response.getLogin());
		Assertions.assertEquals("dn", response.getDn());
		Assertions.assertEquals("email1@si.ufrn.br", response.getEmail());
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailRedefinirSenha(Mockito.any(DadosRedefinirSenha.class));
		//Usuário externo no momento não precisa verificar mesmo vínculo
		Mockito.verify(sinfoApiClient, Mockito.never()).verificarPossuiMesmoVinculo(usuarioAD);
	}
	
	@Test
	@DisplayName("Ao chamar o método, dado que o CPF é usado em vez do login ou senha, espera-se que um DadosRedefinirSenha seja salvo e um email seja enviado")
	void criarDadosRedefinirSenhaUsandoCPFTest() throws NegocioException {
		UsuarioAD usuarioAD = criarUsuarioAd(1);
		String cpf = "00000000001";
		Mockito.when(usuarioADService.findByCPF(cpf)).thenReturn(usuarioAD);
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(usuarioAD.getLogin())).thenReturn(usuarioAD);
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse("dn")).thenReturn(Optional.empty());
		Mockito.doNothing().when(sinfoApiClient).verificarPossuiMesmoVinculo(usuarioAD);
		
		DadosRedefinirSenha response = Assertions.assertDoesNotThrow(() -> dadosRedefinirSenhaService.criarDadosRedefinirSenha(cpf));
		
		Assertions.assertNotNull(response.getCodigo());
		Assertions.assertEquals("login", response.getLogin());
		Assertions.assertEquals("dn", response.getDn());
		Assertions.assertEquals("email1@si.ufrn.br", response.getEmail());
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailRedefinirSenha(Mockito.any(DadosRedefinirSenha.class));
	}
	
	@Test
	@DisplayName("Ao chamar o método, caso já exista DadosRedefinirSenha, espera-se que seja removido e que um novo DadosRedefinirSenha seja salvo e um email seja enviado")
	void criarDadosRedefinirSenhaDadosJaExisteTest() throws NegocioException {
		String login = "login";
		UsuarioAD usuarioAD = criarUsuarioAd(1);
		DadosRedefinirSenha drs = criarDrs();
		drs.setDataCriacao(Date.from(LocalDate.of(2022, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(login)).thenReturn(usuarioAD);
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse("dn")).thenReturn(Optional.of(drs));
		Mockito.doNothing().when(sinfoApiClient).verificarPossuiMesmoVinculo(usuarioAD);
		
		DadosRedefinirSenha response = Assertions.assertDoesNotThrow(() -> dadosRedefinirSenhaService.criarDadosRedefinirSenha(login));
		
		Assertions.assertNotNull(response.getCodigo());
		Assertions.assertEquals("login", response.getLogin());
		Assertions.assertEquals("dn", response.getDn());
		Assertions.assertEquals("email1@si.ufrn.br", response.getEmail());
		// Mockito.verify(repository, Mockito.times(1)).delete(Mockito.any(DadosRedefinirSenha.class));
		Mockito.verify(emailService, Mockito.times(1)).enviarEmailRedefinirSenha(Mockito.any(DadosRedefinirSenha.class));
	}
	
	@Test
	@DisplayName("Ao chamar o método, caso já exista DadosRedefinirSenha criado no mesmo dia, e a senha ainda não tiver sido redefinida, espera-se que a mensagem código já enviado seja disparada")
	void criarDadosRedefinirSenhaDadosCodigoJaEnviadoTest() throws NegocioException {
		String login = "login";
		UsuarioAD usuarioAD = criarUsuarioAd(1);
		DadosRedefinirSenha drs = criarDrs();
		drs.setDataCriacao(new Date());
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(login)).thenReturn(usuarioAD);
		Mockito.when(drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse("dn")).thenReturn(Optional.of(drs));
		Mockito.doNothing().when(sinfoApiClient).verificarPossuiMesmoVinculo(usuarioAD);
		NegocioException response = Assertions.assertThrows(NegocioException.class, () -> dadosRedefinirSenhaService.criarDadosRedefinirSenha(login));
		Assertions.assertEquals(CodigoMensagem.CODIGO_JA_ENVIADO, response.getMessage());
	}
	
	@Test
	@DisplayName("Ao chamar o método, uma exceção deve ser lançada caso o usuario não possua mais o mesmo vínculo")
	void criarDadosRedefinirSenhaExcecaoTest() throws NegocioException {
		String login = "login";
		UsuarioAD usuarioAD = criarUsuarioAd(1);
		Mockito.when(ldapApiClient.verificarDadosRedefinicaoSenha(login)).thenReturn(usuarioAD);
		Mockito.doThrow(new NegocioException(CodigoMensagem.NAO_POSSUI_MESMO_VINCULO)).when(sinfoApiClient).verificarPossuiMesmoVinculo(usuarioAD);
		
		Assertions.assertThrows(NegocioException.class, () -> dadosRedefinirSenhaService.criarDadosRedefinirSenha(login));
		
		Mockito.verify(emailService, Mockito.never()).enviarEmailRedefinirSenha(Mockito.any(DadosRedefinirSenha.class));
	}
}
