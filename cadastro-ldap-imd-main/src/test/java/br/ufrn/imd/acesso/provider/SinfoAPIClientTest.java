package br.ufrn.imd.acesso.provider;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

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
import org.springframework.http.HttpEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.repository.TipoVinculoRepository;
import br.ufrn.imd.acesso.resources.GetCursosJson;
import br.ufrn.imd.acesso.resources.GetDiscentesJson;
import br.ufrn.imd.acesso.resources.GetPessoaJson;
import br.ufrn.imd.acesso.resources.GetServidoresJson;
import br.ufrn.imd.acesso.resources.GetUnidadesJson;
import br.ufrn.imd.acesso.resources.GetUsuarioInfoJson;
import br.ufrn.imd.acesso.resources.GetVinculosJson;
import br.ufrn.imd.acesso.services.CursoService;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.model.Usuario;

@ExtendWith(MockitoExtension.class)
class SinfoAPIClientTest {

	@InjectMocks
	private SinfoAPIClient sinfoAPIClient;

	final static String urlServico = "https://api.info.ufrn.br/";
	
	@Mock
	private CursoService cursoService;
	
	@Mock
	TipoVinculoRepository tipoVinculoRepository;
	
	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);
		ReflectionTestUtils.setField(sinfoAPIClient, "apenasDiscentesAtivos", true);
		ReflectionTestUtils.setField(sinfoAPIClient, "urlServico", urlServico);
		ReflectionTestUtils.setField(sinfoAPIClient, "clientId", "clientId");
		ReflectionTestUtils.setField(sinfoAPIClient, "clientSecret", "clientSecret");
		ReflectionTestUtils.setField(sinfoAPIClient, "xApiKey", "apiKey");
		ReflectionTestUtils.setField(sinfoAPIClient, "urlAutenticacao", "https://autenticacao.info.ufrn.br/");
		ReflectionTestUtils.setField(sinfoAPIClient, "urlSistema", "http://localhost:8080/acesso");
	}

	// ================================================================================
	// Testes para o método carregarPessoaDetalhes()
	// ================================================================================
	
	@Test
	@DisplayName("Ao chamar o método carregarServidorDetalhes, espera-se que os dados do servidor sejam carregados da API")
	void carregarPessoaDetalhesTest() {
		Usuario usuario = new Usuario();
		String cpf = "00000000001";
		usuario.getPessoa().setCpf(cpf);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(createJsonArray(GetPessoaJson.PESSOA)).when(spy)
				.chamarRequisicaoUrl(Mockito.contains("pessoa/v1/pessoas/"+cpf+"/detalhe"),  Mockito.eq("token"));
		Assertions.assertDoesNotThrow(() -> spy.carregarPessoaDetalhes(usuario));
		LocalDate ld = Instant.ofEpochMilli(usuario.getPessoa().getDataNascimento().getTime())
			      .atZone(ZoneId.systemDefault())
			      .toLocalDate();
		Assertions.assertEquals(10, ld.getDayOfMonth());
		Assertions.assertEquals(1995, ld.getYear());
		Assertions.assertEquals(7, ld.getMonthValue());
	}
	
	@Test
	@DisplayName("Ao chamar o método carregarServidorDetalhes, se a data de nascimento vier negativa da API, espera-se que o objeto esteja com a dataNascimento com o valor null")
	void carregarPessoaDetalhesDataNascNegativaTest() {
		Usuario usuario = new Usuario();
		String cpf = "00000000001";
		usuario.getPessoa().setCpf(cpf);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(createJsonArray(GetPessoaJson.PESSOA_DATANASC_INVALIDA)).when(spy)
				.chamarRequisicaoUrl(Mockito.contains("pessoa/v1/pessoas/"+cpf+"/detalhe"),  Mockito.eq("token"));
		Assertions.assertDoesNotThrow(() -> spy.carregarPessoaDetalhes(usuario));
		Assertions.assertNull(usuario.getPessoa().getDataNascimento());
	}
	
	@Test
	@DisplayName("Ao chamar o método carregarServidorDetalhes, se a data de nascimento for null, espera-se que o objeto esteja com a dataNascimento com o valor null")
	void carregarPessoaDetalhesDataNascNullTest() {
		Usuario usuario = new Usuario();
		String cpf = "00000000001";
		usuario.getPessoa().setCpf(cpf);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(createJsonArray(GetPessoaJson.PESSOA_DATANASC_NULL)).when(spy)
				.chamarRequisicaoUrl(Mockito.contains("pessoa/v1/pessoas/"+cpf+"/detalhe"),  Mockito.eq("token"));
		Assertions.assertDoesNotThrow(() -> spy.carregarPessoaDetalhes(usuario));
		Assertions.assertNull(usuario.getPessoa().getDataNascimento());
	}
	

	// ================================================================================
	// Testes para o método carregarServidorDetalhes()
	// ================================================================================
	
	@Test
	@DisplayName("Ao chamar o método carregarServidorDetalhes, espera-se que os dados do servidor sejam carregados da API")
	void carregarServidorDetalhesTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetServidoresJson.SERVIDOR_VINCULO_1)).when(spy)
				.chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class));
		UsuarioAD result = Assertions.assertDoesNotThrow(() -> spy.carregarServidorDetalhes("", "2022"));
		Assertions.assertTrue(true);
		Assertions.assertEquals("TECNICO DE TI", result.getCargo());
		Assertions.assertEquals("00000000001", result.getCpf());
		Assertions.assertEquals("desenv@si.ufrn.br", result.getEmail());
		Assertions.assertEquals("1001", result.getMatricula());
		Assertions.assertEquals(5756780, result.getIdApi());
		Assertions.assertTrue(result.isSituacaoMatriculaValida());
	}
	
	// ================================================================================
	// Testes para o método carregarVinculosServidor()
	// ================================================================================
	
	@Test
	@DisplayName("Ao chamar o método carregarVinculosServidor, dado que o usuário possui 4 vínculos, sendo 2 de servidor ativo, espera-se que esses dois vínculos sejam retornados")
	void carregarVinculosServidorTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetVinculosJson.VINCULO_SERVIDOR, GetVinculosJson.VINCULO_SERVIDOR_OUTRA_UNIDADE, GetVinculosJson.VINCULO_SERVIDOR_INATIVO, GetVinculosJson.VINCULO_DISCENTE))
				.when(spy).chamarRequisicaoUrl(Mockito.contains("vinculo/v0.1/vinculos"), Mockito.any(HttpEntity.class));
		
		Mockito.doReturn(createJsonArray(GetServidoresJson.SERVIDOR_VINCULO_1)).when(spy)
			.chamarRequisicaoUrl(Mockito.contains("pessoa/v1/servidores"), Mockito.any(HttpEntity.class));
		
		Mockito.doReturn(createJsonArray(GetUnidadesJson.HIERARQUIA_SEM_VINCULO)).when(spy)
			.chamarRequisicaoUrl(Mockito.contains("unidade/v1/unidades?id-usuario="+2022), Mockito.eq(""));
		
		TipoVinculo tipoVinculo = new TipoVinculo();
		tipoVinculo.setTipoUsuario(EnumTipoUsuario.SERVIDOR);
		Mockito.when(tipoVinculoRepository.getTipoServidor()).thenReturn(tipoVinculo);
		
		List<UsuarioAD> resultArray = Assertions.assertDoesNotThrow(() -> spy.carregarVinculosServidor("", 2022));
		Assertions.assertEquals(2, resultArray.size());
		UsuarioAD usuarioComVinculoIMD = resultArray.get(1);
		Assertions.assertEquals("TECNICO DE TI", usuarioComVinculoIMD.getCargo());
		Assertions.assertEquals("TECNICO DE TI (INSTITUTO METROPOLE DIGITAL)", usuarioComVinculoIMD.getDescricaoVinculo());
		Assertions.assertEquals("00000000001", usuarioComVinculoIMD.getCpf());
		Assertions.assertEquals("desenv@si.ufrn.br", usuarioComVinculoIMD.getEmail());
		Assertions.assertEquals("1001", usuarioComVinculoIMD.getMatricula());
		Assertions.assertEquals(EnumTipoUsuario.SERVIDOR, usuarioComVinculoIMD.getTipoVinculo().getTipoUsuario());
		Assertions.assertEquals(2022, usuarioComVinculoIMD.getIdApi());
		Assertions.assertTrue(usuarioComVinculoIMD.isSituacaoMatriculaValida());
		Assertions.assertTrue(usuarioComVinculoIMD.isPossuiVinculoIMD());
		
		UsuarioAD usuarioSemVinculoIMD = resultArray.get(0);
		Assertions.assertEquals("TECNICO DE TI", usuarioSemVinculoIMD.getCargo());
		Assertions.assertEquals("TECNICO DE TI (INSTITUTO DO CÉREBRO)", usuarioSemVinculoIMD.getDescricaoVinculo());
		Assertions.assertEquals("00000000001", usuarioSemVinculoIMD.getCpf());
		Assertions.assertEquals("desenv@si.ufrn.br", usuarioSemVinculoIMD.getEmail());
		Assertions.assertEquals("1001", usuarioSemVinculoIMD.getMatricula());
		Assertions.assertEquals(EnumTipoUsuario.SERVIDOR, usuarioComVinculoIMD.getTipoVinculo().getTipoUsuario());
		Assertions.assertEquals(2022, usuarioSemVinculoIMD.getIdApi());
		Assertions.assertTrue(usuarioSemVinculoIMD.isSituacaoMatriculaValida());
		//O vínculo que é de outro setor(Ice) é esperado que seja dado como não possui vínculo
		Assertions.assertFalse(usuarioSemVinculoIMD.isPossuiVinculoIMD());
	}
	
	// ================================================================================
	// Testes para o método carregarVinculosDiscente()
	// ================================================================================
	
	@Test
	@DisplayName("Ao chamar o método carregarVinculosDiscente, dado que há 2 vínculos, espera-se que eles sejam corretamente retornardos")
	void carregarVinculosDiscenteTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetDiscentesJson.DISCENTE, GetDiscentesJson.DISCENTE_VINCULO_2, GetDiscentesJson.DISCENTE_VINCULO_INATIVO))
			.when(spy).chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class));
		Mockito.when(cursoService.findAllIds()).thenReturn(Arrays.asList(2)); //Curso de Engenharia de Software
		
		TipoVinculo t = new TipoVinculo();
		t.setTipoUsuario(EnumTipoUsuario.DISCENTE);
		Mockito.when(tipoVinculoRepository.getTipoDiscente()).thenReturn(t);
		List<UsuarioAD> vinculosDiscente = spy.carregarVinculosDiscente("", 2022l);
		Assertions.assertEquals(2, vinculosDiscente.size());
				
		//Discente de curso do IMD
		UsuarioAD usuarioVinculoIMD = vinculosDiscente.get(0);
		Assertions.assertEquals("Discente Teste", usuarioVinculoIMD.getNome());
		Assertions.assertEquals("ENGENHARIA DE SOFTWARE", usuarioVinculoIMD.getCurso());
		Assertions.assertEquals("00000000001", usuarioVinculoIMD.getCpf());
		Assertions.assertEquals("desenv@si.ufrn.br", usuarioVinculoIMD.getEmail());
		Assertions.assertEquals("20090100102", usuarioVinculoIMD.getMatricula());
		Assertions.assertEquals("G", usuarioVinculoIMD.getNivel());
		Assertions.assertEquals(EnumTipoUsuario.DISCENTE, usuarioVinculoIMD.getTipoVinculo().getTipoUsuario());
		Assertions.assertTrue(usuarioVinculoIMD.isSituacaoMatriculaValida());
		//Curso com vínculo com IMD(id = 2)
		Assertions.assertTrue(usuarioVinculoIMD.isPossuiVinculoIMD());
		
		//Discente de curso fora do IMD
		UsuarioAD usuarioAD = vinculosDiscente.get(1);
		Assertions.assertEquals("Discente Teste", usuarioAD.getNome());
		Assertions.assertEquals("CIENCIAS BIOLOGICAS", usuarioAD.getCurso());
		Assertions.assertEquals("00000000001", usuarioAD.getCpf());
		Assertions.assertEquals("desenv@si.ufrn.br", usuarioAD.getEmail());
		Assertions.assertEquals("20090100101", usuarioAD.getMatricula());
		Assertions.assertEquals("G", usuarioAD.getNivel());
		Assertions.assertEquals(EnumTipoUsuario.DISCENTE, usuarioAD.getTipoVinculo().getTipoUsuario());
		Assertions.assertTrue(usuarioAD.isSituacaoMatriculaValida());
		//Curso sem vínculo com IMD(id = 1)
		Assertions.assertFalse(usuarioAD.isPossuiVinculoIMD());
	}
	
	// ================================================================================
	// Testes para o método carregarVinculosUsuarioAD()
	// ================================================================================
	
	@Test
	@DisplayName("Ao chamar o método carregarVinculosDiscente, dado que há 2 vínculos, um sendo de discente e outro de servidor, dado que o vínculo especificado foi o de servidor, espera-se que apenas esse seja retornado")
	void carregarVinculosUsuarioADTest() throws NegocioException {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn("token").when(spy).getTokenForte(Mockito.any(), Mockito.any());
		Mockito.doReturn(new HttpEntity<>("seu_conteudo")).when(spy).criarRequestEntity("token");
		Mockito.doReturn(GetUsuarioInfoJson.USUARIO)
			.when(spy).chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class), Mockito.any(RestTemplate.class));
				
		Mockito.doReturn(createJsonArray(GetVinculosJson.VINCULO_SERVIDOR)).when(spy).chamarRequisicaoUrl(Mockito.contains("vinculo/v0.1/vinculos?ativo=true&id-usuario=323938"), Mockito.any(HttpEntity.class));
		Mockito.doReturn(createJsonArray(GetServidoresJson.SERVIDOR_VINCULO_USUARIO_INFO)).when(spy).chamarRequisicaoUrl(Mockito.contains("pessoa/v1/servidores"), Mockito.any(HttpEntity.class));
		
		//Mockito.doReturn(createJsonArray(GetDiscentesJson.DISCENTE_USUARIO_INFO)).when(spy).chamarRequisicaoUrl(Mockito.contains("discente/v0.1/discentes?id-institucional=123"), Mockito.any(HttpEntity.class));

		TipoVinculo tipoServidor = new TipoVinculo();
		tipoServidor.setTipoUsuario(EnumTipoUsuario.SERVIDOR);
		Mockito.when(tipoVinculoRepository.findById(1)).thenReturn(Optional.of(tipoServidor));

		Mockito.when(tipoVinculoRepository.getTipoServidor()).thenReturn(tipoServidor);
		
		TipoVinculo tipoDiscente = new TipoVinculo();
		tipoDiscente.setTipoUsuario(EnumTipoUsuario.DISCENTE);
		//Mockito.when(tipoVinculoRepository.getTipoDiscente()).thenReturn(tipoDiscente);
		
		List<UsuarioAD> vinculos = Assertions.assertDoesNotThrow(() -> spy.carregarVinculosUsuarioAD("codigo", "00679807418", 1));
		Assertions.assertEquals(1, vinculos.size());
		
		UsuarioAD usuarioComVinculoIMD = vinculos.get(0);
		Assertions.assertEquals("Usuario Info", usuarioComVinculoIMD.getNome());
		Assertions.assertEquals("TECNICO DE TI", usuarioComVinculoIMD.getCargo());
		Assertions.assertEquals("TECNICO DE TI (INSTITUTO METROPOLE DIGITAL)", usuarioComVinculoIMD.getDescricaoVinculo());
		Assertions.assertEquals("00679807418", usuarioComVinculoIMD.getCpf());
		Assertions.assertEquals("desenv@si.ufrn.br", usuarioComVinculoIMD.getEmail());
		Assertions.assertEquals("1001", usuarioComVinculoIMD.getMatricula());
		Assertions.assertEquals(323938, usuarioComVinculoIMD.getIdApi());
		Assertions.assertEquals(EnumTipoUsuario.SERVIDOR, usuarioComVinculoIMD.getTipoVinculo().getTipoUsuario());
		Assertions.assertTrue(usuarioComVinculoIMD.isSituacaoMatriculaValida());
		Assertions.assertTrue(usuarioComVinculoIMD.isPossuiVinculoIMD());

	}

	// ================================================================================
	// Testes para o método verificarPossuiVinculoDiscente()
	// ================================================================================

	@Test
	@SuppressWarnings("unchecked")
	@DisplayName("Dado que a matrícula do discente corresponde com o da API e ainda está com o vínculo ativo, espera-se um true duplo")
	void verificarPossuiVinculoDiscenteVinculoCorrespondenteTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetDiscentesJson.DISCENTE)).when(spy).chamarRequisicaoUrl(Mockito.anyString(),
				Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarDiscente(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoDiscente("", usuarioAD));
		boolean[] expected = { true, true };
		Assertions.assertArrayEquals(expected, result);
	}
	
	@Test
	@SuppressWarnings("unchecked")
	@DisplayName("Dado que a matrícula do discente possui uma matrícula com valor null no meio, espera-se que lide corretamente com o erro")
	void verificarPossuiVinculoDiscenteMatriculaNullTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetDiscentesJson.DISCENTE_VINCULO_MATRICULA_NULL, GetDiscentesJson.DISCENTE)).when(spy).chamarRequisicaoUrl(Mockito.anyString(),
				Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarDiscente(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoDiscente("", usuarioAD));
		boolean[] expected = { true, true};
		Assertions.assertArrayEquals(expected, result);
	}

	@Test
	@SuppressWarnings("unchecked")
	@DisplayName("Dado que a matrícula do discente não corresponde com o da API e ainda está com o vínculo ativo, espera-se que apenas o primeiro seja true")
	void verificarPossuiVinculoDiscenteVinculoNaoCorrespondenteTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetDiscentesJson.DISCENTE_VINCULO_2)).when(spy)
				.chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarDiscente(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoDiscente("", usuarioAD));
		boolean[] expected = { true, false };
		Assertions.assertArrayEquals(expected, result);
	}

	@Test
	@SuppressWarnings("unchecked")
	@DisplayName("Dado que a matrícula do discente corresponde com o da API, mas o vínculo encontrado é inativo, espera-se um false duplo")
	void verificarPossuiVinculoDiscenteVinculoInativoTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetDiscentesJson.DISCENTE_VINCULO_INATIVO)).when(spy)
				.chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarDiscente(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoDiscente("", usuarioAD));
		boolean[] expected = { false, false };
		Assertions.assertArrayEquals(expected, result);
	}

	@Test
	@SuppressWarnings("unchecked")
	@DisplayName("Dado que dois vínculos retornados na API, o DISCENTE_VINCULO_2 deve ser considerado e espera-se um resultado similar ao verificarPossuiVinculoDiscenteVinculoNaoCorrespondenteTest")
	void verificarPossuiVinculoDiscenteMultiplosVinculosNaoCorrespondenteTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(
				createJsonArray(GetDiscentesJson.DISCENTE_VINCULO_2, GetDiscentesJson.DISCENTE_VINCULO_INATIVO))
				.when(spy).chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarDiscente(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoDiscente("", usuarioAD));
		boolean[] expected = { true, false };
		Assertions.assertArrayEquals(expected, result);
	}

	@Test
	@SuppressWarnings("unchecked")
	@DisplayName("Dado que dois vínculos retornados na API, o DISCENTE_VINCULO_2 deve ser considerado e espera-se um resultado similar ao verificarPossuiVinculoDiscenteVinculoCorrespondenteTest")
	void verificarPossuiVinculoDiscenteMultiplosVinculosAtivoTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetDiscentesJson.DISCENTE, GetDiscentesJson.DISCENTE_VINCULO_2,
				GetDiscentesJson.DISCENTE_VINCULO_INATIVO)).when(spy)
				.chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarDiscente(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoDiscente("", usuarioAD));
		boolean[] expected = { true, true };
		Assertions.assertArrayEquals(expected, result);
	}

	// ================================================================================
	// Testes para o método verificarPossuiVinculoServidor()
	// ================================================================================

	@Test
	@DisplayName("Dado que o cpf do servidor corresponde com o da API e ainda está com o vínculo ativo, espera-se um true duplo")
	void verificarPossuiVinculoServidorVinculoCorrespondenteTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetServidoresJson.SERVIDOR_VINCULO_1)).when(spy)
			.chamarRequisicaoUrl(Mockito.contains("usuario/v0.1/usuarios?ativo=true&login=login1"), Mockito.any(HttpEntity.class));
		Mockito.doReturn(createJsonArray(GetServidoresJson.SERVIDOR_VINCULO_1)).when(spy)
			.chamarRequisicaoUrl(Mockito.contains("pessoa/v1/servidores?ativo=true&id-institucional=2022"), Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarServidor(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoServidor("", usuarioAD));
		boolean[] expected = { true, true };
		Assertions.assertArrayEquals(expected, result);
	}

	@Test
	@DisplayName("Dado que o cpf do servidor corresponde com o da API mas possui um vínculo que não corresponde, espera-se que apenas o primeiro seja true")
	void verificarPossuiVinculoServidorVinculoDiferenteTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetServidoresJson.SERVIDOR_VINCULO_2)).when(spy)
			.chamarRequisicaoUrl(Mockito.contains("usuario/v0.1/usuarios?ativo=true&login=login1"), Mockito.any(HttpEntity.class));
		Mockito.doReturn(createJsonArray(GetServidoresJson.SERVIDOR_VINCULO_2)).when(spy)
			.chamarRequisicaoUrl(Mockito.contains("pessoa/v1/servidores?ativo=true&id-institucional=2022"), Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarServidor(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoServidor("", usuarioAD));
		boolean[] expected = { true, false };
		Assertions.assertArrayEquals(expected, result);
	}

	@Test
	@DisplayName("Dado que o cpf do servidor corresponde com o da API mas não tem vínculo ativo, espera-se um false duplo")
	void verificarPossuiVinculoServidorSemVinculoAtivoTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray("")).when(spy).chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class));
		UsuarioAD usuarioAD = gerarServidor(1);
		boolean[] result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoServidor("", usuarioAD));
		boolean[] expected = { false, false };
		Assertions.assertArrayEquals(expected, result);
	}
	
	@Test
	@DisplayName("Dado que o servidor possua vínculo, espera-se que retorne true")
	void verificarPossuiVinculoServidorTest() {
		Usuario usuario = new Usuario();
		usuario.getPessoa().setCpf("00000000001");
		usuario.setLogin("login1");
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(createJsonArray(GetServidoresJson.SERVIDOR_VINCULO_1)).when(spy)
				.chamarRequisicaoUrl(Mockito.anyString(), Mockito.any(HttpEntity.class));
		
		boolean result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoServidor(usuario));

		Assertions.assertTrue(result);
	}

	// ================================================================================
	// Testes para o método verificarPossuiVinculoSigaa()
	// ================================================================================
	
	@Test
	@DisplayName("Dado que o usuário contenha um vínculo do sigaa, espera-se que retorne true")
	void verificarPossuiVinculoSigaaTest() {
		UsuarioAD usuarioAD = gerarServidor(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetVinculosJson.VINCULO_DISCENTE)).when(spy)
			.chamarRequisicaoUrl(Mockito.contains("usuario/v0.1/usuarios?ativo=true&cpf-cnpj=000.000.000-01"), Mockito.any(HttpEntity.class));

		Mockito.doReturn(createJsonArray(GetVinculosJson.VINCULO_DISCENTE)).when(spy)
		.chamarRequisicaoUrl(Mockito.contains("vinculo/v0.1/vinculos?ativo=true&id-institucional=1"), Mockito.any(HttpEntity.class));

		boolean result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoSigaa("", usuarioAD));
		Assertions.assertTrue(result);
	}
	
	@Test
	@DisplayName("Dado que o usuário contenha um vínculo do sigaa, mas esse vínculo não esteja ativo, espera-se que o retorno seja false")
	void verificarPossuiVinculoSigaaInativoTest() {
		UsuarioAD usuarioAD = gerarServidor(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetVinculosJson.VINCULO_DISCENTE)).when(spy)
		.chamarRequisicaoUrl(Mockito.contains("usuario/v0.1/usuarios?ativo=true&cpf-cnpj=000.000.000-01"), Mockito.any(HttpEntity.class));
		
		Mockito.doReturn(createJsonArray()).when(spy)
		.chamarRequisicaoUrl(Mockito.contains("vinculo/v0.1/vinculos?ativo=true&id-institucional=1"), Mockito.any(HttpEntity.class));
		
		boolean result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoSigaa("", usuarioAD));
		Assertions.assertFalse(result);
	}
	
	@Test
	@DisplayName("Dado que o usuário não contenha um vínculo do sigaa, espera-se que retorne true")
	void verificarPossuiVinculoSigaaNaoPossuiVinculoTest() {
		UsuarioAD usuarioAD = gerarServidor(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray()).when(spy)
			.chamarRequisicaoUrl(Mockito.contains("usuario/v0.1/usuarios?ativo=true&cpf-cnpj=000.000.000-01"), Mockito.any(HttpEntity.class));

		boolean result = Assertions.assertDoesNotThrow(() -> spy.verificarPossuiVinculoSigaa("", usuarioAD));
		Assertions.assertFalse(result);
	}
	
	// ================================================================================
	// Testes para o método verificarPossuiMesmoVinculo()
	// ================================================================================

	@Test
	@DisplayName("Dado que usuarioAD possua vinculo de discente igual ao retornado na API, não é esperado exceção")
	void verificarPossuiMesmoVinculoPossuiVinculoDiscenteTest() {
		UsuarioAD discente = gerarDiscente(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		boolean[] response = { true, true };
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(response).when(spy).verificarPossuiVinculoDiscente(Mockito.any(), Mockito.any());
		Assertions.assertDoesNotThrow(() -> spy.verificarPossuiMesmoVinculo(discente));
	}

	@Test
	@DisplayName("Dado que usuarioAD possua vinculo de discente igual ao retornado na API, não é esperado exceção")
	void verificarPossuiMesmoVinculoPossuiVinculoDiscenteDiferenteTest() {
		UsuarioAD discente = gerarDiscente(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		boolean[] response = { true, false };
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(response).when(spy).verificarPossuiVinculoDiscente(Mockito.any(), Mockito.any());
		NegocioException ne = Assertions.assertThrows(NegocioException.class,
				() -> spy.verificarPossuiMesmoVinculo(discente));
		Assertions.assertEquals(CodigoMensagem.NAO_POSSUI_MESMO_VINCULO, ne.getMessage());
	}

	@Test
	@DisplayName("Dado que usuarioAD não possua vinculo de discente, é esperado exceção")
	void verificarPossuiMesmoVinculoNaoPossuiVinculoTest() {
		UsuarioAD discente = gerarDiscente(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		boolean[] response = { false, false };
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(response).when(spy).verificarPossuiVinculoDiscente(Mockito.any(), Mockito.any());
		NegocioException ne = Assertions.assertThrows(NegocioException.class,
				() -> spy.verificarPossuiMesmoVinculo(discente));
		Assertions.assertEquals(CodigoMensagem.NAO_POSSUI_VINCULO, ne.getMessage());
	}

	@Test
	@DisplayName("Dado que usuarioAD possua vinculo de discente igual ao retornado na API, não é esperado exceção")
	void verificarPossuiMesmoVinculoPossuiVinculoServidorTest() {
		UsuarioAD discente = gerarServidor(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		boolean[] response = { true, true };
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(response).when(spy).verificarPossuiVinculoServidor(Mockito.any(), Mockito.any());
		Assertions.assertDoesNotThrow(() -> spy.verificarPossuiMesmoVinculo(discente));
	}

	@Test
	@DisplayName("Dado que usuarioAD possua vinculo de discente igual ao retornado na API, não é esperado exceção")
	void verificarPossuiMesmoVinculoPossuiVinculoServidorDiferenteTest() {
		UsuarioAD discente = gerarServidor(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		boolean[] response = { true, false };
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(response).when(spy).verificarPossuiVinculoServidor(Mockito.any(), Mockito.any());
		NegocioException ne = Assertions.assertThrows(NegocioException.class,
				() -> spy.verificarPossuiMesmoVinculo(discente));
		Assertions.assertEquals(CodigoMensagem.NAO_POSSUI_MESMO_VINCULO, ne.getMessage());
	}

	@Test
	@DisplayName("Dado que usuarioAD não possua vinculo de discente, é esperado exceção")
	void verificarPossuiMesmoVinculoNaoPossuiVinculoServidorTest() {
		UsuarioAD discente = gerarServidor(1);
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		boolean[] response = { false, false };
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(response).when(spy).verificarPossuiVinculoServidor(Mockito.any(), Mockito.any());
		NegocioException ne = Assertions.assertThrows(NegocioException.class,
				() -> spy.verificarPossuiMesmoVinculo(discente));
		Assertions.assertEquals(CodigoMensagem.NAO_POSSUI_VINCULO, ne.getMessage());
	}

	// ================================================================================
	// Testes para o método carregarUsuarioAPI()
	// ================================================================================

	@Test
	@DisplayName("Assegura o correto carregamento dos dados, incluindo o CPF que precisa completar com zeros")
	void carregarUsuarioAPITest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn("token").when(spy).getTokenForte(Mockito.any(), Mockito.any());
		Mockito.doNothing().when(spy).carregarPessoaDetalhes(Mockito.any());
		Mockito.doReturn(GetUsuarioInfoJson.USUARIO).when(spy).chamarRequisicaoUrl(Mockito.anyString(), Mockito.anyString());
		Usuario usuario = Assertions.assertDoesNotThrow(() -> spy.carregarUsuarioAPI("codigo"));
		Assertions.assertEquals("https://sigaa.ufrn.br/sigaa/verProducao?idProducao=1&key=key", usuario.getUrlFotoAPI());
		Assertions.assertEquals("00679807418", usuario.getPessoa().getCpf());
		Assertions.assertEquals("login1", usuario.getLogin());
		Assertions.assertEquals("Usuario Info", usuario.getPessoa().getNome());
		Assertions.assertEquals("desenv@si.ufrn.br", usuario.getPessoa().getEmail());
		Assertions.assertEquals("login1", usuario.getLogin());
	}
	
	// ================================================================================
	// Testes para o método carregarCursosAPI()
	// ================================================================================

	@Test
	@DisplayName("Assegura o correto carregamento dos dados, incluindo o CPF que precisa completar com zeros")
	void carregarCursosAPITest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(GetCursosJson.CURSOS_IMD).when(spy).chamarRequisicaoUrl(Mockito.startsWith(urlServico+"curso/v1/cursos?id-unidade="+SinfoAPIClient.UNIDADE_IMD), Mockito.any(), Mockito.any());
		Mockito.doReturn(GetCursosJson.CURSOS_CCET).when(spy).chamarRequisicaoUrl(Mockito.startsWith(urlServico+"curso/v1/cursos?id-unidade="+SinfoAPIClient.UNIDADE_CCET), Mockito.any(), Mockito.any());
		List<Curso> cursos = Assertions.assertDoesNotThrow(() -> spy.carregarCursosAPI());
		Assertions.assertEquals(10, cursos.size());
		

		Curso curso = cursos.get(0);
		Assertions.assertEquals(92127264, curso.getIdSinfo());
		Assertions.assertEquals("TECNOLOGIA DA INFORMAÇÃO", curso.getNome());
		
	    curso = cursos.get(4);
		Assertions.assertEquals(115769184, curso.getIdSinfo());
		Assertions.assertEquals("ESPECIALIZAÇÃO EM DESENVOLVIMENTO DE APLICAÇÕES PARA DISPOSITIVOS MÓVEIS", curso.getNome());
		
		curso = cursos.get(5);
		Assertions.assertEquals(2000007, curso.getIdSinfo());
		Assertions.assertEquals("CIENCIAS", curso.getNome());
		
		curso = cursos.get(9);
		Assertions.assertEquals(2000045, curso.getIdSinfo());
		Assertions.assertEquals("GEOLOGIA", curso.getNome());
	}
	
	@Test
	@DisplayName("Assegura o correto carregamento dos dados, incluindo o CPF que precisa completar com zeros")
	void carregarCursosAPISemCursosCCETTest() {
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn("token").when(spy).getTokenFraco();
		Mockito.doReturn(GetCursosJson.CURSOS_IMD).when(spy).chamarRequisicaoUrl(Mockito.startsWith(urlServico+"curso/v1/cursos?id-unidade="+SinfoAPIClient.UNIDADE_IMD), Mockito.any(), Mockito.any());
		Mockito.doReturn("[]").when(spy).chamarRequisicaoUrl(Mockito.startsWith(urlServico+"curso/v1/cursos?id-unidade="+SinfoAPIClient.UNIDADE_CCET), Mockito.any(), Mockito.any());
		List<Curso> cursos = Assertions.assertDoesNotThrow(() -> spy.carregarCursosAPI());
		Assertions.assertEquals(5, cursos.size());
	}
	
	// ================================================================================
	// Testes para possuiVinculoUnidadeIMD
	// ================================================================================
	
	@Test
	@DisplayName("Dado que o usuário em questão tenha IMD na hiearquia organizacional, espera-se que retorne true")
	void possuiVinculoUnidadeIMDTest() {
		Integer idUsuario = 2022;
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetUnidadesJson.HIERARQUIA_UNIDADE_IMD)).when(spy).chamarRequisicaoUrl(Mockito.contains("unidade/v1/unidades?id-usuario="+idUsuario), Mockito.eq(""));
		boolean possuiVinculoUnidade = Assertions.assertDoesNotThrow(() -> spy.possuiVinculoUnidadeIMD("", idUsuario));
		Assertions.assertTrue(possuiVinculoUnidade);
	}
	
	@Test
	@DisplayName("Dado que o usuário em questão tenha IMD na hiearquia organizacional como único nó, espera-se que retorne true")
	void possuiVinculoUnidadeApenasNoIMDTest() {
		Integer idUsuario = 2022;
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetUnidadesJson.HIERARQUIA_UNIDADE_APENAS_IMD)).when(spy).chamarRequisicaoUrl(Mockito.contains("unidade/v1/unidades?id-usuario="+idUsuario), Mockito.eq(""));
		boolean possuiVinculoUnidade = Assertions.assertDoesNotThrow(() -> spy.possuiVinculoUnidadeIMD("", idUsuario));
		Assertions.assertTrue(possuiVinculoUnidade);
	}
	
	@Test
	@DisplayName("Dado que o usuário em questão tenha DIMAP na hiearquia organizacional, espera-se que retorne true")
	void possuiVinculoUnidadeDimapTest() {
		Integer idUsuario = 2022;
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetUnidadesJson.HIERARQUIA_UNIDADE_DIMAP)).when(spy).chamarRequisicaoUrl(Mockito.contains("unidade/v1/unidades?id-usuario="+idUsuario), Mockito.eq(""));
		boolean possuiVinculoUnidade = Assertions.assertDoesNotThrow(() -> spy.possuiVinculoUnidadeIMD("", idUsuario));
		Assertions.assertTrue(possuiVinculoUnidade);
	}
	
	@Test
	@DisplayName("Dado que o usuário em questão tenha CCET e IMD como vínculos na hiearquia organizacional, espera-se que retorne true")
	void possuiVinculosIMDCCETTest() {
		Integer idUsuario = 2022;
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetUnidadesJson.HIERARQUIA_UNIDADE_CCET, GetUnidadesJson.HIERARQUIA_UNIDADE_IMD)).when(spy).chamarRequisicaoUrl(Mockito.contains("unidade/v1/unidades?id-usuario="+idUsuario), Mockito.eq(""));
		boolean possuiVinculoUnidade = Assertions.assertDoesNotThrow(() -> spy.possuiVinculoUnidadeIMD("", idUsuario));
		Assertions.assertTrue(possuiVinculoUnidade);
	}
	
	
	@Test
	@DisplayName("Dado que o usuário em questão tenha apenas CCET na hiearquia organizacional, espera-se que retorne false")
	void possuiVinculoApenasUnidadeCCETTest() {
		Integer idUsuario = 2022;
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetUnidadesJson.HIERARQUIA_UNIDADE_CCET)).when(spy).chamarRequisicaoUrl(Mockito.contains("unidade/v1/unidades?id-usuario="+idUsuario), Mockito.eq(""));
		boolean possuiVinculoUnidade = Assertions.assertDoesNotThrow(() -> spy.possuiVinculoUnidadeIMD("", idUsuario));
		Assertions.assertFalse(possuiVinculoUnidade);
	}
	
	@Test
	@DisplayName("Dado que o usuário não nenhuma das unidades esperadas na hiearquia organizacional, espera-se que retorne false")
	void possuiVinculoUnidadeIMDNaoPossuiTest() {
		Integer idUsuario = 2022;
		SinfoAPIClient spy = Mockito.spy(sinfoAPIClient);
		Mockito.doReturn(createJsonArray(GetUnidadesJson.HIERARQUIA_SEM_VINCULO)).when(spy).chamarRequisicaoUrl(Mockito.contains("unidade/v1/unidades?id-usuario="+idUsuario), Mockito.eq(""));
		boolean possuiVinculoUnidade = Assertions.assertDoesNotThrow(() -> spy.possuiVinculoUnidadeIMD("", idUsuario));
		Assertions.assertFalse(possuiVinculoUnidade);
	}
	
	// ================================================================================
	// Métodos auxiliares
	// ================================================================================

	private String createJsonArray(String... elements) {
		StringBuilder sb = new StringBuilder();
		sb.append("[");
		for (int i = 0; i < elements.length; i++) {
			sb.append(elements[i]);
			if (i < elements.length - 1) {
				sb.append(",");
			}
		}
		sb.append("]");
		return sb.toString();
	}
	
	public UsuarioAD gerarDiscente(int id) {
		UsuarioAD d = new UsuarioAD();
		d.setCpf("000.000.000-0" + id);
		d.setId(id);
		d.setIdCurso(id);
		d.setIdApi(id);
		d.setLogin("login" + id);
		d.setNome("Discente Teste " + id);
		d.setMatricula("2009010010" + id);
		d.setEmail("mail" + id + "@mail.com");
		d.setTipoVinculo(new TipoVinculo());
		d.getTipoVinculo().setTipoUsuario(EnumTipoUsuario.DISCENTE);
		SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd");
		try {
			d.setDataExpiraCadastro(sd.parse("2021-12-30"));
		} catch (ParseException e) {

		}
		return d;
	}

	public UsuarioAD gerarServidor(int id) {
		UsuarioAD d = new UsuarioAD();
		d.setCpf("000.000.000-0" + id);
		d.setId(id);
		d.setLogin("login" + id);
		d.setNome("Discente Teste " + id);
		d.setMatricula("100100" + id);
		return d;
	}
}