package br.ufrn.imd.acesso.provider;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.repository.CursoRepository;
import br.ufrn.imd.acesso.repository.TipoVinculoRepository;
import br.ufrn.imd.acesso.services.CursoService;
import br.ufrn.imd.acesso.utils.UsuarioADUtils;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.model.Pessoa;
import br.ufrn.imd.imdevframe.model.Usuario;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Define os métodos de acesso para a API da Sinfo
 * 
 * @author Augusto
 *
 */
@Component
@PropertySource("classpath:global.properties")
public class SinfoAPIClient {

	private static final String MATRICULA = "matricula";

	private static final String ID_LOTACAO = "id-lotacao";

	private static final String LOTACAO = "lotacao";

	private static final String ID_INSTITUCIONAL = "id-institucional";

	private static final String TIPO_VINCULO = "tipo-vinculo";

	private static final String ID_SITUACAO_DISCENTE = "id-situacao-discente";

	private static final String NOME_DISCENTE = "nome-discente";

	private static final String ID_USUARIO = "id-usuario";

	private static final String CPF = "cpf";

	private static final String SIAPE = "siape";

	private static final String HIERARQUIA_ORGANIZACIONAL = "hierarquia-organizacional";

	private static final String ACCESS_TOKEN = "access_token";

	private static final String LOGIN = "login";

	private static final String CARGO = "cargo";

	private static final String SIGLA_NIVEL = "sigla-nivel";

	private static final String NOME_CURSO = "nome-curso";

	private static final String EMAIL = "email";

	private static final String DATA_NASCIMENTO = "data-nascimento";

	private static final String CPF_CNPJ = "cpf-cnpj";

	private static final String URL_FOTO = "url-foto";

	private static final String NOME_PESSOA = "nome-pessoa";

	private static final String ID_SERVIDOR = "id-servidor";

	private static final String ID_CURSO = "id-curso";

	private static final String X_API_KEY = "x-api-key";

	private static final String AUTHORIZATION = "Authorization";

	private static final Integer SITUACAO_ATIVO = 1;

	private static final Integer SITUACAO_CADASTRADO = 2;

	private static final Integer SITUACAO_CONCLUIDO = 3;

	private static final Integer SITUACAO_CANCELADO = 6;

	private static final Integer SITUACAO_ATIVO_FORMADO = 8;

	private static final Integer SITUACAO_FORMADO = 9;

	private static final Integer SITUACAO_PRE_CADASTRADO = 15;

	@Value("${clientId}")
	private String clientId;

	@Value("${clientSecret}")
	private String clientSecret;

	@Value("${urlServico}")
	private String urlServico;

	@Value("${urlAutenticacao}")
	private String urlAutenticacao;

	@Value("${urlSistema}")
	private String urlSistema;

	@Value("${xApiKey}")
	private String xApiKey;

	@Value("${apenasDiscentesAtivos}")
	private boolean apenasDiscentesAtivos;

	@Value("${urlProcessarLogin}")
	private String urlProcessarLogin;

	@Value("${urlCadastroAdminApi}")
	private String urlCadastroAdminApi;

	@Autowired
	private CursoService cursoService;

	@Autowired
	private TipoVinculoRepository tipoVinculoRepository;

	static final int UNIDADE_IMD = 6069;

	static final int UNIDADE_DIMAP = 125;

	static final int UNIDADE_CCET = 439;

	String getTokenFraco() throws JSONException {
		String accessToken = null;
		RestTemplate restTemplate = new RestTemplate();
		String url = urlAutenticacao + "authz-server/oauth/token?client_id=" + clientId + "&client_secret="
				+ clientSecret + "&redirect_uri=" + urlSistema + "/processar-login&grant_type=client_credentials";
		ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.POST, null, String.class);
		if (responseEntity.getStatusCode() == HttpStatus.OK) {
			JSONObject jsonObject = new JSONObject(responseEntity.getBody());
			accessToken = (String) jsonObject.get(ACCESS_TOKEN);
		}
		return accessToken;
	}

	String getTokenForte(String codigo, String redirect) throws JSONException {
		String accessToken = null;
		RestTemplate restTemplate = new RestTemplate();

		UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(urlAutenticacao + "authz-server/oauth/token")
				.queryParam("client_id", clientId).queryParam("client_secret", clientSecret)
				.queryParam("grant_type", "authorization_code").queryParam("code", codigo)
				.queryParam("redirect_uri", redirect);

		ResponseEntity<String> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.POST, null,
				String.class);
		if (responseEntity.getStatusCode() == HttpStatus.OK) {
			JSONObject jsonObject = new JSONObject(responseEntity.getBody());
			accessToken = (String) jsonObject.get(ACCESS_TOKEN);
		}
		return accessToken;
	}
	
	@Autowired
	private CursoRepository cursoRepository;

	/**
	 * Lista os cursos da API da sinfo, conflitando com os dados do banco para marcar os cursos que estão de fato sendo usados no sistema
	 */
	public List<Curso> listarSincronizado() {
		List<Curso> cursosSinfo = null;
		try {
			cursosSinfo = carregarCursosAPI();
			List<Curso> cursosBanco = cursoRepository.findAll();
			for (Curso cs : cursosSinfo) {
				for (Curso cb : cursosBanco) {
					if (cs.getIdSinfo().equals(cb.getIdSinfo())) {
						cs.setSelecionado(true);
						cs.setId(cb.getId());
						cs.setCaminho(cb.getCaminho());
					}
				}
			}
		} catch (JSONException e) {
			Logger.getLogger(CursoService.class.getName()).log(Level.WARNING, e.getMessage());
		}
		return cursosSinfo;
	}

	/**
	 * Processa o token do usuário para carregar os dados de um usuário da API da
	 * sinfo. No primeiro login, salva. Depois disso ele sempre vai passar direto.
	 * 
	 * @param xApiKey Chave da API
	 * @param token   Token de acesso, serve para carregar os dados do usuário
	 * @return Servidor dados do servidor da UFRN que acabou de logar
	 * @throws Exception
	 */
	public Usuario carregarUsuarioAPI(String codigo) {
		Usuario usuario = new Usuario();
		String token = getTokenForte(codigo, urlCadastroAdminApi);
		String url = urlServico + "usuario/v0.1/usuarios/info";
		String result = chamarRequisicaoUrl(url, token);

		if (result != null) {
			JSONObject obj = new JSONObject(result);
			String login = (String) obj.get(LOGIN);
			String nome = obj.getString(NOME_PESSOA);
			String email = obj.getString(EMAIL);
			String urlFotoAPI = obj.optString(URL_FOTO, null);
			Long cpfLong = obj.getLong(CPF_CNPJ);
			String cpf = converterCpf(cpfLong);
			usuario.setLogin(login);
			Pessoa pessoa = new Pessoa();
			pessoa.setEmail(email);
			pessoa.setNome(nome);
			pessoa.setCpf(cpf);
			usuario.setPessoa(pessoa);
			usuario.setUrlFotoAPI(urlFotoAPI);
			carregarPessoaDetalhes(usuario);
		}
		return usuario;
	}

	// Carrega os detalhes de uma pessoa na API: data de nascimento
	void carregarPessoaDetalhes(Usuario usuario) {
		String tokenFraco = this.getTokenFraco();
		String url = urlServico + "pessoa/v1/pessoas/" + usuario.getPessoa().getCpf() + "/detalhe";
		String dados = chamarRequisicaoUrl(url, tokenFraco);
		if (dados != null) {
			JSONArray objArr = new JSONArray(dados);
			if (!objArr.isNull(0)) {
				JSONObject objeto = (JSONObject) objArr.get(0);
				if (!objeto.isNull(DATA_NASCIMENTO)) {
					Long dataNascimento = objeto.getLong(DATA_NASCIMENTO);
					if (dataNascimento > 0)
						usuario.getPessoa().setDataNascimento(new Date(objeto.getLong(DATA_NASCIMENTO)));
				}
			}
		}
	}

	UsuarioAD carregarServidorDetalhes(String token, String idInstitucional) {
		UsuarioAD usuarioAD = new UsuarioAD();
		String urlConsulta = urlServico + "pessoa/v1/servidores?ativo=true&id-institucional=" + idInstitucional;
		HttpEntity<String> requestEntity = criarRequestEntity(token);
		String response = chamarRequisicaoUrl(urlConsulta, requestEntity);
		if (response != null) {
			JSONArray servidorArrObject = new JSONArray(response);
			if (!servidorArrObject.isNull(0)) {
				JSONObject servidorObject = servidorArrObject.getJSONObject(0);
				Integer idServidor = (Integer) servidorObject.get(ID_SERVIDOR);
				String matricula = servidorObject.get(SIAPE).toString();
				String nomeCargo = (String) servidorObject.get(CARGO);
				String email = (String) servidorObject.get(EMAIL);
				Long cpfLong = servidorObject.getLong(CPF);
				String cpf = converterCpf(cpfLong);
				usuarioAD.setIdApi(idServidor);
				usuarioAD.setMatricula(matricula);
				usuarioAD.setCpf(cpf);
				usuarioAD.setCargo(nomeCargo);
				usuarioAD.setEmail(email);
			}
		}
		return usuarioAD;
	}

	List<UsuarioAD> carregarVinculosServidor(String token, Integer idUsuario) {
		List<UsuarioAD> lista = new ArrayList<>();
		HttpEntity<String> requestEntity = criarRequestEntity(token);
		String url = urlServico + "vinculo/v0.1/vinculos?ativo=true&id-usuario=" + idUsuario;
		String responseVinculoServidor = chamarRequisicaoUrl(url, requestEntity);
		if (responseVinculoServidor != null) {
			JSONArray arr = new JSONArray(responseVinculoServidor);
			if (arr.length() > 0) {
				TipoVinculo tipoServidor = tipoVinculoRepository.getTipoServidor();
				for (int i = arr.length() - 1; i >= 0; i--) {
					JSONObject vinculoJSON = arr.getJSONObject(i);
					if (vinculoJSON.getBoolean("ativo") && (vinculoJSON.getString(TIPO_VINCULO).equals("SERVIDOR")
							|| vinculoJSON.getString(TIPO_VINCULO).equals("DOCENTE"))) {
						String idInstitucional = String.valueOf(vinculoJSON.getLong(ID_INSTITUCIONAL));
						UsuarioAD usuarioAD = carregarServidorDetalhes(token, idInstitucional);
						if (usuarioAD.getMatricula() != null) {
							usuarioAD.setDescricaoVinculo(
									usuarioAD.getCargo() + " (" + vinculoJSON.getString(LOTACAO) + ")");
							usuarioAD.setIdApi(idUsuario);
							usuarioAD.setTipoVinculo(tipoServidor);
							int idUnidadeAPI = vinculoJSON.getInt(ID_LOTACAO);
							usuarioAD.setPossuiVinculoIMD((idUnidadeAPI == UNIDADE_IMD || idUnidadeAPI == UNIDADE_DIMAP)
									|| this.possuiVinculoUnidadeIMD(token, idUsuario));
							lista.add(usuarioAD);
						}
					}
				}
			}
		}
		return lista;
	}

	List<UsuarioAD> carregarVinculosDiscente(String token, Long idInstitucional) {
		List<UsuarioAD> lista = new ArrayList<>();
		List<Integer> situacaoMatriculaValidaLista = carregarListaSituacaoMatriculaValida();
		HttpEntity<String> requestEntity = criarRequestEntity(token);
		String url = urlServico + "discente/v0.1/discentes?id-institucional=" + idInstitucional;
		String responseVinculosDiscente = chamarRequisicaoUrl(url, requestEntity);
		if (responseVinculosDiscente != null) {
			JSONArray arr = new JSONArray(responseVinculosDiscente);
			if (arr.length() > 0) {
				List<Integer> listaCursosIMD = cursoService.findAllIds();
				TipoVinculo tipoDiscente = tipoVinculoRepository.getTipoDiscente();
				for (int i = arr.length() - 1; i >= 0; i--) {
					JSONObject alunoJSON = arr.getJSONObject(i);
					UsuarioAD usuarioAD = new UsuarioAD();
					boolean cursoPES = !alunoJSON.isNull("id-forma-ingresso") && alunoJSON.getInt("id-forma-ingresso") == 119626227;
					if ((!alunoJSON.isNull(ID_CURSO) && alunoJSON.get(ID_CURSO) != JSONObject.NULL) || cursoPES) { //PES
						Integer cursoId = cursoPES ? 135938122 : alunoJSON.getInt(ID_CURSO);
						if (!situacaoMatriculaValidaLista.contains(alunoJSON.getInt(ID_SITUACAO_DISCENTE))) {
							usuarioAD.setSituacaoMatriculaValida(false);
						} else {
							usuarioAD.setCurso(cursoPES ? "PROGRAMA DE ESTUDOS SECUNDÁRIOS" : alunoJSON.getString(NOME_CURSO));
							usuarioAD.setIdCurso(cursoId);
							usuarioAD.setNivel(alunoJSON.getString(SIGLA_NIVEL));
							usuarioAD.setEmail(alunoJSON.getString(EMAIL));
							usuarioAD.setNome(alunoJSON.getString(NOME_DISCENTE));
							usuarioAD.setCpf(converterCpf(alunoJSON.getLong(CPF_CNPJ)));
							usuarioAD.setTipoVinculo(tipoDiscente);
							usuarioAD.setPossuiVinculoIMD(listaCursosIMD.contains(cursoId));

							if (alunoJSON.get(MATRICULA) != JSONObject.NULL) {
								usuarioAD.setMatricula(String.valueOf(alunoJSON.getLong(MATRICULA)));
							} else {
								usuarioAD.setMatricula(String.valueOf(alunoJSON.getLong(ID_INSTITUCIONAL)));
							}

							lista.add(usuarioAD);
						}
					}
				}
			}
		}
		return lista;
	}

	/**
	 * Carrega todos os vínculos do Usuário AD associados aos respectivos cursos
	 * 
	 * @param cpf
	 * 
	 * @throws NegocioException
	 */
	public List<UsuarioAD> carregarVinculosUsuarioAD(String codigo, String cpf, Integer idTipoVinculo)
			throws NegocioException {
		String tokenForte = this.getTokenForte(codigo,
				cpf == null ? urlProcessarLogin : urlProcessarLogin + "/" + cpf + "/" + idTipoVinculo);
		List<UsuarioAD> lista = new ArrayList<>();
		RestTemplate restTemplate = new RestTemplate();
		String url = urlServico + "usuario/v0.1/usuarios/info";
		HttpEntity<String> requestEntity = criarRequestEntity(tokenForte);
		TipoVinculo tipo = tipoVinculoRepository.findById(idTipoVinculo).orElse(new TipoVinculo());
		String responseUsuarioInfo = chamarRequisicaoUrl(url, requestEntity, restTemplate);
		if (responseUsuarioInfo != null) {
			JSONObject obj = new JSONObject(responseUsuarioInfo);
			String cpfApi = converterCpf(obj.getLong(CPF_CNPJ));
			if (cpf != null && !cpf.equals(cpfApi)) {
				throw new NegocioException(CodigoMensagem.CPF_DIFERENTE);
			}
			String login = obj.getString(LOGIN);
			String nomePessoa = obj.getString(NOME_PESSOA);
			Integer idUsuario = (Integer) obj.get(ID_USUARIO);
			Long idInstitucional = obj.getLong(ID_INSTITUCIONAL);
			String foto = obj.isNull(URL_FOTO) ? null : (String) obj.getString(URL_FOTO);

			List<UsuarioAD> listaServidor = EnumTipoUsuario.DISCENTE.equals(tipo.getTipoUsuario()) ? List.of()
					: carregarVinculosServidor(tokenForte, idUsuario);
			List<UsuarioAD> listaDiscente = EnumTipoUsuario.SERVIDOR.equals(tipo.getTipoUsuario()) ? List.of()
					: carregarVinculosDiscente(tokenForte, idInstitucional);

			lista.addAll(listaServidor);
			lista.addAll(listaDiscente);
			for (UsuarioAD element : lista) {
				element.setLogin(login);
				element.setIdApi(idUsuario);
				element.setNome(nomePessoa);
				element.setUrlFotoApi(foto);
			}
		}
		if (lista.isEmpty()) {
			throw new NegocioException(CodigoMensagem.NAO_EH_ALUNO);
		}
		return lista;
	}

	// Método chamado pelo criarDadosRedefinirSenha
	// Verifica se o usuário possui vínculo de servidor ou com algum curso do IMD.
	// Caso não possua, dispara exceção
	public void verificarPossuiMesmoVinculo(UsuarioAD usuarioAD) throws NegocioException {
		String tokenFraco = this.getTokenFraco();
		boolean[] possuiVinculoDiscente = { false, false };
		boolean[] possuiVinculoServidor = { false, false };
		if (UsuarioADUtils.isMatriculaDiscente(usuarioAD.getMatricula())) {
			possuiVinculoDiscente = verificarPossuiVinculoDiscente(tokenFraco, usuarioAD);
		} else if (UsuarioADUtils.isMatriculaSiape(usuarioAD.getMatricula())) {
			possuiVinculoServidor = verificarPossuiVinculoServidor(tokenFraco, usuarioAD);
		}

		// Caso o usuário não possua mais nenhum vínculo ativo, disparar a exceção
		// NAO_POSSUI_VINCULO
		if (!possuiVinculoDiscente[0] && !possuiVinculoServidor[0]) {
			throw new NegocioException(CodigoMensagem.NAO_POSSUI_VINCULO);
		}

		// Caso o usuário possua um vínculo ativo mas que não corresponde ai vinculo
		// informado como parâmetro, disparar a exceção NAO_POSSUI_MESMO_VINCULO
		if (!possuiVinculoDiscente[1] && !possuiVinculoServidor[1]) {
			throw new NegocioException(CodigoMensagem.NAO_POSSUI_MESMO_VINCULO);
		}
	}
	
	public boolean verificarDiscenteSemVinculo(UsuarioAD usuarioAD) {
		String tokenFraco = this.getTokenFraco();
		boolean[] possuiVinculoDiscente = { false, false };		
		if (UsuarioADUtils.isMatriculaDiscente(usuarioAD.getMatricula())) {
			possuiVinculoDiscente = verificarPossuiVinculoDiscente(tokenFraco, usuarioAD);
			return !possuiVinculoDiscente[0] && !possuiVinculoDiscente[1];
		} 
		return false;
	}
	
	public boolean verificarServidorSemVinculo(UsuarioAD usuarioAD) {
		String tokenFraco = this.getTokenFraco();
		boolean[] possuiVinculoServidor = { false, false };		
		if (UsuarioADUtils.isMatriculaSiape(usuarioAD.getMatricula())) {
			possuiVinculoServidor = verificarPossuiVinculoServidor(tokenFraco, usuarioAD);
			return !possuiVinculoServidor[0] && !possuiVinculoServidor[1];
		} 
		return false;
	}

	// O primeiro elemento do retorno corresponde a se o usuário possui vinculo
	// ativo no UFRN (possuiVinculoAtivo)
	// O segundo elemento do retorno indica se os dados retornados da API
	// correspondem ao mesmo vinculo de usuarioAD (possuiMesmoVinculo)
	boolean[] verificarPossuiVinculoDiscente(String token, UsuarioAD usuarioAD) {
		boolean[] result = { false, false };
		List<Integer> situacaoMatriculaValida = carregarListaSituacaoMatriculaValida();
		JSONArray arr;
		String url = urlServico + "discente/v0.1/discentes?limit=100&nome-discente=" + usuarioAD.getNome();
		HttpEntity<String> requestEntity = criarRequestEntity(token);
		String response = chamarRequisicaoUrl(url, requestEntity);
		if (response != null) {
			arr = new JSONArray(response);

			if (arr.length() > 0) {
				// Tenta localizar o vínculo que corresponde a matrícula do usuário
				for (int i = arr.length() - 1; i >= 0; i--) {
					JSONObject alunoJSON = arr.getJSONObject(i);
					if (!alunoJSON.isNull(MATRICULA)
							&& alunoJSON.getLong(MATRICULA) == Long.valueOf(usuarioAD.getMatricula())
							&& situacaoMatriculaValida.contains(alunoJSON.getInt(ID_SITUACAO_DISCENTE))) {
						result[0] = true;
						result[1] = true;
						break;
					}
				}
				// Caso não localize o vínculo correspondente a matrícula do usuário, tenta
				// encontrar outro vínculo antigo que esteja ativo
				if (!result[0])
					for (int i = arr.length() - 1; i >= 0; i--) {
						JSONObject alunoJSON = arr.getJSONObject(i);
						if (!alunoJSON.isNull(ID_CURSO)
								&& situacaoMatriculaValida.contains(alunoJSON.getInt(ID_SITUACAO_DISCENTE))) {
							result[0] = true;
							result[1] = false;
						}
					}
			}
		}
		return result;
	}

	// O primeiro elemento do retorno indica se a pessoa já possui um vínculo de
	// servidor cadastrado (possuiVinculoAtivo)
	// O segundo elemento do retorno indica se os dados do usuarioAD corresponde ao
	// vínculo de servidor encontrado (possuiMesmoVinculo)
	boolean[] verificarPossuiVinculoServidor(String token, UsuarioAD usuarioAD) {
		boolean[] result = { false, false };
		HttpEntity<String> requestEntity = criarRequestEntity(token);

		String urlConsulta = urlServico + "usuario/v0.1/usuarios?ativo=true&login=" + usuarioAD.getLogin();
		String response = chamarRequisicaoUrl(urlConsulta, requestEntity);
		JSONArray arr = new JSONArray(response);
		if (arr.length() > 0) {
			JSONObject usuarioObj = arr.getJSONObject(0);
			Long idInstitucional = usuarioObj.getLong(ID_INSTITUCIONAL);
			urlConsulta = urlServico + "pessoa/v1/servidores?ativo=true&id-institucional=" + idInstitucional;
			response = chamarRequisicaoUrl(urlConsulta, requestEntity);

			if (response != null) {
				JSONArray servidorArrObject = new JSONArray(response);
				if (!servidorArrObject.isEmpty()) {
					JSONObject servidorObject = servidorArrObject.getJSONObject(0);
					result[0] = true;
					Integer siape = (Integer) servidorObject.get(SIAPE);
					if (usuarioAD.getMatricula() == null || usuarioAD.getMatricula().length() < 2
							|| usuarioAD.getMatricula().contains(String.valueOf(siape))) {
						result[1] = true;
					}
				}
			}
		}
		return result;
	}

	public boolean verificarPossuiVinculoServidor(Usuario usuario) {
		String token = getTokenFraco();
		UsuarioAD usuarioAD = new UsuarioAD();
		usuarioAD.setCpf(usuario.getPessoa().getCpf());
		usuarioAD.setLogin(usuario.getLogin());
		return verificarPossuiVinculoServidor(token, usuarioAD)[0];
	}

	/**
	 * Verifica, a partir do cpf se o usuário possui vínculo ativo no sigaa.
	 */
	boolean verificarPossuiVinculoSigaa(String token, UsuarioAD usuarioAD) {
		boolean result = false;
		HttpEntity<String> requestEntity = criarRequestEntity(token);
		String response = chamarRequisicaoUrl(
				urlServico + "usuario/v0.1/usuarios?ativo=true&cpf-cnpj=" + usuarioAD.getCpf(), requestEntity);
		if (response != null) {
			JSONArray usuarioArrObject = new JSONArray(response);
			if (!usuarioArrObject.isEmpty()) {
				JSONObject obj = usuarioArrObject.getJSONObject(0);
				StringBuilder urlVinculos = new StringBuilder();
				urlVinculos.append(urlServico);
				urlVinculos.append("vinculo/v0.1/vinculos?");
				if (apenasDiscentesAtivos) {
					urlVinculos.append("ativo=true&");
				}
				urlVinculos.append("id-institucional=" + obj.getLong(ID_INSTITUCIONAL));
				response = chamarRequisicaoUrl(urlVinculos.toString(), requestEntity);
				if (response != null) {
					JSONArray vinculoArrObject = new JSONArray(response);
					result = !vinculoArrObject.isEmpty();
				}
			}
		}

		return result;
	}

	public boolean verificarPossuiVinculoSigaa(String cpf) {
		String token = getTokenFraco();
		UsuarioAD usuarioAD = new UsuarioAD();
		usuarioAD.setCpf(cpf);
		return verificarPossuiVinculoSigaa(token, usuarioAD);
	}

	/**
	 * Carrega os cursos da unidade do IMD e do CCET
	 * 
	 * @return
	 * @throws JSONException
	 */
	public List<Curso> carregarCursosAPI() throws JSONException {
		String token = getTokenFraco();
		RestTemplate restTemplate = new RestTemplate();

		// Carrega os cursos da unidade do IMD
		String url = urlServico + "curso/v1/cursos?id-unidade=" + UNIDADE_IMD + "&ativo=true&limit=100";
		HttpEntity<String> requestEntity = criarRequestEntity(token);
		String response = chamarRequisicaoUrl(url, requestEntity, restTemplate);

		List<Curso> cursos = new ArrayList<>();
		if (response != null) {
			cursos.addAll(processarResponseCarregarCursos(response));
		}

		// Carrega os cursos da unidade do CCET
		url = urlServico + "curso/v1/cursos?id-unidade=" + UNIDADE_CCET + "&ativo=true&limit=100";
		response = chamarRequisicaoUrl(url, requestEntity, restTemplate);
		if (response != null) {
			cursos.addAll(processarResponseCarregarCursos(response));
		}
		return cursos;
	}

	private List<Curso> processarResponseCarregarCursos(String responseBody) {
		List<Curso> cursos = new ArrayList<>();
		JSONArray arr = new JSONArray(responseBody);
		if (arr.length() > 0) {
			for (int i = 0; i < arr.length(); i++) {
				JSONObject cursoObject = arr.getJSONObject(i);
				Curso curso = new Curso();
				Integer cursoId = cursoObject.getInt(ID_CURSO);
				curso.setIdSinfo(cursoId);
				curso.setNome(cursoObject.getString("curso"));
				curso.setNivel(cursoObject.getString("nivel"));
				curso.setSelecionado(false);
				cursos.add(curso);
			}
		}
		return cursos;
	}

	/**
	 * Carrega os cursos da unidade do IMD
	 * 
	 * @return
	 * @throws JSONException
	 * @throws ParseException
	 */
	boolean possuiVinculoUnidadeIMD(String token, Integer idUsuario) {
		String url = urlServico + "/unidade/v1/unidades?id-usuario=" + idUsuario;
		String result = chamarRequisicaoUrl(url, token);
		if (result != null) {
			JSONArray arr = new JSONArray(result);
			if (arr.length() > 0) {
				for (int i = 0; i < arr.length(); i++) {
					JSONObject unidadeObj = arr.getJSONObject(i);
					if (!unidadeObj.isNull(HIERARQUIA_ORGANIZACIONAL)) {
						String hierarquiaOrg = unidadeObj.getString(HIERARQUIA_ORGANIZACIONAL);
						if (verificarStringUnidadeOrganizacionalPossuiUnidadeIMD(hierarquiaOrg))
							return true;
					}
				}
			}
		}
		return false;
	}

	private HttpHeaders criarHeaders(String token) {
		HttpHeaders headers = new HttpHeaders();
		headers.add(AUTHORIZATION, "bearer " + token);
		headers.add(X_API_KEY, xApiKey);
		return headers;
	}

	HttpEntity<String> criarRequestEntity(String token) {
		return new HttpEntity<>(criarHeaders(token));
	}

	String chamarRequisicaoUrl(String url, String token) {
		RestTemplate restTemplate = new RestTemplate();
		return chamarRequisicaoUrl(url, criarRequestEntity(token), restTemplate);
	}

	String chamarRequisicaoUrl(String url, HttpEntity<String> requestEntity) {
		RestTemplate restTemplate = new RestTemplate();
		return chamarRequisicaoUrl(url, requestEntity, restTemplate);
	}

	public String chamarRequisicaoUrl(String url, HttpEntity<String> requestEntity, RestTemplate restTemplate) {
		String result = null;
		ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.GET, requestEntity, String.class);
		if (responseEntity.getStatusCode().equals(HttpStatus.OK)) {
			result = responseEntity.getBody();
		}
		return result;
	}

	private List<Integer> carregarListaSituacaoMatriculaValida() {
		List<Integer> situacaoMatriculaValida = new ArrayList<>();
		situacaoMatriculaValida.add(SITUACAO_ATIVO);
		situacaoMatriculaValida.add(SITUACAO_CADASTRADO);
		situacaoMatriculaValida.add(SITUACAO_ATIVO_FORMADO);
		if (!apenasDiscentesAtivos) {
			situacaoMatriculaValida.add(SITUACAO_FORMADO);
			situacaoMatriculaValida.add(SITUACAO_CONCLUIDO);
			situacaoMatriculaValida.add(SITUACAO_CANCELADO);
			situacaoMatriculaValida.add(SITUACAO_PRE_CADASTRADO);
		}
		return situacaoMatriculaValida;
	}

	private boolean verificarStringUnidadeOrganizacionalPossuiUnidadeIMD(String unidadeOrganizacionalObj) {
		String[] split = unidadeOrganizacionalObj.split("\\.");
		for (int j = 0; j < split.length; j++) {
			if (split[j].length() > 0
					&& (Integer.valueOf(split[j]) == UNIDADE_IMD || Integer.valueOf(split[j]) == UNIDADE_DIMAP)) {
				return true;
			}
		}
		return false;
	}

	private String converterCpf(Long cpf) {
		return ("00000000000" + cpf).substring(String.valueOf(cpf).length());
	}
}
