package br.ufrn.imd.acesso.services;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.utils.FileHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.repository.SolicitacaoCadastroRepository;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.service.GenericService;
/**
 * Serviço da entidade SolicitacaoCadastro
 * @author Augusto
 *
 */
@Service
public class SolicitacaoCadastroService extends GenericService<SolicitacaoCadastro> {

	@Autowired
	private SolicitacaoCadastroRepository solicitacaoCadastroRepository;

	@Autowired
	private UsuarioADService usuarioADService;

	@Autowired
	private AcessoEmailService emailService;

	@Autowired
	private FileHelper fileHelper;
	
	@Autowired
	private SinfoAPIClient sinfoAPIClient;

	public Page<SolicitacaoCadastro> buscaPaginada(String query, EnumStatusSolicitacao status, boolean apenasEmpresas, Pageable pageable) {
		return solicitacaoCadastroRepository.buscaPaginada(query, status, apenasEmpresas, pageable);
	}

	public SolicitacaoCadastro findSolicitacaoAtualByUsuarioADLogin(String login) {
		return solicitacaoCadastroRepository.findSolicitacaoAtualByUsuarioADLogin(login);
	}

	public void deleteFisico(Integer id) {
		solicitacaoCadastroRepository.deleteFisico(id);
	}

	public SolicitacaoCadastro findByCodigo(String codigo) {
		return solicitacaoCadastroRepository.findByCodigoAndAtivoTrue(codigo);
	}

	public Integer countNotificacoesAtivas() {
		return solicitacaoCadastroRepository.countNotificacoesAtivas();
	}

	@Transactional(rollbackFor = Exception.class)
	public SolicitacaoCadastro criarSolicitacao(UsuarioAD usuarioAD, String observacao, MultipartFile fileIdentidade, MultipartFile fileComprovante) throws NegocioException, IOException {
		SolicitacaoCadastro sc = solicitacaoCadastroRepository.findSolicitacaoAtualByCpfOuEmail(usuarioAD.getCpf(), usuarioAD.getEmail());
		SolicitacaoCadastro solicitacaoCadastro = new SolicitacaoCadastro();
		if(sc == null || (sc.getStatus() == EnumStatusSolicitacao.FINALIZADO || sc.getStatus() == EnumStatusSolicitacao.REJEITADO)) {
			if(usuarioAD.hasNotVinculoSigaa()) {
				validarUsuarioExterno(usuarioAD, fileIdentidade, fileComprovante);
				usuarioAD.setMatricula(usuarioAD.getCpf());
			}

			salvarArquivoIdentidade(solicitacaoCadastro, fileIdentidade);
			salvarArquivoComprovante(solicitacaoCadastro, fileComprovante);

			usuarioAD.setPossuiVinculoIMD(false);
			usuarioAD.setFinalizouCadastro(false);
			usuarioAD = usuarioADService.salvar(usuarioAD);
			solicitacaoCadastro.setUsuarioAD(usuarioAD);
			solicitacaoCadastro.setStatus(EnumStatusSolicitacao.SOLICITADO);
			solicitacaoCadastro.setObservacao(observacao);

			//Guardando dados do usuário na solicitação para manter o histórico
			solicitacaoCadastro.setTipoVinculo(usuarioAD.getTipoVinculo());
			solicitacaoCadastro.setCargo(usuarioAD.getCargo());
			solicitacaoCadastro.setCurso(usuarioAD.getCurso());
			solicitacaoCadastro.setNivel(usuarioAD.getNivel());
			solicitacaoCadastro.setNomeEmpresa(usuarioAD.getNomeEmpresa());
			solicitacaoCadastro.setMatricula(usuarioAD.getMatricula());

			salvar(solicitacaoCadastro);
			emailService.enviarEmailSolicitacaoCadastro(solicitacaoCadastro);
		}else {
			throw new NegocioException(CodigoMensagem.SOLICITACAO_JA_EXISTE);
		}
		return solicitacaoCadastro;
	}



	@Autowired
	CursoService cursoService;

	/**
	 *
	 * @param usuarioAD
	 * @return
	 * @throws NegocioException
	 */
	@Transactional(rollbackFor = Exception.class)
	public UsuarioAD processarCadastro(UsuarioAD usuarioAD) throws NegocioException {
		verificarFormatoSenha(usuarioAD.getLogin(), usuarioAD.getSenha());
		usuarioAD.setFinalizouCadastro(true);
		if(usuarioAD.isAtualizarCadastro()) {//Atualização de cadastro: atualiza os dados do AD e salva o usuarioAD no BD
			usuarioADService.atualizarCadastro(usuarioAD, cursoService.findByIdSinfo(usuarioAD.getIdCurso()) );
			usuarioAD.setAtivo(true);
			usuarioADService.salvar(usuarioAD);
			if(!usuarioAD.isPossuiVinculoIMD()) {//Finaliza a solicitação de cadastro caso o usuarioAD não possua curso do IMD
				SolicitacaoCadastro sc = findSolicitacaoAtualByUsuarioADLogin(usuarioAD.getLogin());
				sc.setStatus(EnumStatusSolicitacao.FINALIZADO);
				sc.setDn(usuarioAD.getDn());
				salvar(sc);
			}
		}else {//Novo cadastro: salva o usuário no AD e o usuarioAD no BD
			usuarioAD = usuarioADService.criarUsuarioAD(usuarioAD, cursoService.findByIdSinfo(usuarioAD.getIdCurso()) );
			usuarioADService.salvar(usuarioAD);
			if(!usuarioAD.isPossuiVinculoIMD()) {//Finaliza a solicitação de cadastro caso o usuarioAD não possua curso do IMD
				SolicitacaoCadastro sc = findSolicitacaoAtualByUsuarioADLogin(usuarioAD.getLogin());
				sc.setStatus(EnumStatusSolicitacao.FINALIZADO);
				sc.setDn(usuarioAD.getDn());
				salvar(sc);
			}
		}
		emailService.enviarEmailFinalizarCadastro(usuarioAD);
		return usuarioAD;
	}


	/**Verifica se o formato da senha tá de acordo com o padrão exigido pela universidade*/
	public void verificarFormatoSenha(String login, String senha) throws NegocioException {

		boolean senha0 = false;
		boolean senha1 = false;
		boolean senha2 = false;
		boolean senha3 = false;
		boolean senha4 = false;

		String[] caracteresMaiusculos = { "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O",
				"P", "Q", "R", "S", "T", "U", "V", "X", "W", "Y", "Z" };
		String[] caracteresMinusculos = { "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o",
				"p", "q", "r", "s", "t", "u", "v", "x", "w", "y", "z" };
		String[] caracteresEspeciais = { "!", "@", "#", "$", "%", "{", "}", "&", "*", "(", ")", "-", "_", "+", "=", "|",
				",", ".", ":", ";", "/", "?", "[", "]", "\\" };
		String[] numeros = { "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" };


		if (!senha.toLowerCase().contains(login.toLowerCase())) {
			senha0 = true;
		}

		for (int i = 0; i < caracteresMaiusculos.length; i++) {
			if (senha.contains(caracteresMaiusculos[i])) {
				senha1 = true;
				break;
			}
		}
		for (int i = 0; i < caracteresMinusculos.length; i++) {
			if (senha.contains(caracteresMinusculos[i])) {
				senha2 = true;
				break;
			}
		}
		for (int i = 0; i < caracteresEspeciais.length; i++) {
			if (senha.contains(caracteresEspeciais[i])) {
				senha3 = true;
				break;
			}
		}
		for (int i = 0; i < numeros.length; i++) {
			if (senha.contains(numeros[i])) {
				senha4 = true;
				break;
			}
		}
		if (!senha0 || !senha1 || !senha2 || !senha3 || !senha4 ) {
			throw new NegocioException(CodigoMensagem.FORMATO_SENHA_INVALIDA);
		}
	}

	private void salvarArquivoIdentidade(SolicitacaoCadastro solicitacaoCadastro, MultipartFile identidade) throws IOException {
		if (isDocumentoValido(identidade)) {
			String uuid = fileHelper.createFile(identidade);
			solicitacaoCadastro.setUuidArquivoIdentidade(uuid);
		}
	}

	private void salvarArquivoComprovante(SolicitacaoCadastro solicitacaoCadastro, MultipartFile comprovante) throws IOException {
		if (isDocumentoValido(comprovante)) {
			String uuid = fileHelper.createFile(comprovante);
			solicitacaoCadastro.setUuidArquivoComprovante(uuid);
		}
	}

	private boolean isDocumentoValido(MultipartFile documento) {
		return documento != null && !documento.isEmpty();
	}

	private void validarUsuarioExterno(UsuarioAD usuarioAD, MultipartFile fileIdentidade, MultipartFile fileComprovante) throws NegocioException {
		if(usuarioADService.existsByCPF(usuarioAD.getCpf())) {
			UsuarioAD usuarioBanco = usuarioADService.findByCPF(usuarioAD.getCpf());
			if (sinfoAPIClient.verificarDiscenteSemVinculo(usuarioBanco) || sinfoAPIClient.verificarServidorSemVinculo(usuarioBanco)) {
				usuarioAD.setNome(usuarioBanco.getNome());
				usuarioAD.setLogin(usuarioBanco.getLogin());
				usuarioAD.setEmail(usuarioBanco.getEmail());
			}			
			else throw new NegocioException(CodigoMensagem.USUARIO_JA_EXISTE, "CPF");			
		}
		else if(usuarioADService.existsByEmail(usuarioAD.getEmail())) {
			UsuarioAD usuarioBanco = usuarioADService.findByEmail(usuarioAD.getEmail());
			if (sinfoAPIClient.verificarDiscenteSemVinculo(usuarioBanco) || sinfoAPIClient.verificarServidorSemVinculo(usuarioBanco)) {
				usuarioAD.setNome(usuarioBanco.getNome());
				usuarioAD.setLogin(usuarioBanco.getLogin());
				usuarioAD.setCpf(usuarioBanco.getCpf());
			}
			throw new NegocioException(CodigoMensagem.USUARIO_JA_EXISTE, "email");
		}
		if(usuarioAD.getTipoVinculo() == null) {
			throw new NegocioException(CodigoMensagem.CAMPO_INVALIDO, "tipo de vínculo");
		}
		if(fileIdentidade.getSize() == 0) {
			throw new NegocioException(CodigoMensagem.CAMPO_INVALIDO, "arquivo-identidade");
		}
		if(fileComprovante.getSize() == 0) {
			throw new NegocioException(CodigoMensagem.CAMPO_INVALIDO, "arquivo-comprovante");
		}
	}

	/**
	 * Aceitar a solicitação de cadastro de um usuarioAD, e seta o status para AGUARDANDO, status em que o usuarioAD será liberado para
	 * preencher o formulário para finalizar o cadastro
	 * @param id id da solicitação
	 * @return
	 * @throws NegocioException
	 */
	@Transactional(rollbackFor = NegocioException.class)
	public SolicitacaoCadastro aceitarSolicitacao(Integer id) throws NegocioException {
		SolicitacaoCadastro sc = findById(id).orElseThrow(() -> new NegocioException(CodigoMensagem.ERRO_OPERACAO));
        sc.setCodigo(gerarCodigo());
        sc.setStatus(EnumStatusSolicitacao.AGUARDANDO);
		salvar(sc);
		emailService.enviarEmailAceitarSolicitacaoCadastro(sc);
		return sc;
	}

	@Autowired
	protected LdapAPIClient ldapApiClient;

	@Transactional(rollbackFor = Exception.class)
	public void ativar(Integer idApi, String nome, String nivel, String caminho) throws NegocioException {
		Curso curso = cursoService.findByIdSinfo(idApi);
		if (curso == null) {
			curso = new Curso();
			curso.setIdSinfo(idApi);
			curso.setNome(nome);
			curso.setNivel(nivel);
		}
		curso.setCaminho(caminho);
		ldapApiClient.criarUO(caminho);
		List<SolicitacaoCadastro> solicitacoesPendentesCurso = findByCursoIdApi(idApi);
		for (SolicitacaoCadastro sc : solicitacoesPendentesCurso) { //ID API com separador de ponto ta dando pau aqi. Ver se o email funciona
			rejeitarSolicitacao(sc.getId(), "Houve mudanças na configuração do fluxo de cadastro, resultando no cancelamento automático de algumas solicitações pendentes. " +
					"Caso ainda deseje prosseguir com o cadastro, pedimos que refaça os passos do processo de cadastro");
		}
		cursoService.salvar(curso);
	}

	@Transactional(rollbackFor = Exception.class)
	public SolicitacaoCadastro rejeitarSolicitacao(Integer id, String justificativa) throws NegocioException {
		SolicitacaoCadastro sc = findById(id).orElseThrow(() -> new NegocioException(CodigoMensagem.ERRO_OPERACAO));
        sc.setStatus(EnumStatusSolicitacao.REJEITADO);
        sc.setMotivoRejeicao(justificativa);
        salvar(sc);
        emailService.enviarEmailRejeitarSolicitacaoCadastro(sc);
		return sc;
	}

	public List<SolicitacaoCadastro> findByCursoIdApi(Integer idApi){
		return solicitacaoCadastroRepository.findPendentesByCursoIdApi(idApi);
	}

	/**Gera um código random para geração do link de cadastro*/
	private String gerarCodigo () {
		return UUID.randomUUID().toString();
	}
}
