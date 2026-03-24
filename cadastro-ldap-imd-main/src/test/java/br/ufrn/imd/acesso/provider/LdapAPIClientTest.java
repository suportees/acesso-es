package br.ufrn.imd.acesso.provider;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Hashtable;

import javax.naming.NameNotFoundException;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;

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
import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.model.Setor;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.Unidade;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.repository.TipoVinculoRepository;
import br.ufrn.imd.acesso.services.CursoService;
import br.ufrn.imd.acesso.services.DadosConfiguracaoService;
import br.ufrn.imd.acesso.services.DadosRedefinirSenhaService;
import br.ufrn.imd.acesso.services.SolicitacaoCadastroService;
import br.ufrn.imd.acesso.services.UsuarioADService;
import br.ufrn.imd.imdevframe.exception.NegocioException;

@ExtendWith(MockitoExtension.class)
class LdapAPIClientTest {
	
//	@InjectMocks
//	private LdapAPIClient ldapAPIClient;
//
//	@Mock
//	private CursoService cursoService;
//
//	@Mock
//	private SolicitacaoCadastroService solicitacaoCadastroService;
//
//	@Mock
//	private DirContext authContext;
//
//	@Mock
//	private DadosRedefinirSenhaService drsService;
//
//	@Mock
//	private UsuarioADService discenteService;
//
//	@Mock
//	private DadosConfiguracaoService dadosConfiguracaoService;
//
//	@Mock
//	private Hashtable authEnv;
//
//	@Mock
//	private TipoVinculoRepository tipoVinculoExternoRepository;
//
//	private UsuarioAD discente;
//
//	private SolicitacaoCadastro solicitacaoCadastro;
//
//	private DadosConfiguracao dadosConfiguracao;
//
//	@BeforeEach
//    public void setUp() {
//    	MockitoAnnotations.openMocks(this);
//    	initData();
//    }
//
//	private void initData() {
//		discente = gerarDiscente(1);
//		solicitacaoCadastro = gerarSolicitacaoCadastro(1, discente);
//		dadosConfiguracao = new DadosConfiguracao();
//		dadosConfiguracao.setCaminho("teste_ldap");
//		Date date;
//		try {
//			date = new SimpleDateFormat("yyyy-MM-dd").parse("2022-12-12");
//			dadosConfiguracao.setDataExpiracao(date);
//		} catch (ParseException e) {
//
//		}
//
//	}
//
//	public SolicitacaoCadastro gerarSolicitacaoCadastro(int id, UsuarioAD d) {
//		SolicitacaoCadastro sc = new SolicitacaoCadastro();
//		sc.setUsuarioAD(d);
//		return sc;
//	}
//
//	public UsuarioAD gerarDiscente(int id) {
//		UsuarioAD d = new UsuarioAD();
//		d.setCpf("000.000.000-0"+id);
//		d.setId(id);
//		d.setIdCurso(id);
//		d.setIdApi(id);
//		d.setDn("dn"+id);
//		d.setLogin("login"+id);
//		d.setNome("Zé do pão "+id);
//		d.setMatricula("2000100"+id);
//		d.setEmail("mail@mail.com");
//		d.setTipoVinculo(new TipoVinculo());
//		d.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.DISCENTE);
//		SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd");
//		try {
//			d.setDataExpiraCadastro(sd.parse("2021-12-30"));
//		} catch (ParseException e) {
//
//		}
//		return d;
//	}
//
//	public UsuarioAD gerarServidor(int id) {
//		UsuarioAD d = new UsuarioAD();
//		d.setCpf("000.000.000-0"+id);
//		d.setId(id);
//		d.setIdApi(id);
//		d.setDn("dn"+id);
//		d.setLogin("login"+id);
//		d.setNome("Zé do pão "+id);
//		d.setMatricula("2000100"+id);
//		d.setEmail("mail@mail.com");
//		d.setTipoVinculo(new TipoVinculo());
//		d.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.SERVIDOR);
//		d.setCargo("Técnico de TI");
//
//		Unidade unidade = new Unidade();
//		unidade.setNome("CIVT");
//		unidade.setCaminho("IMD/CIVT");
//
//		Setor setor = new Setor();
//		setor.setNome("DTI");
//		setor.setCaminho("IMD/CIVT/DTI");
//		d.setSetor(setor);
//		d.setUnidade(unidade);
//
//		SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd");
//		try {
//			d.setDataExpiraCadastro(sd.parse("2021-12-30"));
//		} catch (ParseException e) {
//
//		}
//		return d;
//	}
//
//	@DisplayName("Teste get caminho dn servidor")
//	@Test
//	void getCaminhoDnTestServidor() {
//		/**Unidade e Setor presentes*/
//		UsuarioAD servidor = gerarServidor(1);
//		String dnEsperado = "cn=Zé do pão 1,ou=DTI,ou=CIVT,ou=IMD,dc=imd,dc=local";
//		String dnRetornado = ldapAPIClient.getCaminhoDN(servidor);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//
//		/**Unidade e Setor presentes*/
//		servidor.setSetor(null);
//		dnEsperado = "cn=Zé do pão 1,ou=CIVT,ou=IMD,dc=imd,dc=local";
//		dnRetornado = ldapAPIClient.getCaminhoDN(servidor);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//	}
//
//	@DisplayName("Teste get caminho dn aluno")
//	@Test
//	void getCaminhoDnTestAluno() {
//		/**Caminho Técnico/BTI*/
//		String caminho = "IMD/Alunos/Tecnico/BTI";
//		Curso curso = new Curso();
//		curso.setId(1);
//		curso.setNome("Curso "+1);
//		curso.setCaminho(caminho);
//		discente.setCurso(caminho);
//		discente.setTipoVinculo(new TipoVinculo());
//		discente.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.DISCENTE);
//		Mockito.when(cursoService.findByIdSinfo(1)).thenReturn(curso);
//		String dnEsperado = "cn=Zé do pão 1,ou=BTI,ou=Tecnico,ou=Alunos,ou=IMD,dc=imd,dc=local";
//		String dnRetornado = ldapAPIClient.getCaminhoDN(discente);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//
//		/**Caminho com 3 niveis de diretorio*/
//		caminho = "IMD/Alunos/Tecnico/2021/Turma 1";
//		discente.setCaminho(caminho);
//		curso.setCaminho(caminho);
//		dnEsperado = "cn=Zé do pão 1,ou=Turma 1,ou=2021,ou=Tecnico,ou=Alunos,ou=IMD,dc=imd,dc=local";
//		dnRetornado = ldapAPIClient.getCaminhoDN(discente);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//
//		/**Caminho com 1 nivel de diretorio*/
//		caminho = "IMD/Alunos/Tecnico";
//		discente.setCaminho(caminho);
//		curso.setCaminho(caminho);
//		dnEsperado = "cn=Zé do pão 1,ou=Tecnico,ou=Alunos,ou=IMD,dc=imd,dc=local";
//		dnRetornado = ldapAPIClient.getCaminhoDN(discente);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//
//		/**Caminho vazio*/
//		caminho = "";
//		discente.setCaminho(caminho);
//		curso.setCaminho(caminho);
//		dnEsperado = "cn=Zé do pão 1,dc=imd,dc=local";
//		dnRetornado = ldapAPIClient.getCaminhoDN(discente);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//
//		/**Caminho com barras a mais*/
//		caminho = "/Tecnico/BTI/";
//		discente.setCaminho(caminho);
//		curso.setCaminho(caminho);
//		dnEsperado = "cn=Zé do pão 1,ou=BTI,ou=Tecnico,dc=imd,dc=local";
//		dnRetornado = ldapAPIClient.getCaminhoDN(discente);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//	}
//
//	@DisplayName("Teste get caminho dn usuário externo")
//	@Test
//	void getCaminhoDnTestUsuarioExterno() {
//		/**Unidade e Setor presentes*/
//		UsuarioAD usuarioExterno = gerarDiscente(1);
//		usuarioExterno.setTipoVinculo(new TipoVinculo());
//		usuarioExterno.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.USUARIO_EXTERNO);
//		usuarioExterno.getTipoVinculo().setNome("Outros");
//		usuarioExterno.getTipoVinculo().setCaminho("IMD/UNIDADES/OUTROS");
//		String dnEsperado = "cn=Zé do pão 1,ou=OUTROS,ou=UNIDADES,ou=IMD,dc=imd,dc=local";
//		String dnRetornado = ldapAPIClient.getCaminhoDN(usuarioExterno);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//
//	}
//
//	@DisplayName("Dado que o usuário em questão solicitou o cadastro de forma genérica sem ter um curso do IMD vinculado, espera-se que o caminho obtido seja baseado no caminho genérico dos dados de configuração gerais, cuja OU base é teste_ldap")
//	@Test
//	void getCaminhoDnCursoNullTest() {
//		/**Há uma solicitação*/
//		String caminho = "IMD/Alunos/Tecnico/BTI";
//		discente.setCaminho(caminho);
//		Mockito.when(dadosConfiguracaoService.getDados()).thenReturn(dadosConfiguracao);
//		Mockito.when(cursoService.findByIdSinfo(1)).thenReturn(null);
//		String dnEsperado = "cn=Zé do pão 1,ou=teste_ldap,dc=imd,dc=local";
//		String dnRetornado = ldapAPIClient.getCaminhoDN(discente);
//		Assertions.assertEquals(dnEsperado, dnRetornado);
//	}
//
//	@Test
//	@DisplayName("Cadastrar discente")
//	void criarUsuarioADTest() throws NegocioException {
//		Mockito.when(dadosConfiguracaoService.getDados()).thenReturn(dadosConfiguracao);
//		UsuarioAD discente = gerarDiscente(1);
//		LdapAPIClient spy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(spy).autenticacaoAdmin();
//		Mockito.doNothing().when(spy).validarUsuario(discente);
//		Mockito.doReturn("cn=Zé do pão 1,ou=BTI,ou=Tecnico,ou=Alunos,ou=IMD,dc=imd,dc=local").when(spy).getCaminhoDN(discente);
//
//		discente = spy.criarUsuarioAD(discente);
//		Assertions.assertEquals(discente.getDataExpiraCadastro(), dadosConfiguracao.getDataExpiracao());
//		Assertions.assertTrue(discente.getAtivo());
//		Assertions.assertEquals("cn=Zé do pão 1,ou=BTI,ou=Tecnico,ou=Alunos,ou=IMD,dc=imd,dc=local", discente.getDn());
//	}
//
//	@Test
//	@DisplayName("Cadastrar discente: dados configuração null: ERRO_OPERACAO esperado")
//	void criarUsuarioADDadosConfigNullTest() throws NegocioException {
//		Mockito.when(dadosConfiguracaoService.getDados()).thenReturn(null);
//		UsuarioAD discente = gerarDiscente(1);
//		LdapAPIClient spy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(spy).autenticacaoAdmin();
//		Mockito.doNothing().when(spy).validarUsuario(discente);
//		Mockito.doReturn("cn=Zé do pão 1,ou=BTI,ou=Tecnico,ou=Alunos,ou=IMD,dc=imd,dc=local").when(spy).getCaminhoDN(discente);
//
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> spy.criarUsuarioAD(discente));
//		Assertions.assertEquals(CodigoMensagem.ERRO_OPERACAO, ne.getMessage());
//	}
//
//	@Test
//	@DisplayName("Cadastrar discente: usuario invalido")
//	void criarUsuarioUsuarioInvalidoTest() throws NegocioException {
//		UsuarioAD discente = gerarDiscente(1);
//		LdapAPIClient spy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(spy).autenticacaoAdmin();
//		Mockito.doThrow(NegocioException.class).when(spy).validarUsuario(discente);
//		Assertions.assertThrows(NegocioException.class, () -> spy.criarUsuarioAD(discente));
//	}
//
//	@Test
//	@DisplayName("Atualizar cadastro")
//	void atualizarCadastroTest() throws NegocioException, NamingException {
//		Mockito.when(dadosConfiguracaoService.getDados()).thenReturn(dadosConfiguracao);
//		UsuarioAD discente = gerarDiscente(1);
//		discente.setAtivo(true);
//		LdapAPIClient spy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(spy).autenticacaoAdmin();
//
//		discente = spy.atualizarCadastro(discente);
//		Assertions.assertEquals(discente.getDataExpiraCadastro(), dadosConfiguracao.getDataExpiracao());
//		Assertions.assertTrue(discente.getAtivo());
//		Mockito.verify(authContext).rename("dn1", "cn=Zé do pão 1,ou=teste_ldap,dc=imd,dc=local");
//	}
//
//	@Test
//	@DisplayName("Alterar senha usuário")
//	void alterarSenhaUsuarioTest() throws NegocioException, NamingException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//		Mockito.when(dadosConfiguracaoService.getDados()).thenReturn(dadosConfiguracao);
//		Date date = Date.from(LocalDate.of(2022, 1, 1).atStartOfDay(ZoneId.of("America/Sao_Paulo")).toInstant());
//
//		ldapAPISpy.alterarSenhaUsuarioAD("dn1", "login", "123456!Qq", date) ;
//
//		byte[] passwordBytes = {34, 0, 49, 0, 50, 0, 51, 0, 52, 0, 53, 0, 54, 0, 33, 0, 81, 0, 113, 0, 34, 0};
//		Mockito.verify(ldapAPISpy).criarAtributoModificacao("unicodePwd", passwordBytes);
//		Mockito.verify(ldapAPISpy).criarAtributoModificacao("accountExpires", "132854796000000000");
//		Mockito.verify(authContext).modifyAttributes(Mockito.eq("dn1"), Mockito.any());
//	}
//
//	@Test
//	@DisplayName("Alterar senha usuário login não encontrado no banco")
//	void alterarSenhaUsuarioLoginNaoEncontradoNoBancoTestTest() throws NegocioException, NamingException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//		Mockito.when(dadosConfiguracaoService.getDados()).thenReturn(dadosConfiguracao);
//		ldapAPISpy.alterarSenhaUsuarioAD("dn1", "login", "123456!Qq", new Date()) ;
//		Mockito.verify(authContext).modifyAttributes(Mockito.anyString(), Mockito.any());
//		Mockito.verify(discenteService, Mockito.never()).salvar(Mockito.any());
//	}
//
//	@Test
//	@DisplayName("Alterar senha usuário: caso entre com uma senha igual, não deve ser possível alterar")
//	void alterarSenhaUsuarioSenhaRepetidaTest() throws NegocioException, NamingException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//		Mockito.doThrow(new NegocioException(CodigoMensagem.SENHA_REPETIDA)).when(ldapAPISpy).verificarSenhaRepetida("login", "123456!Qq");
//		Mockito.when(dadosConfiguracaoService.getDados()).thenReturn(dadosConfiguracao);
//
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPISpy.alterarSenhaUsuarioAD("dn1", "login", "123456!Qq", new Date()));
//
//		Assertions.assertEquals(CodigoMensagem.SENHA_REPETIDA, ne.getMessage());
//		Mockito.verify(authContext, Mockito.never()).modifyAttributes(Mockito.anyString(), Mockito.any());
//		Mockito.verify(discenteService, Mockito.never()).salvar(Mockito.any());
//	}
//
//
//	@Test
//	@DisplayName("Alterar senha usuário login não encontrado no AD")
//	void alterarSenhaUsuarioLoginNaoEncontradoNoAD() throws NegocioException, NamingException  {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//		Mockito.when(dadosConfiguracaoService.getDados()).thenReturn(dadosConfiguracao);
//		Mockito.doThrow(NamingException.class).when(authContext).modifyAttributes(Mockito.anyString(), Mockito.any());
//
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPISpy.alterarSenhaUsuarioAD("dn1", "login", "123456!Qq", new Date()));
//		//Ver se lança a exceção e não faz nada sobre atualizar os dados do discente e nem sobre redefinir senha
//		Assertions.assertEquals(CodigoMensagem.MATRICULA_OU_EMAIL_INCORRETO, ne.getMessage());
//		Mockito.verify(discenteService, Mockito.never()).salvar(Mockito.any());
//	}
//
//	@Test
//	@DisplayName("Validar usuário")
//	void validarUsuarioTest() throws NamingException, NegocioException{
//		String matricula = discente.getMatricula();
//		String email = discente.getEmail();
//		String login = discente.getLogin();
//		NamingEnumeration<SearchResult> results = Mockito.mock(NamingEnumeration.class);
//		SearchResult sr = Mockito.mock(SearchResult.class);
//		Attributes attr = Mockito.mock(Attributes.class);
//		Attribute atributoMatricula = Mockito.mock(Attribute.class);
//		Attribute atributoEmail = Mockito.mock(Attribute.class);
//		Attribute atributoLogin = Mockito.mock(Attribute.class);
//		Mockito.when(authContext.search(Mockito.anyString(), Mockito.anyString(), Mockito.any(SearchControls.class))).thenReturn(results);
//
//		//Verificação de discente cujos dados não são encontrados no AD, portanto é válido para cadastrar
//		Mockito.when(results.hasMore()).thenReturn(false);
//		Assertions.assertDoesNotThrow(() -> ldapAPIClient.validarUsuario(discente));
//
//		//Verificação de discente com número de matrícula já existente no AD
//		Mockito.when(results.hasMore()).thenReturn(true);
//		Mockito.when(results.next()).thenReturn(sr);
//		Mockito.when(sr.getAttributes()).thenReturn(attr);
//		Mockito.when(attr.get("description")).thenReturn(atributoMatricula);
//		Mockito.when(atributoMatricula.get()).thenReturn(matricula);
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPIClient.validarUsuario(discente));
//		Assertions.assertEquals(CodigoMensagem.USUARIO_DADOS_JA_EXISTE, ne.getMessage());
//		Assertions.assertEquals("número de matrícula", ne.getArgs()[0]);
//
//		//Verificação de discente com login já existente no AD
//		Mockito.when(attr.get("sAMAccountName")).thenReturn(atributoLogin);
//		Mockito.when(atributoLogin.get()).thenReturn(login);
//		Mockito.when(atributoMatricula.get()).thenReturn("");
//		Mockito.when(atributoEmail.get()).thenReturn("");
//		ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPIClient.validarUsuario(discente));
//		Assertions.assertEquals(CodigoMensagem.USUARIO_DADOS_JA_EXISTE, ne.getMessage());
//		Assertions.assertEquals("login", ne.getArgs()[0]);
//
//		//Verificação de discente com ejá existente no AD
//		Mockito.when(attr.get("mail")).thenReturn(atributoEmail);
//		Mockito.when(atributoEmail.get()).thenReturn(email);
//		Mockito.when(atributoMatricula.get()).thenReturn("");
//		Mockito.when(atributoLogin.get()).thenReturn("");
//		ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPIClient.validarUsuario(discente));
//		Assertions.assertEquals(CodigoMensagem.USUARIO_DADOS_JA_EXISTE, ne.getMessage());
//		Assertions.assertEquals("e-mail", ne.getArgs()[0]);
//	}
//
//	@Test
//	@DisplayName("Sincronizar situação discente AD")
//	void sincronizarSituacaoDiscenteADTest() throws NamingException, NegocioException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//		String cn = "";
//		String email = discente.getEmail();
//		String login = discente.getLogin();
//		String dn = "caminho dn";
//		NamingEnumeration<SearchResult> results = Mockito.mock(NamingEnumeration.class);
//		SearchResult sr = Mockito.mock(SearchResult.class);
//		Mockito.when(authContext.search(Mockito.anyString(), Mockito.anyString(), Mockito.any(SearchControls.class))).thenReturn(results);
//
//		Attributes attr = Mockito.mock(Attributes.class);
//		Attribute atributoCn= Mockito.mock(Attribute.class);
//		Attribute atributoMatricula = Mockito.mock(Attribute.class);
//		Attribute atributoLogin = Mockito.mock(Attribute.class);
//		Attribute atributoDn = Mockito.mock(Attribute.class);
//		Attribute atributoExpires = Mockito.mock(Attribute.class);
//
//		Mockito.when(attr.get("cn")).thenReturn(atributoCn);
//		Mockito.when(atributoMatricula.get()).thenReturn(cn);
//
//
//		Mockito.when(attr.get("description")).thenReturn(atributoMatricula);
//		Mockito.when(atributoMatricula.get()).thenReturn("123456789");
//
//		Mockito.when(attr.get("sAMAccountName")).thenReturn(atributoLogin);
//		Mockito.when(atributoLogin.get()).thenReturn(login);
//
//		Mockito.when(attr.get("distinguishedName")).thenReturn(atributoDn);
//		Mockito.when(atributoDn.get()).thenReturn(dn);
//
//		Mockito.when(attr.get("accountExpires")).thenReturn(atributoExpires);
//		Object expires = "759944428000000000";
//		Mockito.when(atributoExpires.get()).thenReturn(expires);//19/12/2021
//
//		Mockito.when(results.hasMore()).thenReturn(true);
//		Mockito.when(results.next()).thenReturn(sr);
//		Mockito.when(sr.getAttributes()).thenReturn(attr);
//
//		UsuarioAD discente = gerarDiscente(1);
//
//		//Quando é encontrado uma matrícula diferente da passada como parâmetro enquanto
//		//é o mesmo login, espera-se que dispare a exceção USUARIO_DADOS_JA_EXISTE
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPISpy.sincronizarSituacaoUsuarioAD(discente));
//		Assertions.assertEquals(CodigoMensagem.USUARIO_DADOS_JA_EXISTE, ne.getMessage());
//
//		/**CRIAR UM DISCENTE NOVO, NÃO EXISTINDO NENHUMA REFERÊNCIA PRA ELE NO AD. O MÉTODO NÃO PRECISA FAZER NADA*/
//		Mockito.when(results.hasMore()).thenReturn(false);
//		UsuarioAD discente2 = gerarDiscente(2);
//		discente2 = ldapAPISpy.sincronizarSituacaoUsuarioAD(discente2);
//		SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd");
//		Assertions.assertFalse(discente2.isAtualizarCadastro());
//		try {
//			Assertions.assertEquals(discente2.getDataExpiraCadastro(), (sd.parse("2021-12-30")));
//		} catch (ParseException e) {
//
//		}
//
//		/**CRIAR UM DISCENTE NOVO, NÃO EXISTINDO NENHUMA REFERÊNCIA PRA ELE NO AD. O MÉTODO NÃO PRECISA FAZER NADA*/
//		Mockito.when(results.hasMore()).thenReturn(true);
//		UsuarioAD discente3 = gerarDiscente(3);
//		discente3.setEmail(email);
//		discente3.setLogin("login1");
//		Mockito.when(attr.get("accountExpires")).thenReturn(atributoExpires);
//		expires = "132499692000000000";//16/11/2020
//		Mockito.when(atributoExpires.get()).thenReturn(expires);
//
//		discente3 = ldapAPISpy.sincronizarSituacaoUsuarioAD(discente3);
//		Assertions.assertTrue(discente3.isAtualizarCadastro());
//		Assertions.assertEquals("2020-11-16", sd.format(discente3.getDataExpiraCadastro()));
//
//	}
//
//	@Test
//	@DisplayName("Validar caminho")
//	void validarCaminhoTest() throws NegocioException, NamingException {
//		LdapAPIClient spy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(spy).autenticacaoAdmin();
//		String caminho = "Tecnico/BTI/Turma 1";
//		String dnEsperado = "ou=BTI,ou=Tecnico,dc=imd,dc=local";
//		NamingEnumeration<SearchResult> results = Mockito.mock(NamingEnumeration.class);
//		Mockito.when(authContext.search(Mockito.anyString(), Mockito.anyString(), Mockito.any(SearchControls.class))).thenReturn(results);
//		Mockito.when(results.hasMore()).thenReturn(true);
//		String dnRetornado = spy.validarCaminho(caminho);
//		Assertions.assertEquals(dnRetornado, dnEsperado);
//	}
//
//	@Test
//	@DisplayName("Validar caminho: nó pai inexistente")
//	void validarCaminhoBaseErroTest() throws NegocioException, NamingException {
//		LdapAPIClient spy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(spy).autenticacaoAdmin();
//		String caminho = "Tecnico/BTI/Turma 1";
//		Mockito.when(authContext.search(Mockito.anyString(), Mockito.anyString(), Mockito.any(SearchControls.class))).thenReturn(null);
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> spy.validarCaminho(caminho));
//		Assertions.assertEquals(CodigoMensagem.OU_INEXISTENTE_BASE_EXISTENTE, ne.getMessage());
//	}
//
//	@Test
//	@DisplayName("Validar caminho: inexistente")
//	void validarCaminhoInexistenteTest() throws NegocioException, NamingException {
//		LdapAPIClient spy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(spy).autenticacaoAdmin();
//		String caminho = "btr/joaninha/ts";
//		Mockito.when(authContext.search(Mockito.anyString(), Mockito.anyString(), Mockito.any(SearchControls.class))).thenThrow(new NameNotFoundException("caminho_inexistente"));
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> spy.validarCaminho(caminho));
//		Assertions.assertEquals(CodigoMensagem.OU_INEXISTENTE, ne.getMessage());
//	}
//
//	//=======================================================================================
//	//Testes para o método verificarDadosRedefinicaoSenha
//	//=======================================================================================
//
//	@Test
//	@DisplayName("Verifica se os dados do usuário são retornardos de acordo")
//	void verificarDadosRedefinicaoSenhaTest() throws NegocioException, NamingException {
//		LdapAPIClient spy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(spy).autenticacaoAdmin();
//
//		SearchResult sr = Mockito.mock(SearchResult.class);
//		Attributes attr = Mockito.mock(Attributes.class);
//		Attribute atributoDn = Mockito.mock(Attribute.class);
//		Attribute atributoSama= Mockito.mock(Attribute.class);
//		Attribute atributoName= Mockito.mock(Attribute.class);
//		Attribute atributoDescription= Mockito.mock(Attribute.class);
//		Attribute atributoMail = Mockito.mock(Attribute.class);
//
//		Mockito.when(attr.get("distinguishedName")).thenReturn(atributoDn);
//		Mockito.when(attr.get("sAMAccountName")).thenReturn(atributoSama);
//		Mockito.when(attr.get("name")).thenReturn(atributoName);
//		Mockito.when(attr.get("description")).thenReturn(atributoDescription);
//		Mockito.when(attr.get("mail")).thenReturn(atributoMail);
//
//		Mockito.when(atributoDn.get()).thenReturn("dn");
//		Mockito.when(atributoSama.get()).thenReturn("login");
//		Mockito.when(atributoName.get()).thenReturn("name");
//		Mockito.when(atributoDescription.get()).thenReturn("0928189");
//		Mockito.when(atributoMail.get()).thenReturn("mail@si.ufrn.br");
//
//		NamingEnumeration<SearchResult> results = Mockito.mock(NamingEnumeration.class);
//		Mockito.when(authContext.search(Mockito.anyString(), Mockito.anyString(), Mockito.any(SearchControls.class))).thenReturn(results);
//		Mockito.when(sr.getAttributes()).thenReturn(attr);
//		Mockito.when(results.hasMore()).thenReturn(true);
//		Mockito.when(results.next()).thenReturn(sr);
//
//		UsuarioAD usuarioAD = spy.verificarDadosRedefinicaoSenha("loginouemail@teste.com");
//
//		// Verifica se o objeto UsuarioAD retornado tem os atributos esperados
//		Assertions.assertEquals("name", usuarioAD.getNome());
//		Assertions.assertEquals("mail@si.ufrn.br", usuarioAD.getEmail());
//		Assertions.assertEquals("0928189", usuarioAD.getMatricula());
//		Assertions.assertEquals("login", usuarioAD.getLogin());
//		Assertions.assertEquals("dn", usuarioAD.getDn());
//	}
//
//	//=======================================================================================
//	//Testes para o método criarUO
//	//=======================================================================================
//
//	@Test
//	@DisplayName("Criar UO ao cadastrar um usuário")
//	void criarUOTest() throws NegocioException, NamingException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//		Mockito.doReturn(false).when(ldapAPISpy).existeUO("ou=TESTE,dc=imd,dc=local");
//		TipoVinculo tve = new TipoVinculo();
//		tve.setCaminho("TESTE");
//
//		ldapAPISpy.criarUO(tve.getCaminho());
//
//		Mockito.verify(authContext).createSubcontext(Mockito.eq("ou=TESTE,dc=imd,dc=local"), Mockito.any(Attributes.class));
//	}
//
//	@Test
//	@DisplayName("Não deve ser possível criar UO com caminho inconsistente")
//	void criarUOCaminhoInconsistenteTest() throws NegocioException, NamingException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//		Mockito.doReturn(false).when(ldapAPISpy).existeUO("ou=,dc=imd,dc=local");
//		TipoVinculo tve = new TipoVinculo();
//		tve.setCaminho("");
//
//		Mockito.doThrow(NamingException.class).when(authContext).createSubcontext(Mockito.anyString(), Mockito.any(Attributes.class));
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPISpy.criarUO(tve.getCaminho()));
//
//		Assertions.assertEquals(CodigoMensagem.CAMINHO_INCONSISTENTE, ne.getMessage());
//	}
//
//	//=======================================================================================
//	//Testes para o método alterarEmailUsuarioAD
//	//=======================================================================================
//
//	@Test
//	@DisplayName("Alterar email usuário")
//	void alterarEmailUsuarioTest() throws NegocioException, NamingException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//
//		NamingEnumeration<SearchResult> results = Mockito.mock(NamingEnumeration.class);
//		Mockito.when(authContext.search(Mockito.anyString(), Mockito.anyString(), Mockito.any(SearchControls.class))).thenReturn(results);
//		Mockito.when(results.hasMore()).thenReturn(false);
//		ldapAPISpy.alterarEmailUsuarioAD(discente.getDn(), "novoemail@email.com");
//
//		Mockito.verify(ldapAPISpy).criarAtributoModificacao("mail", "novoemail@email.com");
//		Mockito.verify(authContext).modifyAttributes(Mockito.eq(discente.getDn()), Mockito.any());
//	}
//
//	@Test
//	@DisplayName("Alterar email do usuário, mas o mesmo não é encontrado no banco")
//	void alterarEmailUsuarioNaoEncontradoNoBancoTest() throws NegocioException, NamingException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//		Mockito.doNothing().when(ldapAPISpy).verificarEmailRepetido(Mockito.any());
//
//		Mockito.doThrow(NamingException.class).when(authContext).modifyAttributes(Mockito.anyString(), Mockito.any());
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPISpy.alterarEmailUsuarioAD("dn1", "novoemail@mail.com"));
//
//		Assertions.assertEquals(CodigoMensagem.MATRICULA_OU_EMAIL_INCORRETO, ne.getMessage());
//		Mockito.verify(discenteService, Mockito.never()).salvar(Mockito.any());
//	}
//
//	//=======================================================================================
//	//Testes para o método verificarEmailRepetido
//	//=======================================================================================
//
//	@Test
//	@DisplayName("Alterar email usuário: caso o email já exista não deve ser possível alterar")
//	void alterarEmailRepetidoTest() throws NegocioException {
//		LdapAPIClient ldapAPISpy = Mockito.spy(ldapAPIClient);
//		Mockito.doNothing().when(ldapAPISpy).autenticacaoAdmin();
//
//		Mockito.doThrow(new NegocioException(CodigoMensagem.EMAIL_REPETIDO)).when(ldapAPISpy).verificarEmailRepetido("mail@mail.com");
//		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> ldapAPISpy.alterarEmailUsuarioAD(discente.getDn(), "mail@mail.com"));
//
//		Assertions.assertEquals(CodigoMensagem.EMAIL_REPETIDO, ne.getMessage());
//		Mockito.verify(discenteService, Mockito.never()).salvar(Mockito.any());
//	}
}

