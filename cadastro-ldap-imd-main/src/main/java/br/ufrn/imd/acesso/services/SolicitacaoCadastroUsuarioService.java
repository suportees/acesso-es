package br.ufrn.imd.acesso.services;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastroUsuario;
import br.ufrn.imd.acesso.repository.SolicitacaoCadastroUsuarioRepository;
import br.ufrn.imd.acesso.repository.UsuarioAdmRepository;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.model.Usuario;
import br.ufrn.imd.imdevframe.service.AuthProviderService;
import br.ufrn.imd.imdevframe.service.GenericService;
import br.ufrn.imd.imdevframe.service.PapelService;
import br.ufrn.imd.imdevframe.service.UsuarioService;

/**
 * @author Raquel
 */
@Service
public class SolicitacaoCadastroUsuarioService extends GenericService<SolicitacaoCadastroUsuario>{

	@Autowired
	private SolicitacaoCadastroUsuarioRepository solicitacaoCadastroUsuarioRepository;
	
	@Autowired
	private UsuarioService usuarioService;
	
	@Autowired
	private UsuarioAdmRepository usuarioAdmRepository;
	
	@Autowired 
	private AcessoEmailService emailService;
	
	@Autowired
	private PapelService papelService;
	
	public SolicitacaoCadastroUsuario  findSolicitacaoAtualByUsuarioLogin(String login) {
		return solicitacaoCadastroUsuarioRepository.findSolicitacaoAtualByUsuarioLogin(login);
		
	}

	public void deleteFisico(Integer id) {
		solicitacaoCadastroUsuarioRepository.deleteFisico(id);
	}

	public SolicitacaoCadastroUsuario findByCodigo(String codigo) {
		return solicitacaoCadastroUsuarioRepository.findByCodigoAndAtivoTrue(codigo);
	}
	
	public List<SolicitacaoCadastroUsuario> findAllByAtivoTrueOrderByDataCriacaoDesc(){
		return solicitacaoCadastroUsuarioRepository.findAllByAtivoTrueOrderByDataCriacaoDesc();
	}
	
	public List<SolicitacaoCadastroUsuario> findAllSolicitado(){
		return solicitacaoCadastroUsuarioRepository.findAllByStatusAndAtivoTrueOrderByDataCriacaoDesc(EnumStatusSolicitacao.SOLICITADO);
	}
	public List<Usuario> findAllUsuarios(){
		return solicitacaoCadastroUsuarioRepository.findAllUsuarios();
	}
	
	@Transactional(rollbackFor = Exception.class)
	public SolicitacaoCadastroUsuario  criarSolicitacao(Usuario usuario) throws NegocioException{
		SolicitacaoCadastroUsuario  scBanco = findSolicitacaoAtualByUsuarioLogin(usuario.getLogin());
		SolicitacaoCadastroUsuario  solicitacaoCadastroUsuario = new SolicitacaoCadastroUsuario ();
		if(scBanco == null || scBanco.getStatus() == EnumStatusSolicitacao.FINALIZADO) {
			if(usuarioAdmRepository.findUsuarioByLogin(usuario.getLogin()) != null) {
				usuario = usuarioAdmRepository.findUsuarioByLogin(usuario.getLogin());
			}
			usuario.setAtivo(false);
			String senha = AuthProviderService.gerarSenhaAleatoria();
			usuario.setSenha(senha);
			usuarioService.salvarSemAlterarSenha(usuario);
			solicitacaoCadastroUsuario.setUsuario(usuario);
			solicitacaoCadastroUsuario.setStatus(EnumStatusSolicitacao.SOLICITADO);
			salvar(solicitacaoCadastroUsuario);
			emailService.enviarEmailSolicitacaoCadastroUsuario(solicitacaoCadastroUsuario);
		}else {
			throw new NegocioException(CodigoMensagem.SOLICITACAO_JA_EXISTE);
		}
		return solicitacaoCadastroUsuario;
	} 
	
	/**
	 * Aceitar a solicitação de cadastro de um admin, e seta o status para AGUARDANDO, status em que o discente será liberado para
	 * preencher o formulário para finalizar o cadastro
	 * @param id id da solicitação
	 * @param papel
	 * @return
	 * @throws NegocioException
	 	*/
	@Transactional(rollbackFor = Exception.class)
	public SolicitacaoCadastroUsuario  aceitarSolicitacaoAdmin(Integer id, String papel) throws NegocioException {
		SolicitacaoCadastroUsuario sc = findById(id).orElseThrow(() -> new NegocioException(CodigoMensagem.ERRO_OPERACAO));
		if(!EnumStatusSolicitacao.SOLICITADO.equals(sc.getStatus())) {
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
        sc.setCodigo(gerarCodigo());
        sc.setStatus(EnumStatusSolicitacao.FINALIZADO);
        Usuario u = sc.getUsuario(); 
        u.getPermissoes().add(papelService.findByCodigo(papel));
		u.setAtivo(true);
		salvar(sc);
		emailService.enviarEmailFinalizarCadastroUsuario(sc);
		return sc;
	}

	/**
	 * @throws NegocioException  */
	@Transactional(rollbackFor = Exception.class)
	public SolicitacaoCadastroUsuario  rejeitarSolicitacaoAdmin(Integer id) throws NegocioException {
		SolicitacaoCadastroUsuario  sc = findById(id).orElseThrow(() -> new NegocioException(CodigoMensagem.ERRO_OPERACAO));
		if(!EnumStatusSolicitacao.SOLICITADO.equals(sc.getStatus())) {
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
		sc.setAtivo(false);
        sc.setStatus(EnumStatusSolicitacao.REJEITADO);
        salvar(sc);
        emailService.enviarEmailRejeitarSolicitacaoCadastroUsuario(sc);
		return sc;
	}
   
	/**Gera um código random para geração do link de cadastro*/
	private String gerarCodigo () {
		return UUID.randomUUID().toString();
	}
}
