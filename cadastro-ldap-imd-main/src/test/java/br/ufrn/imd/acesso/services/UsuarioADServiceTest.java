package br.ufrn.imd.acesso.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.repository.UsuarioADRepository;
import br.ufrn.imd.imdevframe.exception.NegocioException;

@ExtendWith(MockitoExtension.class)
class UsuarioADServiceTest {

	@InjectMocks
	private UsuarioADService usuarioADService;
	
	@Mock
	private UsuarioADRepository usuarioADRepository;
	
	@Mock
	private LdapAPIClient ldapApiClient;
	
	@Mock
	private AcessoEmailService emailService;
	
	@Mock
	private SolicitacaoCadastroService solicitacaoCadastroService;
	
	private UsuarioAD usuarioAD;
	
	private List<UsuarioAD> lista = new ArrayList<UsuarioAD>();
	
	@BeforeEach
    public void setUp() {
    	MockitoAnnotations.openMocks(this);
    	initData();
    }
	
	public UsuarioAD gerarusuarioAD(int id) {
		UsuarioAD usuarioAD = new UsuarioAD();
		usuarioAD.setCpf("000.000.000-0"+id);
		usuarioAD.setId(id);
		usuarioAD.setIdApi(id);
		usuarioAD.setDn("dn"+id);
		usuarioAD.setLogin("login"+id);
		usuarioAD.setNome("Zé do pão "+id);
		return usuarioAD;
	}
	
	private void initData() {
		usuarioAD = new UsuarioAD();
		usuarioAD.setCpf("000.000.000-00");
		usuarioAD.setCurso("TECNOLOGIA DE TI");
		usuarioAD.setDataExpiraCadastro(new Date());
		usuarioAD.setEmail("usuarioAD@mail.com.br");
		usuarioAD.setIdApi(4);
		usuarioAD.setIdCurso(4);
		usuarioAD.setMatricula("123");
		usuarioAD.setNome("Zé do pão");
		usuarioAD.setLogin("login");
		usuarioAD.setDn("dn");
		for(int i = 1; i < 5; i++) {
			UsuarioAD usuarioAD1 = gerarusuarioAD(i);
			usuarioAD1.setAtualizarCadastro(false);
			lista.add(usuarioAD1);
		}
	}
	
	@Test
	@DisplayName("Atualizar lista de usuarioADs API com informações do banco: cadastro não finalizado, já possui dados no banco portanto tem que atualizar tudo")
	void atualizarListausuarioADsAPIComInformacoesDoBancoTest() throws NegocioException {
		List<UsuarioAD> listaVinculos = new ArrayList<UsuarioAD>();
		for(int i = 1; i <= 3; i++) {
			UsuarioAD usuarioAD = new UsuarioAD();
			usuarioAD.setCpf("000.000.000-01");
			usuarioAD.setIdApi(1);
			usuarioAD.setIdCurso(i);
			usuarioAD.setCurso("Curso "+i);
			usuarioAD.setFinalizouCadastro(false);
			listaVinculos.add(usuarioAD);
		}
		UsuarioAD usuario = gerarusuarioAD(1);
		Mockito.when(usuarioADRepository.findByCPF("000.000.000-01")).thenReturn(usuario);
		listaVinculos = usuarioADService.atualizarListausuarioADsAPIComInformacoesDoBanco(listaVinculos);
		for(int i = 0; i < 3; i++) {
			Assertions.assertEquals("login1", listaVinculos.get(i).getLogin());
			Assertions.assertEquals("dn1", listaVinculos.get(i).getDn());
			Assertions.assertEquals(1, listaVinculos.get(i).getId());
			Assertions.assertFalse(listaVinculos.get(i).isAtualizarCadastro());
		}
		
		listaVinculos = new ArrayList<UsuarioAD>();
		listaVinculos = usuarioADService.atualizarListausuarioADsAPIComInformacoesDoBanco(listaVinculos);
		Assertions.assertEquals(0, listaVinculos.size());
	}
	
	@DisplayName("Atualizar lista de usuarioADs API com informações do banco: não possui nada no banco portanto nada é feito")
	@Test
	void atualizarListausuarioADsAPIComInformacoesDoBancoNaoAchouTest() throws NegocioException {
		List<UsuarioAD> listaVinculos = new ArrayList<UsuarioAD>();
		UsuarioAD usuarioAD = gerarusuarioAD(9);
		usuarioAD.setFinalizouCadastro(false);
		listaVinculos.add(usuarioAD);
		Mockito.when(usuarioADRepository.findByCPF("000.000.000-09")).thenReturn(null);
		listaVinculos = usuarioADService.atualizarListausuarioADsAPIComInformacoesDoBanco(listaVinculos);
		Assertions.assertEquals("login9", listaVinculos.get(0).getLogin());
		Assertions.assertEquals("dn9", listaVinculos.get(0).getDn());
		Assertions.assertEquals(9, listaVinculos.get(0).getId());
		Assertions.assertFalse(listaVinculos.get(0).isAtualizarCadastro());
	}
	
//	@Test
//	@DisplayName("Processar cadastro usuarioAD: Novo cadastro")
//	void processarCadastroNovoCadastroTest() throws NegocioException {
//		UsuarioAD usuarioAD = gerarusuarioAD(11);
//		usuarioAD.setSenha("123456!Qq");
//		usuarioAD.setEmail("desenv@si.com");
//		usuarioAD.setAtualizarCadastro(false);
//		usuarioAD.setFinalizouCadastro(false);
//		SolicitacaoCadastro sc = new SolicitacaoCadastro();
//		Mockito.when(solicitacaoCadastroService.findSolicitacaoAtualByUsuarioADLogin(Mockito.anyString())).thenReturn(sc);
//		Mockito.when(ldapApiClient.criarUsuarioAD(usuarioAD)).thenReturn(usuarioAD);
//		UsuarioAD usuarioADSalvo = Assertions.assertDoesNotThrow(() -> usuarioADService.processarCadastro(usuarioAD));
//		Assertions.assertTrue(usuarioADSalvo.isFinalizouCadastro());
//		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO,sc.getStatus());
//	}
	
	//Teste não executado porque a validação do email agora é via anotacao @Email, já no controller
	@DisplayName("Processar cadastro usuarioAD: Não possui email válido")
	void processarCadastroNovoCadastroEmailInvalidoTest() throws NegocioException {
		UsuarioAD usuarioAD = gerarusuarioAD(11);
		usuarioAD.setSenha("123456!Qq");
		usuarioAD.setEmail("desenv@.com"); //Email fora do formato correto
		usuarioAD.setAtualizarCadastro(false);
		usuarioAD.setFinalizouCadastro(false);
		Assertions.assertThrows(NegocioException.class, () -> solicitacaoCadastroService.processarCadastro(usuarioAD));
	}
	
	//Teste não executado porque a validação do email agora é via anotacao @Email, já no controller
	@DisplayName("Processar cadastro usuarioAD: Não possui email válido(apenas o @, não o .)")
	void processarCadastroNovoCadastroEmailInvalidoSemPontoTest() throws NegocioException {
		UsuarioAD usuarioAD = gerarusuarioAD(11);
		usuarioAD.setSenha("123456!Qq");
		usuarioAD.setEmail("desenv@com"); //Email fora do formato correto
		usuarioAD.setAtualizarCadastro(false);
		usuarioAD.setFinalizouCadastro(false);
		Assertions.assertThrows(NegocioException.class, () -> solicitacaoCadastroService.processarCadastro(usuarioAD));
	}
	
//	@Test
//	@DisplayName("Processar cadastro usuarioAD: Novo cadastro - possui curso IMD")
//	void processarCadastroNovoCadastroPossuuiCursoIMDTest() throws NegocioException {
//		UsuarioAD usuarioAD = gerarusuarioAD(11);
//		usuarioAD.setSenha("123456!Qq");
//		usuarioAD.setAtualizarCadastro(false);
//		usuarioAD.setFinalizouCadastro(false);
//		usuarioAD.setEmail("desenv@si.ufrn.br");
//		usuarioAD.setPossuiVinculoIMD(true);
//		SolicitacaoCadastro sc = new SolicitacaoCadastro();
//		Mockito.when(ldapApiClient.criarUsuarioAD(usuarioAD)).thenReturn(usuarioAD);
//		UsuarioAD usuarioADSalvo = Assertions.assertDoesNotThrow(() -> usuarioADService.processarCadastro(usuarioAD));
//		Assertions.assertTrue(usuarioADSalvo.isFinalizouCadastro());
//		//Não vai gerar solicitação de status, pois o cadastro foi instantâneo
//		Assertions.assertNull(sc.getStatus());
//	}
	
	@Test
	@DisplayName("Processar cadastro usuarioAD: Atualizar cadastro")
	@Disabled
	void processarCadastroAtualizarCadastroTest() throws NegocioException {
		UsuarioAD usuarioAD = gerarusuarioAD(11);
		usuarioAD.setSenha("123456!Qq");
		usuarioAD.setEmail("desenv@si.ufrn.br");
		usuarioAD.setAtivo(false);
		usuarioAD.setAtualizarCadastro(true);
		usuarioAD.setFinalizouCadastro(false);
		SolicitacaoCadastro sc = new SolicitacaoCadastro();
		Mockito.when(solicitacaoCadastroService.findSolicitacaoAtualByUsuarioADLogin(Mockito.anyString())).thenReturn(sc);
		usuarioAD = solicitacaoCadastroService.processarCadastro(usuarioAD);
		Assertions.assertTrue(usuarioAD.isFinalizouCadastro());		
		Assertions.assertTrue(usuarioAD.isAtivo());		
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, sc.getStatus());		
	}
	
	
	@ParameterizedTest
	@DisplayName("Ao gerar um login, espera-se que o login seja gerado de acordo com as regras baseado no nome e cpf. Primeiro e segundo nome + 3 primeiros dígitos do CPF separados por ponto(.)")
	@CsvSource(value = {
		"Aline Maria Silva, 881.576.316-37, aline.maria.881",
		"Aline Maria Silva, 88157631637, aline.maria.881",
		"Fábio Gabão, 881.576.316-37, fabio.gabao.881",
		"Marcos das Neves Thomas, 881.576.316-37, marcos.neves.881",
		"Maüã Ñabäné, 881.576.316-37, maua.nabane.881",
		"D'art C-iel Sñáël, 881.576.316-37, dart.ciel.881",
	})
	void gerarLoginTest(String nome, String cpf, String expected) {
		UsuarioAD usuarioAD = gerarusuarioAD(11);
		usuarioAD.setNome(nome);
		usuarioAD.setCpf(cpf);
		String login = usuarioADService.gerarLogin(usuarioAD);
		Assertions.assertEquals(expected, login);
	}
}
