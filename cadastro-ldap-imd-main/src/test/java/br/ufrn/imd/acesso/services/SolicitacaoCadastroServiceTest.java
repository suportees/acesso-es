package br.ufrn.imd.acesso.services;

import java.io.IOException;
import java.util.Optional;

import br.ufrn.imd.acesso.utils.FileHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.repository.SolicitacaoCadastroRepository;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.repository.GenericRepository;

@ExtendWith(MockitoExtension.class)
class SolicitacaoCadastroServiceTest {
	@InjectMocks
	private SolicitacaoCadastroService solicitacaoCadastroService;
	
	@Mock
	private SolicitacaoCadastroRepository solicitacaoCadastroRepository;
	
	@Mock 
	private AcessoEmailService emailService;
	
	@Mock
	private UsuarioADService discenteService;
	
	@Mock
	private DadosConfiguracaoService dadosConfiguracaoService;

	@Mock
	private FileHelper fileHelper;
	
	@Mock
	private MultipartFile multipartFileIdentidade;

	@Mock
	private MultipartFile multipartFileComprovante;
	
	@Mock
	private GenericRepository repository;
	
	@Mock
	private LdapAPIClient ldapApiClient;
	
	private UsuarioAD discente;
	
	private SolicitacaoCadastro solicitacao;
	
	@BeforeEach
    public void setUp() {
    	MockitoAnnotations.openMocks(this);
    	initData();
    }
    
    private void initData() {
    	discente = new UsuarioAD();
    	discente.setId(1);
    	discente.setLogin("login");
    	discente.setTipoVinculo(new TipoVinculo());
    	discente.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.DISCENTE);
    	solicitacao = new SolicitacaoCadastro();
		solicitacao.setId(1);
		solicitacao.setUsuarioAD(discente);
    }
	
	@Test
	@DisplayName("Criar solicitação: caso base")
	@Disabled
	void criarSolicitacaoTest() throws NegocioException, IllegalStateException, IOException {
		String observacao = "bla";
		Mockito.when(discenteService.salvar(discente)).thenReturn(discente);
		SolicitacaoCadastro sc = solicitacaoCadastroService.criarSolicitacao(discente, observacao, multipartFileIdentidade, multipartFileComprovante);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, sc.getStatus());
		Assertions.assertEquals(1, sc.getUsuarioAD().getId());
		Assertions.assertEquals("bla", sc.getObservacao());
	}
	
	@Test
	@DisplayName("Criar solicitação já existente")
	void criarSolicitacaoJaExisteTest() throws NegocioException, IllegalStateException, IOException {
		solicitacao.setStatus(EnumStatusSolicitacao.SOLICITADO);
		Mockito.when(solicitacaoCadastroRepository.findSolicitacaoAtualByCpfOuEmail(discente.getCpf(), discente.getEmail())).thenReturn(solicitacao);
		String observacao = "bla";
		NegocioException ne = Assertions.assertThrows(NegocioException.class, () -> solicitacaoCadastroService.criarSolicitacao(discente, observacao, multipartFileIdentidade, multipartFileComprovante));
		Assertions.assertEquals(CodigoMensagem.SOLICITACAO_JA_EXISTE, ne.getMessage());
	}
	
	@Test
	@DisplayName("Criar solicitação como usuário externo, espera-se que seja criada")
	@Disabled
	void criarSolicitacaoUsuarioExternoTest() throws NegocioException, IllegalStateException, IOException {
		String observacao = "bla";
		Mockito.when(discenteService.salvar(discente)).thenReturn(discente);
		Mockito.when(multipartFileIdentidade.getSize()).thenReturn(1000l);
		Mockito.when(multipartFileComprovante.getSize()).thenReturn(1000l);
		Mockito.when(fileHelper.createFile(Mockito.any())).thenReturn("ef7f0307-a78c-4b50-83d4-7a8bda794d96");
		discente.setTipoVinculo(new TipoVinculo());
		discente.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.USUARIO_EXTERNO);
		SolicitacaoCadastro sc = solicitacaoCadastroService.criarSolicitacao(discente, observacao, multipartFileIdentidade, multipartFileComprovante);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, sc.getStatus());
		Assertions.assertEquals(1, sc.getUsuarioAD().getId());
		Assertions.assertEquals("bla", sc.getObservacao());
		Assertions.assertEquals("ef7f0307-a78c-4b50-83d4-7a8bda794d96", sc.getUuidArquivoIdentidade());
		Assertions.assertEquals("ef7f0307-a78c-4b50-83d4-7a8bda794d96", sc.getUuidArquivoComprovante());
		Assertions.assertEquals(EnumTipoUsuario.USUARIO_EXTERNO, sc.getUsuarioAD().getTipoVinculo().getTipoUsuario());
		Assertions.assertEquals(sc.getUsuarioAD().getCpf(), sc.getUsuarioAD().getMatricula());
	}

	@Test
	@DisplayName("Aceitar solicitação: caso base")
	@Disabled
	void aceitarSolicitacaoTest() throws NegocioException {
		solicitacao.getUsuarioAD().setTipoVinculo(new TipoVinculo());
		solicitacao.getUsuarioAD().getTipoVinculo().setTipoUsuario(EnumTipoUsuario.DISCENTE);
		DadosConfiguracao dc = new DadosConfiguracao();
		dc.setCaminho("caminho");
		Optional<SolicitacaoCadastro> opt = Optional.of(solicitacao);
    	Mockito.when(repository.findById(1)).thenReturn(opt);	
    	SolicitacaoCadastro sc= solicitacaoCadastroService.aceitarSolicitacao(1);
		Assertions.assertEquals(EnumStatusSolicitacao.AGUARDANDO, sc.getStatus());
	}
	
	@Test
	@DisplayName("Aceitar solicitação: servidor")
	@Disabled
	void aceitarSolicitacaoServidorTest() throws NegocioException {
		solicitacao.getUsuarioAD().setTipoVinculo(new TipoVinculo());
		solicitacao.getUsuarioAD().getTipoVinculo().setTipoUsuario(EnumTipoUsuario.SERVIDOR);
		
		Optional<SolicitacaoCadastro> opt = Optional.of(solicitacao);
    	Mockito.when(repository.findById(1)).thenReturn(opt);	
    	SolicitacaoCadastro sc= solicitacaoCadastroService.aceitarSolicitacao(1);
    	Assertions.assertEquals(EnumStatusSolicitacao.AGUARDANDO, sc.getStatus());
	}

	@Test
	@DisplayName("Rejeitar solicitação: caso base")
	@Disabled
	void rejeitarSolicitacaoTest() throws NegocioException {
		Optional<SolicitacaoCadastro> opt = Optional.of(solicitacao);
    	Mockito.when(repository.findById(1)).thenReturn(opt);	
    	SolicitacaoCadastro sc= solicitacaoCadastroService.rejeitarSolicitacao(1, "justificativa");
		Assertions.assertEquals(EnumStatusSolicitacao.REJEITADO, sc.getStatus());
		Assertions.assertEquals("justificativa", sc.getMotivoRejeicao());
	}
}
