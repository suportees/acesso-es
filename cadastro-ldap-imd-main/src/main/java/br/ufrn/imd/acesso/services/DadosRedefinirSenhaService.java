package br.ufrn.imd.acesso.services;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.model.DadosRedefinirSenha;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.repository.DadosRedefinirSenhaRepository;
import br.ufrn.imd.acesso.utils.UsuarioADUtils;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.service.GenericService;
/**
 * Servico da entidade DadosRedefinirSenha
 * @author Augusto
 *
 */
@Service
public class DadosRedefinirSenhaService extends GenericService<DadosRedefinirSenha>{

	@Autowired
	private DadosRedefinirSenhaRepository drsRepository;
	
	@Autowired 
	private LdapAPIClient ldapApiClient;
	
	@Autowired 
	private SinfoAPIClient sinfoApiClient;
	
	@Autowired
	private AcessoEmailService emailService;
	
	@Autowired
	private UsuarioADService usuarioADService;
	
	public DadosRedefinirSenha findByEmail(String email) {
		return drsRepository.findByEmailAndRedefiniuSenhaFalseAndAtivoTrue(email);
	}

	@Transactional
	public DadosRedefinirSenha findByCodigo(String codigo) throws NegocioException {
		DadosRedefinirSenha drs =  drsRepository.findByCodigoAndRedefiniuSenhaFalseAndAtivoTrue(codigo);
		if(drs == null || drs.isRedefiniuSenha()) {
			throw new NegocioException(CodigoMensagem.CODIGO_JA_UTILIZADO);
		}
	    Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE, -1);
        if(drs.getDataCriacao().before(c.getTime())) {
        	throw new NegocioException(CodigoMensagem.CODIGO_EXPIRADO);
        }
		return drs;
	}
	
	/** Atualiza o status da entidade para sinalizar que a senha já foi redefinida pelo usuário 
	 * @param dataExpiracao 
	 * @throws NegocioException */
	@Transactional
	public DadosRedefinirSenha finalizarRedefinicaoSenha(String dn, Date dataExpiracao) throws NegocioException {
		DadosRedefinirSenha drs = drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse(dn).orElseThrow(() -> new NegocioException(CodigoMensagem.ERRO_OPERACAO));
		if(drs == null || drs.expirou()) {
			throw new NegocioException(CodigoMensagem.CODIGO_EXPIRADO);
		}else{
			drs.setRedefiniuSenha(true);
			drs.setCodigo(null);
	    	UsuarioAD usuarioAD = usuarioADService.findByLogin(drs.getLogin());
	    	if(usuarioAD != null) {
				usuarioAD.setDataExpiraCadastro(dataExpiracao);
				usuarioADService.salvar(usuarioAD);
	    	}
		}
		return drsRepository.save(drs);
	}

	public DadosRedefinirSenha findByDn(String dn) {
		return drsRepository.findFirstByDnAndAtivoTrueAndRedefiniuSenhaFalse(dn).orElse(null);
	}
	
	@Transactional
	public DadosRedefinirSenha criarDadosRedefinirSenha(String loginOuEmailOuCpf) throws NegocioException {
		String cpf = loginOuEmailOuCpf.replace(".", "").replace("-", "");
		UsuarioAD usuario = usuarioADService.findByCPF(cpf);
		loginOuEmailOuCpf = usuario == null ? loginOuEmailOuCpf : usuario.getLogin();
		UsuarioAD discenteTemp = ldapApiClient.verificarDadosRedefinicaoSenha(loginOuEmailOuCpf);
		/* Se for identificado que a matrícula se trata de um discente ou servidor, verifica se possui mesmo vínculo
		 * Caso contrário, é um usuário externo, e no momento não há verificação adicional de vínculo pra ele */
		if(UsuarioADUtils.isMatriculaDiscente(discenteTemp.getMatricula()) || UsuarioADUtils.isMatriculaSiape(discenteTemp.getMatricula())) {
			sinfoApiClient.verificarPossuiMesmoVinculo(discenteTemp);
		}
		DadosRedefinirSenha drs = findByDn(discenteTemp.getDn());
		if(drs != null) {
			if(drs.isRedefiniuSenha() || drs.expirou()) {
				remover(drs);
			}else {
				String[] emailSplit = drs.getEmail().split("@");
				String emailMascara = emailSplit[0].substring(0, 3) + "*****@"+emailSplit[1];
				throw new NegocioException(CodigoMensagem.CODIGO_JA_ENVIADO, emailMascara);
			}
		}
		drs = new DadosRedefinirSenha();
		drs.setEmail(discenteTemp.getEmail());
		drs.setLogin(discenteTemp.getLogin());
		drs.setDn(discenteTemp.getDn());
		drs.setCodigo(UUID.randomUUID().toString());
		drs = salvar(drs);
		emailService.enviarEmailRedefinirSenha(drs);
		return drs;
	}
}
